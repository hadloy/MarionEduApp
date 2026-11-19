package com.example.marioneduapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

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

/**
 * Paused-game menu with Resume, Restart and Exit.
 */
@Composable
fun GamePauseOverlay(
    formattedTime: String,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {

    // Track confirmation dialogs during rotation.
    var showRestartConfirmation by rememberSaveable {
        mutableStateOf(false)
    }

    var showExitConfirmation by rememberSaveable {
        mutableStateOf(false)
    }

    // Ask before discarding the round to restart.
    if (showRestartConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showRestartConfirmation = false
            },
            title = {
                Text("Restart this level?")
            },
            text = {
                Text(
                    "Your current score, answers and time " +
                            "will be reset."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestartConfirmation = false
                        onRestart()
                    }
                ) {
                    Text("Restart")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRestartConfirmation = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Ask before exiting an unfinished round.
    if (showExitConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showExitConfirmation = false
            },
            title = {
                Text("Exit this game?")
            },
            text = {
                Text(
                    "Your unfinished round will be discarded. " +
                            "Only completed rounds are saved."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirmation = false
                        onExit()
                    }
                ) {
                    Text("Exit")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showExitConfirmation = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Keep the menu compact enough for landscape.
    Card(
        modifier = modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Game Paused",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Your current progress is safe.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            Text(
                text = formattedTime,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            AdventureButton(
                text = "Resume Game",
                compact = true,
                onClick = onResume
            )

            OutlinedButton(
                onClick = {
                    showRestartConfirmation = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Restart Level")
            }

            TextButton(
                onClick = {
                    showExitConfirmation = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Exit to Home",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
