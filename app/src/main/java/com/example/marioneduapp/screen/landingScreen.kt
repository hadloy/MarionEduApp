package com.example.marioneduapp.screen

import android.net.Uri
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.isLandscape

/**
 * First screen of Maths Adventure.
 *
 * Collects a nickname and sends it to the game using Navigation.
 * The screen adapts its layout to portrait and landscape.
 */
@Composable
fun LandingScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {

    // Preserve the username during ordinary device rotation.
    var username by rememberSaveable {
        mutableStateOf("")
    }

    // Control when the validation error is displayed.
    var showError by rememberSaveable {
        mutableStateOf(false)
    }

    val landscape = isLandscape()

    // Validate the nickname before navigating.
    val startAdventure: () -> Unit = {

        val cleanName = username.trim()

        if (cleanName.isBlank()) {
            showError = true
        } else {
            // Encode the nickname so spaces and special
            // characters work correctly in a navigation route.
            navController.navigate(
                "game/${Uri.encode(cleanName)}"
            )
        }
    }

    // Surface applies the theme background AND content colour.
    // This fixes the white background in dark mode.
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

                // LANDSCAPE: Welcome on left, form on right.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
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

                // PORTRAIT: Welcome above the username form.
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
}

/**
 * Welcome section shared between portrait and landscape.
 */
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
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Maths Adventure",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Ready for your next adventure?",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )

        if (!compact) {
            Text(
                text = "Solve puzzles, explore numbers and have fun!",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Username input and actions.
 *
 * This function receives state from LandingScreen, keeping
 * the same username when the layout changes orientation.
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
            .widthIn(max = 420.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 8.dp else 14.dp
        )
    ) {

        Text(
            text = "What's your name?",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = username,
            onValueChange = { value ->

                // Limit the name to 20 characters.
                if (
                    value.length <= 20 &&
                    '\n' !in value
                ) {
                    onUsernameChange(value)
                }
            },
            label = {
                Text("Your name or nickname")
            },
            placeholder = {
                Text("e.g. MathsExplorer")
            },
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

        // Primary action.
        AdventureButton(
            text = "Start Adventure",
            compact = compact,
            onClick = onStart
        )

        // Secondary action.
        AdventureButton(
            text = "Settings",
            secondary = true,
            compact = compact,
            onClick = onSettings
        )
    }
}
