package com.example.marioneduapp.screen

import android.net.Uri

// Compose layouts and scrolling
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

// Material 3
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults

// Compose state
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

// UI utilities
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Navigation and shared components
import androidx.navigation.NavHostController
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.isLandscape

/**
 * Maths Adventure Landing screen.
 *
 * Responsibilities:
 * - Welcome the player.
 * - Collect and validate a nickname.
 * - Navigate to the game.
 * - Open Settings.
 *
 * The design adapts to portrait and landscape.
 */
@Composable
fun LandingScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {

    // Remember the nickname during normal screen rotation.
    var username by rememberSaveable {
        mutableStateOf("")
    }

    // Remember whether a validation error should appear.
    var showError by rememberSaveable {
        mutableStateOf(false)
    }

    // Detect the current device orientation.
    val landscape = isLandscape()

    /**
     * Start the game after validating the nickname.
     *
     * Uri.encode protects spaces and special characters
     * when passing the nickname through Navigation Compose.
     */
    val startAdventure: () -> Unit = {

        val cleanName = username.trim()

        if (cleanName.isEmpty()) {
            showError = true
        } else {
            navController.navigate(
                "game/${Uri.encode(cleanName)}"
            )
        }
    }

    // Surface makes the entire page follow Light/Dark mode.
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 20.dp,
                    vertical = if (landscape) 8.dp else 20.dp
                ),
            contentAlignment = Alignment.Center
        ) {

            if (landscape) {

                /**
                 * LANDSCAPE LAYOUT
                 *
                 * Left: welcome information.
                 * Right: nickname input and buttons.
                 *
                 * Both sections have the same width.
                 */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        LandingWelcome(compact = true)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        LandingForm(
                            username = username,
                            onUsernameChange = { newName ->
                                username = newName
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

                /**
                 * PORTRAIT LAYOUT
                 *
                 * Welcome information appears above the form.
                 *
                 * The content is centred when space is available
                 * and can scroll if the keyboard becomes visible.
                 */
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        26.dp,
                        Alignment.CenterVertically
                    )
                ) {

                    LandingWelcome(compact = false)

                    LandingForm(
                        username = username,
                        onUsernameChange = { newName ->
                            username = newName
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
}

/**
 * Displays the welcome title and instructions.
 *
 * Uses the global Typography styles defined in Type.kt.
 */
@Composable
private fun LandingWelcome(
    compact: Boolean
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 8.dp else 14.dp
        )
    ) {

        // Maths symbols reinforce the learning theme.
        Text(
            text = "+  −  ×  ÷",
            style = if (compact) {
                MaterialTheme.typography.headlineSmall
            } else {
                MaterialTheme.typography.headlineMedium
            },
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        // Main application title.
        Text(
            text = "Maths Adventure",
            style = if (compact) {
                MaterialTheme.typography.headlineSmall
            } else {
                MaterialTheme.typography.headlineLarge
            },
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        // Prominent welcome message.
        Text(
            text = "Ready for your next adventure?",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        // Secondary instructions remain readable in portrait.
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

/**
 * Username form and navigation buttons.
 *
 * The parent owns username and validation state.
 * This keeps the nickname stable during rotation.
 */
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
            .widthIn(max = 440.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 8.dp else 14.dp
        )
    ) {

        // Larger heading makes the requested action obvious.
        Text(
            text = "What's your name?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        /**
         * Nickname field.
         *
         * 18sp increases readability.
         * Validation prevents empty names.
         * The input is limited to 20 characters.
         */
        OutlinedTextField(
            value = username,
            onValueChange = { value ->

                if (
                    value.length <= 20 &&
                    '\n' !in value
                ) {
                    onUsernameChange(value)
                }
            },
            label = {
                Text(
                    text = "Your name or nickname",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            placeholder = {
                Text(
                    text = "e.g. MathsExplorer",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            textStyle = TextStyle(
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            ),
            singleLine = true,
            isError = showError,
            supportingText = {
                if (showError) {
                    Text(
                        text = "Please enter your name to continue.",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else if (!compact) {
                    Text(
                        text = "You can use a nickname.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor =
                    MaterialTheme.colorScheme.surface,
                unfocusedContainerColor =
                    MaterialTheme.colorScheme.surface
            )
        )

        // Start a new adventure with the validated nickname.
        AdventureButton(
            text = "Start Adventure",
            compact = compact,
            onClick = onStart
        )

        // Settings can be accessed before starting the game.
        AdventureButton(
            text = "Settings",
            compact = compact,
            secondary = true,
            onClick = onSettings
        )
    }
}
