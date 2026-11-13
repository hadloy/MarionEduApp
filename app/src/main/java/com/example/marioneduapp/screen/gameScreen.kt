
package com.example.marioneduapp.screen

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    imagePath: String = "1/level01_pict01_2.png",
    modifier: Modifier = Modifier
) {

    // Create the Repository and ViewModel factory.
    val factory = remember(currentContext, imagePath) {
        ImagePuzzleViewModelFactory(
            repository = PuzzleAssetRepository(
                currentContext.applicationContext
            ),
            initialImagePath = imagePath
        )
    }

    // Obtain the ViewModel.
    val puzzleViewModel: ImagePuzzleViewModel = viewModel(
        factory = factory
    )

    // Observe the current puzzle and feedback.
    val uiState by puzzleViewModel.uiState
        .collectAsStateWithLifecycle()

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
                text = "Level 1 - Image Puzzle",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(20.dp))

            // The screen displays the state provided
            // by the ViewModel.
            val selectedPuzzle = uiState.selectedPuzzle

            if (
                selectedPuzzle != null &&
                selectedPuzzle.imageName != null
            ) {

                ImagePuzzleCard(
                    imagePath = selectedPuzzle.imageName,
                    feedback = uiState.feedback,
                    onAnswerSubmitted = { answer ->
                        puzzleViewModel.submitAnswer(answer)
                    }
                )

            } else {
                Text("No image puzzle available.")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    puzzleViewModel.nextPuzzle()
                },
                enabled = selectedPuzzle != null
            ) {
                Text("Show Another Puzzle")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    navController.navigate("score")
                }
            ) {
                Text("Go to Score")
            }
        }
    }
}
