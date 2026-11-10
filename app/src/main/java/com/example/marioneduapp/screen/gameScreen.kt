package com.example.marioneduapp.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.marioneduapp.data.remote.RetrofitClient
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.viewModel.GameViewModel
import com.example.marioneduapp.viewModel.GameViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {

    // Create the Repository and ViewModel Factory
    val factory = remember {
        GameViewModelFactory(
            MathsRepository(RetrofitClient.apiService)
        )
    }

    // Obtain the ViewModel using the Factory
    val gameViewModel: GameViewModel = viewModel(
        factory = factory
    )

    // Observe the ViewModel state
    val questions by gameViewModel.questions.collectAsStateWithLifecycle()
    val isLoading by gameViewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by gameViewModel.errorMessage.collectAsStateWithLifecycle()

    // Remember the maths operation selected by the player
    var selectedOperation by remember {
        mutableStateOf("addition")
    }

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
                .padding(16.dp)
        ) {

            // Display buttons for the four maths operations
            listOf(
                "addition",
                "subtraction",
                "multiplication",
                "division"
            ).forEach { operation ->

                Button(
                    onClick = {
                        selectedOperation = operation
                    }
                ) {
                    // Show a checkmark beside the selected operation
                    val label = operation.replaceFirstChar {
                        it.uppercase()
                    }

                    Text(
                        if (selectedOperation == operation) {
                            "✓ $label"
                        } else {
                            label
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Request questions for the selected operation
            Button(
                onClick = {

                    // Each operation currently has its own API level
                    val apiLevel = when (selectedOperation) {
                        "addition" -> 8
                        "subtraction" -> 8
                        "multiplication" -> 15
                        "division" -> 4
                        else -> 8
                    }

                    gameViewModel.loadQuestions(
                        operation = selectedOperation,
                        level = apiLevel
                    )
                },
                enabled = !isLoading
            ) {
                Text("Load Questions")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Display loading indicator during the API request
            if (isLoading) {
                CircularProgressIndicator()
            }

            // Display errors returned by the ViewModel
            if (errorMessage != null) {
                Text("Error: $errorMessage")
            }

            // Display the number of retrieved questions
            if (questions.isNotEmpty()) {
                Text("Questions loaded: ${questions.size}")

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Display each maths question once
            questions.forEach { question ->

                // Choose the symbol based on the operation
                val symbol = when (question.operation) {
                    "addition" -> "+"
                    "subtraction" -> "−"
                    "multiplication" -> "×"
                    "division" -> "÷"
                    else -> "?"
                }

                // Division may have a remainder
                val answer = if (
                    question.operation == "division" &&
                    question.remainder != 0
                ) {
                    "${question.correctAnswer} remainder ${question.remainder}"
                } else {
                    question.correctAnswer.toString()
                }

                // Display the problem with its answer
                Text(
                    text = "${question.firstNumber} $symbol " +
                            "${question.secondNumber} = $answer",
                    modifier = Modifier.padding(vertical = 8.dp)
                )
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
