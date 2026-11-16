package com.example.marioneduapp.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.room.Room

import com.example.marioneduapp.data.preferences.AppPreferences
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.isLandscape
import com.example.marioneduapp.viewModel.ResetScoresViewModel
import com.example.marioneduapp.viewModel.ResetScoresViewModelFactory

/**
 * Maths Adventure Settings screen.
 *
 * This screen manages the interface for:
 *
 * 1. Appearance: Light, Dark or System
 * 2. Background music: On or Off
 * 3. Sound effects: On or Off
 * 4. Deleting saved scores with confirmation
 *
 * MainActivity saves appearance and audio preferences.
 * ResetScoresViewModel handles deleting Room records.
 */
@Composable
fun SettingScreen(
    navController: NavHostController,
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    musicEnabled: Boolean,
    onMusicEnabledChange: (Boolean) -> Unit,
    soundEffectsEnabled: Boolean,
    onSoundEffectsEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {

    // Detect whether the phone is in landscape.
    val landscape = isLandscape()

    // Use the application context to access the database.
    val context = LocalContext.current.applicationContext

    /**
     * Open the SAME Room database used by GameScreen.
     *
     * Do not change "app_db" unless it has been changed
     * everywhere else in the project.
     */
    val database = remember(context) {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    // Provide the existing DAO to the repository.
    val repository = remember(database) {
        GameResultRepository(
            dao = database.appDao()
        )
    }

    // Create the reset ViewModel using dependency injection.
    val factory = remember(repository) {
        ResetScoresViewModelFactory(repository)
    }

    val resetViewModel: ResetScoresViewModel = viewModel(
        factory = factory
    )

    // Observe the deletion status.
    val resetState by resetViewModel.uiState
        .collectAsStateWithLifecycle()

    /**
     * Controls the confirmation dialog.
     *
     * rememberSaveable preserves the dialog's visibility
     * during normal orientation changes.
     */
    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    /**
     * Confirmation dialog.
     *
     * Nothing is deleted when the player taps Cancel.
     * Room is only modified after tapping Delete.
     */
    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },

            title = {
                Text(
                    text = "Delete all saved scores?"
                )
            },

            text = {
                Text(
                    text = "This will permanently remove " +
                            "all completed game results from " +
                            "this device. This cannot be undone. " +
                            "Your appearance and audio settings " +
                            "will not change."
                )
            },

            // Delete is a destructive action.
            confirmButton = {

                TextButton(
                    onClick = {

                        // Close the dialog first.
                        showDeleteDialog = false

                        // Perform the deletion using the ViewModel.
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

    // Apply the current Light or Dark theme.
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {

        if (landscape) {

            // ==========================================
            // LANDSCAPE SETTINGS
            // ==========================================

            /**
             * Three columns:
             * - Appearance
             * - Audio
             * - Saved Scores
             *
             * The screen uses its width instead of
             * requiring a long vertical scroll.
             */
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = 12.dp,
                        vertical = 6.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    // APPEARANCE CARD
                    SettingsCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        compact = true
                    ) {

                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        ThemeOption(
                            title = "Light",
                            value = AppPreferences.THEME_LIGHT,
                            selectedValue = themeMode,
                            onSelect = onThemeModeChange
                        )

                        ThemeOption(
                            title = "Dark",
                            value = AppPreferences.THEME_DARK,
                            selectedValue = themeMode,
                            onSelect = onThemeModeChange
                        )

                        ThemeOption(
                            title = "System",
                            value = AppPreferences.THEME_SYSTEM,
                            selectedValue = themeMode,
                            onSelect = onThemeModeChange
                        )
                    }

                    // AUDIO CARD
                    SettingsCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        compact = true
                    ) {

                        Text(
                            text = "Audio",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        AudioSettingRow(
                            title = "Music",
                            description = null,
                            checked = musicEnabled,
                            onCheckedChange = onMusicEnabledChange
                        )

                        AudioSettingRow(
                            title = "Sound effects",
                            description = null,
                            checked = soundEffectsEnabled,
                            onCheckedChange = onSoundEffectsEnabledChange
                        )
                    }

                    // SAVED SCORES CARD
                    SettingsCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        compact = true
                    ) {

                        Text(
                            text = "Saved Scores",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        ResetScoresSection(
                            compact = true,
                            isDeleting = resetState.isDeleting,
                            message = resetState.message,
                            error = resetState.error,
                            onDeleteClick = {
                                showDeleteDialog = true
                            }
                        )
                    }
                }

                // Back button remains visible at the bottom.
                AdventureButton(
                    text = "Back",
                    secondary = true,
                    compact = true,
                    onClick = {
                        if (!navController.popBackStack()) {
                            navController.navigate("landing")
                        }
                    }
                )
            }

        } else {

            // ==========================================
            // PORTRAIT SETTINGS
            // ==========================================

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {

                // Allow scrolling on short portrait screens.
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Personalise your Maths Adventure",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // APPEARANCE CARD
                    SettingsCard {

                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Choose your preferred colour theme.",
                            style = MaterialTheme.typography.bodySmall
                        )

                        ThemeOption(
                            title = "Light mode",
                            value = AppPreferences.THEME_LIGHT,
                            selectedValue = themeMode,
                            onSelect = onThemeModeChange
                        )

                        ThemeOption(
                            title = "Dark mode",
                            value = AppPreferences.THEME_DARK,
                            selectedValue = themeMode,
                            onSelect = onThemeModeChange
                        )

                        ThemeOption(
                            title = "Follow device",
                            value = AppPreferences.THEME_SYSTEM,
                            selectedValue = themeMode,
                            onSelect = onThemeModeChange
                        )
                    }

                    // AUDIO CARD
                    SettingsCard {

                        Text(
                            text = "Audio",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        AudioSettingRow(
                            title = "Background music",
                            description = "Gentle music during gameplay",
                            checked = musicEnabled,
                            onCheckedChange = onMusicEnabledChange
                        )

                        AudioSettingRow(
                            title = "Sound effects",
                            description = "Correct and incorrect answer sounds",
                            checked = soundEffectsEnabled,
                            onCheckedChange = onSoundEffectsEnabledChange
                        )
                    }

                    // SAVED SCORES CARD
                    SettingsCard {

                        Text(
                            text = "Saved Scores",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        ResetScoresSection(
                            compact = false,
                            isDeleting = resetState.isDeleting,
                            message = resetState.message,
                            error = resetState.error,
                            onDeleteClick = {
                                showDeleteDialog = true
                            }
                        )
                    }

                    AdventureButton(
                        text = "Back",
                        secondary = true,
                        onClick = {
                            if (!navController.popBackStack()) {
                                navController.navigate("landing")
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Reusable card for grouping related Settings controls.
 *
 * compact = true reduces padding in landscape.
 */
@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    content: @Composable () -> Unit
) {

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {

        Column(
            modifier = Modifier.padding(
                if (compact) 8.dp else 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(
                if (compact) 2.dp else 8.dp
            )
        ) {
            content()
        }
    }
}

/**
 * One selectable theme preference.
 *
 * Selected values are managed by MainActivity
 * and persisted using AppPreferences.
 */
@Composable
private fun ThemeOption(
    title: String,
    value: String,
    selectedValue: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                onSelect(value)
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        RadioButton(
            selected = selectedValue == value,
            onClick = {
                onSelect(value)
            }
        )

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/**
 * One audio switch.
 *
 * Music and sound effects remain independent.
 * MainActivity saves each preference separately.
 */
@Composable
private fun AudioSettingRow(
    title: String,
    description: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onCheckedChange(!checked)
            }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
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

/**
 * Saved Scores controls.
 *
 * This function only displays the delete action and status.
 * It does NOT directly delete database records.
 *
 * Deletion happens in ResetScoresViewModel after confirmation.
 */
@Composable
private fun ResetScoresSection(
    compact: Boolean,
    isDeleting: Boolean,
    message: String?,
    error: String?,
    onDeleteClick: () -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        if (!compact) {

            Text(
                text = "Delete your completed game history.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Use a destructive-action colour for clarity.
        OutlinedButton(
            onClick = onDeleteClick,
            enabled = !isDeleting,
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
                style = MaterialTheme.typography.labelMedium
            )
        }

        // Display progress while Room deletes the rows.
        if (isDeleting) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                CircularProgressIndicator(
                    modifier = Modifier.padding(2.dp)
                )

                Text(
                    text = "Deleting...",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Show success only after Room confirms deletion.
        if (message != null) {

            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Display errors if deletion fails.
        if (error != null) {

            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
