
package com.example.marioneduapp.screen

import android.content.Context
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.utils.rememberAssetImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    imagePath: String = "1/level01_pict01_2.png",
    modifier: Modifier = Modifier
) {

    // Create the Repository for local image puzzles
    val puzzleRepository = remember(currentContext) {
        PuzzleAssetRepository(currentContext.applicationContext)
    }

    // Load the available puzzles for Level 1
    val puzzles = remember(puzzleRepository) {
        puzzleRepository.getPuzzlesForLevel(1)
    }

    // Keep the selected image path during screen rotation
    var selectedImagePath by rememberSaveable {
        mutableStateOf(imagePath)
    }

    // Load the selected image using our existing utility
    val imageBitmap = rememberAssetImage(selectedImagePath)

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

            // Temporary heading for our image puzzle test
            Text(
                text = "Level 1 - Image Puzzle",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Instructions are displayed by Compose, not in the PNG
            Text(
                text = "Find the missing number",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Display one selected image puzzle
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Maths puzzle with a missing number",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(
                    text = "Unable to load puzzle image",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Select another puzzle from Level 1
            Button(
                onClick = {
                    val otherPuzzles = puzzles.filter {
                        it.imageName != selectedImagePath
                    }

                    // Avoid repeating the same image when possible
                    val nextPuzzle = otherPuzzles.randomOrNull()
                        ?: puzzles.randomOrNull()

                    nextPuzzle?.imageName?.let {
                        selectedImagePath = it
                    }
                },
                enabled = puzzles.isNotEmpty()
            ) {
                Text("Show Another Puzzle")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigate to the Score screen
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
