
package com.example.marioneduapp.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.room.Room

import com.example.marioneduapp.data.preferences.AppPreferences
import com.example.marioneduapp.background.ProgressStorage
import com.example.marioneduapp.background.ProgressWorkScheduler
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.ui.components.AdventureTopBar
import com.example.marioneduapp.ui.components.isLandscape
import com.example.marioneduapp.viewModel.ResetScoresViewModel
import com.example.marioneduapp.viewModel.ResetScoresViewModelFactory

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
    val landscape = isLandscape()
    val context = LocalContext.current.applicationContext

    // Use the existing Room database.
    val database = remember(context) {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    val repository = remember(database) {
        GameResultRepository(database.appDao())
    }

    val factory = remember(repository) {
        ResetScoresViewModelFactory(repository)
    }

    val resetViewModel: ResetScoresViewModel = viewModel(
        factory = factory
    )

    val resetState by resetViewModel.uiState
        .collectAsStateWithLifecycle()

    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    // Remove cached summaries after scores are actually deleted.
    LaunchedEffect(resetState.message) {
        if (resetState.message == "Saved scores deleted.") {
            ProgressStorage.clearSummaries(context)
            ProgressWorkScheduler.refresh(context)
        }
    }

    // One switch controls the entire light/dark appearance.
    val darkModeEnabled = themeMode == AppPreferences.THEME_DARK

    val onDarkModeChange: (Boolean) -> Unit = { enabled ->
        onThemeModeChange(
            if (enabled) {
                AppPreferences.THEME_DARK
            } else {
                AppPreferences.THEME_LIGHT
            }
        )
    }

    // Confirm before deleting any completed games.
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text("Delete all saved scores?")
            },
            text = {
                Text(
                    "This permanently deletes completed game " +
                            "history from this device. Settings will remain unchanged."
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

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AdventureTopBar(
                title = "Settings",
                onBack = {
                    if (!navController.popBackStack()) {
                        navController.navigate("landing")
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = if (landscape) 12.dp else 16.dp,
                    vertical = if (landscape) 6.dp else 12.dp
                ),
            verticalArrangement = Arrangement.spacedBy(
                if (landscape) 8.dp else 12.dp
            )
        ) {

            if (!landscape) {
                Text(
                    text = "Personalise your adventure",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (landscape) {

                // Landscape places all three sections side by side.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {

                    SettingsSection(
                        title = "Appearance",
                        modifier = Modifier.weight(1f),
                        compact = true
                    ) {
                        SettingsSwitch(
                            title = "Dark mode",
                            description = null,
                            checked = darkModeEnabled,
                            onCheckedChange = onDarkModeChange
                        )
                    }

                    SettingsSection(
                        title = "Audio",
                        modifier = Modifier.weight(1.15f),
                        compact = true
                    ) {
                        SettingsSwitch(
                            title = "Music",
                            description = null,
                            checked = musicEnabled,
                            onCheckedChange = onMusicEnabledChange
                        )

                        SettingsSwitch(
                            title = "Sound effects",
                            description = null,
                            checked = soundEffectsEnabled,
                            onCheckedChange = onSoundEffectsEnabledChange
                        )
                    }

                    SettingsSection(
                        title = "Learning",
                        modifier = Modifier.weight(1f),
                        compact = true
                    ) {
                        Button(
                            onClick = onOpenProgress,
                            enabled = hasActivePlayer,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Progress", style = MaterialTheme.typography.labelMedium) }
                    }

                    SettingsSection(
                        title = "Saved Scores",
                        modifier = Modifier.weight(1f),
                        compact = true
                    ) {
                        ResetScoresControls(
                            compact = true,
                            isDeleting = resetState.isDeleting,
                            message = resetState.message,
                            error = resetState.error,
                            onResetClick = {
                                showDeleteDialog = true
                            }
                        )
                    }
                }

            } else {

                SettingsSection(
                    title = "Appearance"
                ) {
                    SettingsSwitch(
                        title = "Dark mode",
                        description = "Use the darker colour theme",
                        checked = darkModeEnabled,
                        onCheckedChange = onDarkModeChange
                    )
                }

                SettingsSection(
                    title = "Audio"
                ) {
                    SettingsSwitch(
                        title = "Background music",
                        description = "Gentle music while playing",
                        checked = musicEnabled,
                        onCheckedChange = onMusicEnabledChange
                    )

                    SettingsSwitch(
                        title = "Sound effects",
                        description = "Sounds for correct and incorrect answers",
                        checked = soundEffectsEnabled,
                        onCheckedChange = onSoundEffectsEnabledChange
                    )
                }

                SettingsSection(title = "Learning Progress") {
                    Text(
                        text = "Optional, local weekly summaries. Off by default; " +
                            "you choose whether to enable them.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = onOpenProgress,
                        enabled = hasActivePlayer,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("View Learning Progress") }
                    if (!hasActivePlayer) {
                        Text("Enter a nickname first to view progress.",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }

                SettingsSection(
                    title = "Saved Scores"
                ) {
                    Text(
                        text = "Remove completed game history.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ResetScoresControls(
                        compact = false,
                        isDeleting = resetState.isDeleting,
                        message = resetState.message,
                        error = resetState.error,
                        onResetClick = {
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(
                if (compact) 10.dp else 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(
                if (compact) 6.dp else 12.dp
            )
        ) {
            Text(
                text = title,
                style = if (compact) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.titleLarge
                },
                fontWeight = FontWeight.Bold
            )

            content()
        }
    }
}

@Composable
private fun SettingsSwitch(
    title: String,
    description: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun ResetScoresControls(
    compact: Boolean,
    isDeleting: Boolean,
    message: String?,
    error: String?,
    onResetClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedButton(
            onClick = onResetClick,
            enabled = !isDeleting,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            contentPadding =
                androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 6.dp,
                    vertical = 6.dp
                )
        ) {
            Text(
                text = if (compact) "Reset Scores"
                else "Reset Saved Scores",
                style = MaterialTheme.typography.labelMedium
            )
        }

        if (isDeleting) {
            Text(
                text = "Deleting...",
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
