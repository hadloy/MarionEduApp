package com.example.marioneduapp.screen

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.isLandscape

@Composable
fun LandingScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {

    // Keep username during screen rotation.
    var username by rememberSaveable {
        mutableStateOf("")
    }

    // Show validation errors when needed.
    var showError by rememberSaveable {
        mutableStateOf(false)
    }

    val landscape = isLandscape()

    // Validate the name and navigate to the game.
    val startAdventure: () -> Unit = {

        val cleanUsername = username.trim()

        if (cleanUsername.isBlank()) {

            showError = true

        } else {

            val encodedName = Uri.encode(cleanUsername)

            navController.navigate("game/$encodedName")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(
                horizontal = 20.dp,
                vertical = if (landscape) 8.dp else 20.dp
            ),
        contentAlignment = Alignment.Center
    ) {

        if (landscape) {

            // LANDSCAPE: Welcome left, form right.
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    LandingWelcome(compact = true)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    LandingForm(
                        username = username,
                        onUsernameChange = {
                            username = it
                            showError = false
                        },
                        showError = showError,
                        compact = true,
                        onStart = startAdventure,
                        onSettings = {
                            navController.navigate("setting")
                        }
                    )
                }
            }

        } else {

            // PORTRAIT: Welcome above form.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    24.dp,
                    Alignment.CenterVertically
                )
            ){

                LandingWelcome(compact = false)

                LandingForm(
                    username = username,
                    onUsernameChange = {
                        username = it
                        showError = false
                    },
                    showError = showError,
                    compact = false,
                    onStart = startAdventure,
                    onSettings = {
                        navController.navigate("setting")
                    }
                )
            }
        }
    }
}

// ---------------------------------------------------------
// WELCOME CONTENT
// ---------------------------------------------------------

@Composable
private fun LandingWelcome(
    compact: Boolean
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 8.dp else 14.dp
        )
    ) {

        Text(
            text = "+  −  ×  ÷",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Maths Adventure",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Ready for your next adventure?",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )

        if (!compact) {
            Text(
                text = "Solve puzzles, explore numbers and have fun!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ---------------------------------------------------------
// USERNAME AND ACTION BUTTONS
// ---------------------------------------------------------

@Composable
private fun LandingForm(
    username: String,
    onUsernameChange: (String) -> Unit,
    showError: Boolean,
    compact: Boolean,
    onStart: () -> Unit,
    onSettings: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 8.dp else 14.dp
        )
    ) {

        Text(
            text = "What's your name?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = username,
            onValueChange = { newValue ->

                if (
                    newValue.length <= 20 &&
                    '\n' !in newValue
                ) {
                    onUsernameChange(newValue)
                }
            },
            label = { Text("Your name or nickname") },
            placeholder = { Text("e.g. MathsExplorer") },
            singleLine = true,
            isError = showError,
            supportingText = {
                if (showError) {
                    Text("Please enter your name to continue.")
                } else if (!compact) {
                    Text("You can use a nickname.")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Primary purple button.
        AdventureButton(
            text = "Start Adventure",
            compact = compact,
            onClick = onStart
        )

        // Secondary outlined button.
        AdventureButton(
            text = "Settings",
            secondary = true,
            compact = compact,
            onClick = onSettings
        )
    }
}
