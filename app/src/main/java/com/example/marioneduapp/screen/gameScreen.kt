package com.example.marioneduapp.screen

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.viewModel.ImagePuzzleViewModel
import com.example.marioneduapp.viewModel.ImagePuzzleViewModelFactory
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    imagePath: String = "1/level01_pict01_2.png",
    modifier: Modifier = Modifier
) {

    // Create the ViewModel using our existing factory.
    val factory = remember(currentContext, imagePath) {
        ImagePuzzleViewModelFactory(
            repository = PuzzleAssetRepository(
                currentContext.applicationContext
            ),
            initialImagePath = imagePath
        )
    }

    val puzzleViewModel: ImagePuzzleViewModel = viewModel(
        factory = factory
    )

    // Observe the game state.
    val uiState by puzzleViewModel.uiState
        .collectAsStateWithLifecycle()

    // Format elapsed seconds into mm:ss.
    val minutes = uiState.elapsedSeconds / 60
    val seconds = uiState.elapsedSeconds % 60

    val formattedTime = String.format(
        Locale.US,
        "%02d:%02d",
        minutes,
        seconds
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Maths Adventure") })
        }
    ) { innerPadding ->

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (uiState.totalQuestions == 0) {

                Text("No image puzzles available.")

            } else if (uiState.isComplete) {

                // Show results after all questions are completed.
                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Round Complete!",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(8.dp))

                //Display score
                Text(
                    text = "Your score: ${uiState.score} / ${uiState.totalQuestions}",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Time completed: $formattedTime",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { puzzleViewModel.restartRound() }
                ) {
                    Text("Play Again")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { navController.navigate("score") }
                ) {
                    Text("Go to Score History")
                }

            } else {

                // Display progress and current score.
                Text(
                    text = "Question ${uiState.questionNumber} " +
                            "of ${uiState.totalQuestions}",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = {
                        uiState.questionNumber.toFloat() /
                                uiState.totalQuestions
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Score: ${uiState.score}",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Display time
                Text(
                    text = "Time: $formattedTime",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                val puzzle = uiState.selectedPuzzle

                if (puzzle?.imageName != null) {

                    // Display our existing reusable image card.
                    ImagePuzzleCard(
                        imagePath = puzzle.imageName,
                        feedback = uiState.feedback,
                        answerSubmitted = uiState.answerSubmitted,
                        onAnswerSubmitted = { answer ->
                            puzzleViewModel.submitAnswer(answer)
                        }
                    )
                }

                // Only advance after the child submits.
                if (uiState.answerSubmitted) {

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            puzzleViewModel.nextPuzzle()
                        }
                    ) {
                        Text(
                            if (
                                uiState.questionNumber ==
                                uiState.totalQuestions
                            ) {
                                "See Results"
                            } else {
                                "Next Question"
                            }
                        )
                    }
                }
            }
        }
    }
}
