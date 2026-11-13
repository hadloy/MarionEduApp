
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.marioneduapp.data.repository.PuzzleAssetRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    imagePath: String = "1/level01_pict01_2.png",
    modifier: Modifier = Modifier
) {

    // Repository for image puzzles stored in assets.
    val puzzleRepository = remember(currentContext) {
        PuzzleAssetRepository(currentContext.applicationContext)
    }

    // Load all Level 1 image puzzles.
    val puzzles = remember(puzzleRepository) {
        puzzleRepository.getPuzzlesForLevel(1)
    }

    // Current image puzzle path.
    var selectedImagePath by rememberSaveable {
        mutableStateOf(imagePath)
    }

    // Feedback displayed after answer submission.
    var feedback by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    // Find the Puzzle object for the selected image.
    val selectedPuzzle = puzzles.firstOrNull {
        it.imageName == selectedImagePath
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
                text = "Level 1 - Image Puzzle",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (selectedPuzzle != null) {

                // Display the reusable puzzle card.
                ImagePuzzleCard(
                    imagePath = selectedImagePath,
                    feedback = feedback,
                    onAnswerSubmitted = { submittedAnswer ->

                        // Compare against the answer
                        // extracted by PuzzleAssetRepository.
                        feedback = if (
                            submittedAnswer == selectedPuzzle.correctAnswer
                        ) {
                            "Correct! Well done."
                        } else {
                            "Not quite. Try again."
                        }
                    }
                )

            } else {
                Text("No image puzzle available.")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Select a different image puzzle.
            Button(
                onClick = {
                    val otherPuzzles = puzzles.filter {
                        it.imageName != selectedImagePath
                    }

                    val nextPuzzle = otherPuzzles.randomOrNull()
                        ?: puzzles.randomOrNull()

                    nextPuzzle?.imageName?.let { path ->
                        selectedImagePath = path

                        // Clear feedback for the next puzzle.
                        feedback = null
                    }
                },
                enabled = puzzles.isNotEmpty()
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
