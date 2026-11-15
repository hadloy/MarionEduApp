package com.example.marioneduapp.screen

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandingScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {

    // Store the username while the child types.
    var username by rememberSaveable {
        mutableStateOf("")
    }

    // Display an error only after invalid submission.
    var showError by rememberSaveable {
        mutableStateOf(false)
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Welcome to Maths Adventure!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Enter your name or nickname to begin.",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { newValue ->
                    if (
                        newValue.length <= 20 &&
                        '\n' !in newValue
                    ) {
                        username = newValue
                        showError = false
                    }
                },
                label = { Text("Your name") },
                placeholder = { Text("e.g. MathsExplorer") },
                singleLine = true,
                isError = showError,
                supportingText = {
                    if (showError) {
                        Text("Please enter your name to continue.")
                    } else {
                        Text("You can use a nickname.")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {

                    // Remove unwanted spaces at either end.
                    val cleanUsername = username.trim()

                    if (cleanUsername.isBlank()) {

                        showError = true

                    } else {

                        // Encode the username safely for navigation.
                        val encodedName = Uri.encode(cleanUsername)

                        navController.navigate(
                            "game/$encodedName"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Start Adventure")
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = {
                    navController.navigate("setting")
                }
            ) {
                Text("Settings")
            }
        }
    }
}
