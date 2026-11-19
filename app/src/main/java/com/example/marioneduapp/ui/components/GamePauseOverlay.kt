
package com.example.marioneduapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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

@Composable
fun GamePauseOverlay(
    formattedTime: String,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val landscape = isLandscape()

    var confirmRestart by rememberSaveable {
        mutableStateOf(false)
    }

    var confirmExit by rememberSaveable {
        mutableStateOf(false)
    }

    // Confirm before discarding the current round.
    if (confirmRestart) {
        AlertDialog(
            onDismissRequest = { confirmRestart = false },
            title = { Text("Restart this level?") },
            text = {
                Text("Your score, answers and time will be reset.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmRestart = false
                        onRestart()
                    }
                ) {
                    Text("Restart")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmRestart = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Confirm before leaving without saving a result.
    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text("Exit this game?") },
            text = {
                Text(
                    "Your unfinished round will be discarded. " +
                            "Completed scores will remain saved."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmExit = false
                        onExit()
                    }
                ) {
                    Text("Exit")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmExit = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Card(
        modifier = modifier
            .widthIn(max = if (landscape) 550.dp else 360.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {

        if (landscape) {

            // Landscape: information left, actions right.
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Game Paused",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Your progress is safe.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AdventureButton(
                        text = "Resume Game",
                        compact = true,
                        onClick = onResume
                    )

                    OutlinedButton(
                        onClick = { confirmRestart = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Restart Level")
                    }

                    TextButton(
                        onClick = { confirmExit = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Exit to Home",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

        } else {

            // Portrait: stack the information and actions.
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
                    onClick = { confirmRestart = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Restart Level")
                }

                TextButton(
                    onClick = { confirmExit = true },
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
}
