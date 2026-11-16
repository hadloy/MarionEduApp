package com.example.marioneduapp.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.isLandscape

/**
 * Welcome screen shown before entering Maths Adventure.
 *
 * The player enters a nickname, then proceeds to Home.
 * Navigation is handled by AppNav through callbacks.
 */
@Composable
fun LandingScreen(
    onStartAdventure: (String) -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Keep the entered name during orientation changes.
    var username by rememberSaveable {
        mutableStateOf("")
    }

    // Show an error only when validation fails.
    var showError by rememberSaveable {
        mutableStateOf(false)
    }

    val landscape = isLandscape()

    // Validate and send the nickname to the navigator.
    val startAdventure: () -> Unit = {
        val cleanName = username.trim()

        if (cleanName.isEmpty()) {
            showError = true
        } else {
            onStartAdventure(cleanName)
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (landscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        WelcomeMessage()
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        WelcomeForm(
                            username = username,
                            onUsernameChange = {
                                username = it
                                showError = false
                            },
                            showError = showError,
                            compact = true,
                            onStart = startAdventure,
                            onSettings = onSettings
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        24.dp,
                        Alignment.CenterVertically
                    )
                ) {
                    WelcomeMessage()

                    WelcomeForm(
                        username = username,
                        onUsernameChange = {
                            username = it
                            showError = false
                        },
                        showError = showError,
                        compact = false,
                        onStart = startAdventure,
                        onSettings = onSettings
                    )
                }
            }
        }
    }
}

/**
 * Reusable heading for portrait and landscape.
 */
@Composable
private fun WelcomeMessage() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "+  −  ×  ÷",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Maths Adventure",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Ready for your next adventure?",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Username input and actions.
 *
 * The screen owns the input state; this component
 * reports user changes through callbacks.
 */
@Composable
private fun WelcomeForm(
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
            .widthIn(max = 440.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "What's your name?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = username,
            onValueChange = { value ->
                // Allow up to 20 characters on one line.
                if (value.length <= 20 && '\n' !in value) {
                    onUsernameChange(value)
                }
            },
            label = {
                Text("Your name or nickname")
            },
            textStyle = MaterialTheme.typography.bodyLarge,
            singleLine = true,
            isError = showError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text
            ),
            supportingText = {
                Text(
                    if (showError) {
                        "Please enter your name to continue."
                    } else {
                        "You can use a nickname."
                    }
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        AdventureButton(
            text = "Continue",
            compact = compact,
            onClick = onStart
        )

        AdventureButton(
            text = "Settings",
            compact = compact,
            secondary = true,
            onClick = onSettings
        )
    }
}
