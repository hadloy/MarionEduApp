package com.example.marioneduapp.screen

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.marioneduapp.data.remote.RetrofitClient
import kotlinx.coroutines.launch
import com.example.marioneduapp.data.repository.MathsRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    // Creates a coroutine scope linked to this screen
    val coroutineScope = rememberCoroutineScope()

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

            // Button used temporarily to test the API connection
            Button(onClick = {

                // Launches a coroutine for the network request
                coroutineScope.launch {

                    try {
                        // Create the Repository using our Retrofit API service
                        val repository = MathsRepository(RetrofitClient.apiService)

                        // Operations and the API levels verified in Terminal
                        val operations = listOf(
                            "addition" to 8,
                            "subtraction" to 8,
                            "multiplication" to 15,
                            "division" to 4
                        )

                        // Request five questions for each operation
                        operations.forEach { (operation, level) ->

                            val questions = repository.getMathsProblems(
                                operation = operation,
                                level = level,
                                count = 5
                            )

                            // Print the operation and number of questions
                            Log.d("MathsAPI", "$operation: ${questions.size} questions")

                            // Display the converted questions in Logcat
                            questions.forEach { question ->
                                Log.d(
                                    "MathsAPI",
                                    "${question.operation}: " +
                                            "${question.firstNumber}, " +
                                            "${question.secondNumber} -> " +
                                            "${question.correctAnswer} " +
                                            "(remainder: ${question.remainder})"
                                )
                            }
                        }

                    } catch (e: Exception) {
                        Log.e("MathsAPI", "Repository test failed", e)
                    }

                }

            }) {
                Text("Test Maths API")
            }

            // Keep the existing navigation button
            Button(onClick = {
                navController.navigate("score")
            }) {
                Text("Go to Score")
            }
        }
    }
}

