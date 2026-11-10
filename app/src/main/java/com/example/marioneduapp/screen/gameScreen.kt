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
                        // Requests five addition problems from MyMathKid
                        val response =
                            RetrofitClient.apiService.getMathsProblems(
                                operation = "addition",
                                level = 8,
                                count = 5
                            )

                        // Prints how many questions were returned
                        Log.d("MathsAPI", "Questions: ${response.count}")

                        // Prints each question and its correct answer
                        response.problems.forEach { problem ->
                            Log.d(
                                "MathsAPI",
                                "${problem.addend1} + " +
                                        "${problem.addend2} = ${problem.sum}"
                            )
                        }

                    } catch (e: Exception) {
                        // Reports errors if the request fails
                        Log.e("MathsAPI", "API request failed", e)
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

