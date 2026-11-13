package com.example.marioneduapp.screen

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.marioneduapp.data.remote.RetrofitClient
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.utils.rememberAssetImage
import com.example.marioneduapp.viewModel.GameViewModel
import com.example.marioneduapp.viewModel.GameViewModelFactory
import android.util.Log
import androidx.compose.ui.platform.LocalContext
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.marioneduapp.data.model.Puzzle


//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun GameScreen(
//    navController: NavHostController,
//    modifier: Modifier = Modifier
//) {
//
//    // Create the Repository and ViewModel Factory
//    val factory = remember {
//        GameViewModelFactory(
//            MathsRepository(RetrofitClient.apiService)
//        )
//    }
//
//    // Obtain the ViewModel using the Factory
//    val gameViewModel: GameViewModel = viewModel(
//        factory = factory
//    )
//
//    // Observe the ViewModel state
//    val questions by gameViewModel.questions.collectAsStateWithLifecycle()
//    val isLoading by gameViewModel.isLoading.collectAsStateWithLifecycle()
//    val errorMessage by gameViewModel.errorMessage.collectAsStateWithLifecycle()
//
//    // Remember the maths operation selected by the player
//    var selectedOperation by remember {
//        mutableStateOf("addition")
//    }
//
//    Scaffold(
//        topBar = {
//            TopAppBar(title = { Text("Maths Adventure") })
//        }
//    ) { innerPadding ->
//
//        Column(
//            modifier = modifier
//                .fillMaxSize()
//                .padding(innerPadding)
//                .verticalScroll(rememberScrollState())
//                .padding(16.dp)
//        ) {
//
//            // Display buttons for the four maths operations
//            listOf(
//                "addition",
//                "subtraction",
//                "multiplication",
//                "division"
//            ).forEach { operation ->
//
//                Button(
//                    onClick = {
//                        selectedOperation = operation
//                    }
//                ) {
//                    // Show a checkmark beside the selected operation
//                    val label = operation.replaceFirstChar {
//                        it.uppercase()
//                    }
//
//                    Text(
//                        if (selectedOperation == operation) {
//                            "✓ $label"
//                        } else {
//                            label
//                        }
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Request questions for the selected operation
//            Button(
//                onClick = {
//
//                    // Each operation currently has its own API level
//                    val apiLevel = when (selectedOperation) {
//                        "addition" -> 8
//                        "subtraction" -> 8
//                        "multiplication" -> 15
//                        "division" -> 4
//                        else -> 8
//                    }
//
//                    gameViewModel.loadQuestions(
//                        operation = selectedOperation,
//                        level = apiLevel
//                    )
//                },
//                enabled = !isLoading
//            ) {
//                Text("Load Questions")
//            }
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Display loading indicator during the API request
//            if (isLoading) {
//                CircularProgressIndicator()
//            }
//
//            // Display errors returned by the ViewModel
//            if (errorMessage != null) {
//                Text("Error: $errorMessage")
//            }
//
//            // Display the number of retrieved questions
//            if (questions.isNotEmpty()) {
//                Text("Questions loaded: ${questions.size}")
//
//                Spacer(modifier = Modifier.height(12.dp))
//            }
//
//            // Display each maths question once
//            questions.forEach { question ->
//
//                // Choose the symbol based on the operation
//                val symbol = when (question.operation) {
//                    "addition" -> "+"
//                    "subtraction" -> "−"
//                    "multiplication" -> "×"
//                    "division" -> "÷"
//                    else -> "?"
//                }
//
//                // Division may have a remainder
//                val answer = if (
//                    question.operation == "division" &&
//                    question.remainder != 0
//                ) {
//                    "${question.correctAnswer} remainder ${question.remainder}"
//                } else {
//                    question.correctAnswer.toString()
//                }
//
//                // Display the problem with its answer
//                Text(
//                    text = "${question.firstNumber} $symbol " +
//                            "${question.secondNumber} = $answer",
//                    modifier = Modifier.padding(vertical = 8.dp)
//                )
//            }
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Navigate to the Score screen
//            Button(
//                onClick = {
//                    navController.navigate("score")
//                }
//            ) {
//                Text("Go to Score")
//            }
//        }
//    }
//}

// NEW TEST IMAGE CODE FROM CLASS
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(currentContext: Context, navController: NavHostController, imagePath: String = "1/level01_pict01_2.png", modifier: Modifier = Modifier) {
    val imageBitmap = rememberAssetImage(imagePath)

// Get the Android context to access local assets
    val context = LocalContext.current

// Create the Repository for our image puzzles
    val puzzleRepository = remember(context) {
        PuzzleAssetRepository(context.applicationContext)
    }

// Stores the image puzzle currently displayed on screen
    var selectedPuzzle by remember {
        mutableStateOf<Puzzle?>(null)
    }


    Scaffold(
        topBar = { TopAppBar(title = { Text("Game Screen") }) }
    ) {
            innerPadding ->
        Column(modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Text(
                text = "Displaying Asset Image",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Asset Image: $imagePath",
                    modifier = Modifier.size(300.dp)
                )
            } else {
                Text(
                    text = "Error: Could not load image at $imagePath",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Path: assets/$imagePath",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {navController.navigate("score")})
            { Text("Go to Score") }

// Select one random image puzzle from Level 1
            Button(
                onClick = {
                    selectedPuzzle = puzzleRepository
                        .getPuzzlesForLevel(1)
                        .randomOrNull()
                }
            ) {
                Text("Show Random Image Puzzle")
            }

// Display the selected puzzle if an image exists
            selectedPuzzle?.imageName?.let { imagePath ->

                // Decode the PNG file from the assets folder
                val imageBitmap = remember(imagePath) {
                    context.assets.open(imagePath).use { input ->
                        BitmapFactory.decodeStream(input)?.asImageBitmap()
                    }
                }

                if (imageBitmap != null) {

                    Text(
                        text = "Find the missing number",
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    // Show the puzzle image inside the Game screen
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "Maths image puzzle",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }


        }
    }
}