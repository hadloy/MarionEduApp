
package com.example.marioneduapp.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.marioneduapp.R
import com.example.marioneduapp.background.ProgressStorage
import com.example.marioneduapp.background.ProgressWorkScheduler
import com.example.marioneduapp.data.preferences.AppPreferences
import com.example.marioneduapp.ui.components.AdventureTopBar
import com.example.marioneduapp.ui.components.isLandscape
import com.example.marioneduapp.viewModel.ResetScoresViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingScreen(
    navController: NavHostController,
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    musicEnabled: Boolean,
    onMusicEnabledChange: (Boolean) -> Unit,
    soundEffectsEnabled: Boolean,
    onSoundEffectsEnabledChange: (Boolean) -> Unit,
    hasActivePlayer: Boolean,
    onOpenProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current.applicationContext
    val landscape = isLandscape()

    // Match the background to the active colour theme.
    val isDarkMode =
        MaterialTheme.colorScheme.background.luminance() < 0.5f

    val backgroundResource = if (isDarkMode) {
        R.drawable.bg_general_dark
    } else {
        R.drawable.bg_general_light
    }

    val resetViewModel: ResetScoresViewModel = koinViewModel()

    val resetState by resetViewModel.uiState
        .collectAsStateWithLifecycle()

    // Preserve dialog and dropdown states during rotation.
    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var privacyExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    // Refresh learning summaries after deleting scores.
    LaunchedEffect(resetState.message) {
        if (resetState.message == "Saved scores deleted.") {
            ProgressStorage.clearSummaries(context)
            ProgressWorkScheduler.refresh(context)
        }
    }

    // Require confirmation before permanently deleting results.
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text("Delete saved scores?")
            },
            text = {
                Text(
                    "All completed scores and learning summaries " +
                            "will be deleted. Cloud score records are " +
                            "also removed when synchronisation completes. " +
                            "This cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !resetState.isDeleting,
                    onClick = {
                        showDeleteDialog = false
                        resetViewModel.deleteAllScores()
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Appearance preference.
    val appearance: @Composable (Boolean) -> Unit = { compact ->

        SettingsSwitch(
            title = "Dark mode",
            checked = themeMode == AppPreferences.THEME_DARK,
            onCheckedChange = { checked ->
                onThemeModeChange(
                    if (checked) {
                        AppPreferences.THEME_DARK
                    } else {
                        AppPreferences.THEME_LIGHT
                    }
                )
            },
            compact = compact
        )
    }

    // Audio preferences are saved by MainActivity.
    val audio: @Composable (Boolean) -> Unit = { compact ->

        Column(
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            SettingsSwitch(
                title = if (compact) {
                    "Music"
                } else {
                    "Background music"
                },
                checked = musicEnabled,
                onCheckedChange = onMusicEnabledChange,
                compact = compact
            )

            SettingsSwitch(
                title = if (compact) {
                    "Effects"
                } else {
                    "Sound effects"
                },
                checked = soundEffectsEnabled,
                onCheckedChange = onSoundEffectsEnabledChange,
                compact = compact
            )
        }
    }

    // Open optional learning-progress summaries.
    val progress: @Composable (Boolean) -> Unit = { compact ->

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!compact) {
                Text(
                    text = "Optional, private weekly summaries.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onOpenProgress,
                enabled = hasActivePlayer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (compact) {
                        "Open Progress"
                    } else {
                        "View Learning Progress"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }

            if (!hasActivePlayer) {
                Text(
                    text = "Choose a player first.",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }

    // Preserve score deletion and its status messages.
    val savedScores: @Composable (Boolean) -> Unit = { compact ->

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedButton(
                onClick = {
                    showDeleteDialog = true
                },
                enabled = !resetState.isDeleting,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(
                    text = if (compact) {
                        "Reset Scores"
                    } else {
                        "Reset Saved Scores"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }

            resetState.message?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            resetState.error?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    Scaffold(
        modifier = modifier.paint(
            painter = painterResource(
                id = backgroundResource
            ),
            contentScale = ContentScale.Crop
        ),
        containerColor = Color.Transparent,
        topBar = {
            AdventureTopBar(
                title = "Settings",
                onBack = {
                    // Return to the previous destination.
                    if (!navController.popBackStack()) {
                        navController.navigate("landing") {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
    ) { innerPadding ->

        // Settings scroll when screen height is limited.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = if (landscape) 8.dp else 16.dp,
                    vertical = if (landscape) 5.dp else 10.dp
                ),
            verticalArrangement = Arrangement.spacedBy(
                if (landscape) 6.dp else 10.dp
            )
        ) {

            if (landscape) {

                // Compact cards appear side by side.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    SettingsCard(
                        title = "Appearance",
                        compact = true,
                        modifier = Modifier.weight(1f)
                    ) {
                        appearance(true)
                    }

                    SettingsCard(
                        title = "Audio",
                        compact = true,
                        modifier = Modifier.weight(1f)
                    ) {
                        audio(true)
                    }

                    SettingsCard(
                        title = "Learning Progress",
                        compact = true,
                        modifier = Modifier.weight(1.15f)
                    ) {
                        progress(true)
                    }

                    SettingsCard(
                        title = "Saved Scores",
                        compact = true,
                        modifier = Modifier.weight(1f)
                    ) {
                        savedScores(true)
                    }
                }

            } else {

                // Full-size cards appear vertically in portrait.
                SettingsCard(
                    title = "Appearance"
                ) {
                    appearance(false)
                }

                SettingsCard(
                    title = "Audio"
                ) {
                    audio(false)
                }

                SettingsCard(
                    title = "Learning Progress"
                ) {
                    progress(false)
                }

                SettingsCard(
                    title = "Saved Scores"
                ) {
                    savedScores(false)
                }
            }

            // Expandable privacy section keeps Settings compact.
            SettingsCard(
                title = "Privacy & Data"
            ) {
                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "Learn how your nickname and " +
                                "learning results are stored.",
                        style = MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // This button expands or collapses the details.
                    OutlinedButton(
                        onClick = {
                            privacyExpanded = !privacyExpanded
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (privacyExpanded) {
                                "▲  Hide Privacy Details"
                            } else {
                                "▼  Show Privacy Details"
                            }
                        )
                    }

                    // Display complete information only when expanded.
                    if (privacyExpanded) {

                        Text(
                            text = "Your learning data",
                            style =
                                MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Maths Adventure saves your nickname, " +
                                    "level, score, completion time and date " +
                                    "on this device.",
                            style =
                                MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "Saved scores are also synchronised " +
                                    "to Firebase cloud storage. The app " +
                                    "uses Firebase Anonymous Authentication, " +
                                    "so you do not need an email address, " +
                                    "password or personal account.",
                            style =
                                MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "Your nickname is included in your " +
                                    "cloud score records. Please use a " +
                                    "nickname instead of your real name.",
                            style =
                                MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = "Scores remain available on your " +
                                    "device without an internet connection. " +
                                    "Cloud synchronisation resumes when " +
                                    "a connection is available.",
                            style =
                                MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "You can delete saved results using " +
                                    "Reset Saved Scores. Corresponding " +
                                    "cloud score records are removed when " +
                                    "synchronisation completes.",
                            style =
                                MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "Weekly learning summaries are " +
                                    "optional and can be disabled in " +
                                    "Learning Progress.",
                            style =
                                MaterialTheme.typography.bodySmall,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// Reusable card for the Settings sections.
@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
    title: String,
    compact: Boolean = false,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 13.dp,
                vertical = if (compact) 7.dp else 10.dp
            ),
            verticalArrangement = Arrangement.spacedBy(
                if (compact) 3.dp else 7.dp
            )
        ) {
            Text(
                text = title,
                style = if (compact) {
                    MaterialTheme.typography.labelMedium
                } else {
                    MaterialTheme.typography.titleMedium
                },
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            content()
        }
    }
}

// Reusable switch for appearance and sound preferences.
@Composable
private fun SettingsSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    compact: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = if (compact) {
                MaterialTheme.typography.labelSmall
            } else {
                MaterialTheme.typography.bodyMedium
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
