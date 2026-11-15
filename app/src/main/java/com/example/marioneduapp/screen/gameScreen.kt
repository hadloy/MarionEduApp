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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.marioneduapp.data.model.PuzzleType
import com.example.marioneduapp.data.remote.RetrofitClient
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.data.repository.NumberPyramidGenerator
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository
import com.example.marioneduapp.viewModel.ImagePuzzleViewModel
import com.example.marioneduapp.viewModel.ImagePuzzleViewModelFactory
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    username: String,
    modifier: Modifier = Modifier
) {

    // Build our Repository dependencies.
    val factory = remember(currentContext) {

        val imageRepository = PuzzleAssetRepository(
            currentContext.applicationContext
        )

        val mathsRepository = MathsRepository(
            RetrofitClient.apiService
        )

        val sessionRepository = PuzzleSessionRepository(
            imageRepository = imageRepository,
            pyramidGenerator = NumberPyramidGenerator(),
            mathsRepository = mathsRepository
        )

        ImagePuzzleViewModelFactory(sessionRepository)
    }

    val puzzleViewModel: ImagePuzzleViewModel = viewModel(
        factory = factory
    )

    val uiState by puzzleViewModel.uiState
        .collectAsStateWithLifecycle()

    val formattedTime = String.format(
        Locale.US,
        "%02d:%02d",
        uiState.elapsedSeconds / 60,
        uiState.elapsedSeconds % 60
    )

    // Convert the selected number into a readable level name.
    val levelName = when (uiState.selectedLevel) {
        1 -> "Easy"
        2 -> "Medium"
        3 -> "Hard"
        else -> ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Maths Adventure") }
            )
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
            Text(
                text = "Player: $username",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {

                // No level selected: show the difficulty menu.
                uiState.selectedLevel == null -> {

                    Text(
                        text = "Choose Your Adventure",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Select your difficulty to begin.")

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = { puzzleViewModel.startLevel(1) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Level 1 - Easy")
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { puzzleViewModel.startLevel(2) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Level 2 - Medium")
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { puzzleViewModel.startLevel(3) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Level 3 - Hard")
                    }
                }

                // Wait for API calculations to load.
                uiState.isLoading -> {

                    Spacer(modifier = Modifier.height(60.dp))

                    CircularProgressIndicator()

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Preparing Level $levelName...")
                }

                // Show an error without crashing.
                uiState.errorMessage != null -> {

                    Text(
                        text = uiState.errorMessage ?: "Unknown error",
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { puzzleViewModel.restartRound() }
                    ) {
                        Text("Try Again")
                    }

                    Button(
                        onClick = { puzzleViewModel.changeLevel() }
                    ) {
                        Text("Choose Another Level")
                    }
                }

                // No questions were generated.
                uiState.totalQuestions == 0 -> {

                    Text("No puzzles available.")

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { puzzleViewModel.changeLevel() }
                    ) {
                        Text("Choose Another Level")
                    }
                }

                // Final results screen.
                uiState.isComplete -> {

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "Level $levelName Complete!",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Score: ${uiState.score} / " +
                                "${uiState.totalQuestions}",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Time: $formattedTime",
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
                        onClick = { puzzleViewModel.changeLevel() }
                    ) {
                        Text("Choose Another Level")
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { navController.navigate("score") }
                    ) {
                        Text("Go to Score History")
                    }
                }

                // Active gameplay.
                else -> {

                    Text(
                        text = "Level ${uiState.selectedLevel} - $levelName",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))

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

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Score: ${uiState.score}",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Time: $formattedTime",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    val puzzle = uiState.selectedPuzzle

                    if (puzzle != null) {

                        // Keeps input separate for each question.
                        key(
                            uiState.roundNumber,
                            uiState.questionNumber
                        ) {

                            when (puzzle.type) {

                                PuzzleType.IMAGE -> {
                                    puzzle.imageName?.let { path ->
                                        ImagePuzzleCard(
                                            imagePath = path,
                                            feedback = uiState.feedback,
                                            answerSubmitted = uiState.answerSubmitted,
                                            onAnswerSubmitted = { answer ->
                                                puzzleViewModel.submitAnswer(answer)
                                            }
                                        )
                                    }
                                }

                                PuzzleType.PYRAMID -> {
                                    puzzle.pyramid?.let { pyramid ->
                                        NumberPyramidCard(
                                            pyramid = pyramid,
                                            feedback = uiState.feedback,
                                            answerSubmitted = uiState.answerSubmitted,
                                            onAnswerSubmitted = { answer ->
                                                puzzleViewModel.submitAnswer(answer)
                                            }
                                        )
                                    }
                                }

                                PuzzleType.CALCULATION -> {
                                    puzzle.calculation?.let { question ->
                                        CalculationPuzzleCard(
                                            question = question,
                                            feedback = uiState.feedback,
                                            answerSubmitted = uiState.answerSubmitted,
                                            onAnswerSubmitted = { answer ->
                                                puzzleViewModel.submitAnswer(answer)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Advance only after submitting an answer.
                    if (uiState.answerSubmitted) {

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { puzzleViewModel.nextPuzzle() }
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
}
