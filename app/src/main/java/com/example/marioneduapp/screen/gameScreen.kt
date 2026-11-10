package com.example.marioneduapp.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.marioneduapp.data.remote.RetrofitClient
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.viewModel.GameViewModel
import com.example.marioneduapp.viewModel.GameViewModelFactory
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {

    // Create the Repository and Factory once for this screen
    val factory = remember {
        GameViewModelFactory(
            MathsRepository(RetrofitClient.apiService)
        )
    }

    // Obtain the ViewModel using our Factory
    val gameViewModel: GameViewModel = viewModel(
        factory = factory
    )

    // Observe the ViewModel state
    val questions by gameViewModel.questions.collectAsStateWithLifecycle()
    val isLoading by gameViewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by gameViewModel.errorMessage.collectAsStateWithLifecycle()
// Remembers the operation selected by the player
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
                .padding(16.dp)
        ) {

            // Buttons for choosing a maths operation
            listOf("addition", "subtraction", "multiplication").forEach { operation ->

                Button(
                    onClick = {
                        selectedOperation = operation
                    }
                ) {
                    Text(
                        if (selectedOperation == operation)
                            "✓ ${operation.replaceFirstChar { it.uppercase() }}"
                        else
                            operation.replaceFirstChar { it.uppercase() }
                    )
                }
            }
            // Ask the ViewModel to load questions
            Button(
                onClick = {
                    val apiLevel = when (selectedOperation) {
                        "addition" -> 8
                        "subtraction" -> 8
                        "multiplication" -> 15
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

            // Display loading indicator during the request
            if (isLoading) {
                CircularProgressIndicator()
            }

            // Display an error message if the request fails
            if (errorMessage != null) {
                Text("Error: $errorMessage")
            }

            // Display the number of loaded questions
            if (questions.isNotEmpty()) {
                Text("Questions loaded: ${questions.size}")

                Spacer(modifier = Modifier.height(12.dp))
            }


            // Loop through all questions returned by the API
            questions.forEach { question ->

                // Select the correct mathematical symbol
                val symbol = when (question.operation) {
                    "addition" -> "+"
                    "subtraction" -> "−"
                    "multiplication" -> "×"
                    "division" -> "÷"
                    else -> "?"
                }

                // Display the question and its correct answer
                Text(
                    text = "${question.firstNumber} $symbol " +
                            "${question.secondNumber} = ${question.correctAnswer}",
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }


            Spacer(modifier = Modifier.height(16.dp))

            // Navigate to the Score screen
            Button(
                onClick = { navController.navigate("score") }
            ) {
                Text("Go to Score")
            }
        }
    }
}
