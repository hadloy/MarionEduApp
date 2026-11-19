package com.example.marioneduapp.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.room.Room

import com.example.marioneduapp.data.preferences.AppPreferences
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.database.AppDatabase

import com.example.marioneduapp.ui.components.AdventureTopBar
import com.example.marioneduapp.ui.components.isLandscape

import com.example.marioneduapp.viewModel.ResetScoresViewModel
import com.example.marioneduapp.viewModel.ResetScoresViewModelFactory

/**
 * Settings screen.
 *
 * The shared AdventureTopBar stays fixed at the top.
 * The preferences below it can scroll when needed.
 *
 * Existing functionality is preserved:
 * - Appearance mode
 * - Music preference
 * - Sound effects preference
 * - Reset all saved scores with confirmation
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

    val landscape = isLandscape()
    val context = LocalContext.current.applicationContext

    // Connect to the same Room database as gameplay.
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

    // Keep the confirmation dialog state during rotation.
    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    // Back returns to the previous navigation destination.
    val goBack: () -> Unit = {
        if (!navController.popBackStack()) {
            navController.navigate("landing")
        }
    }

    // Never delete scores without confirmation.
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
                    "This permanently deletes your completed " +
                            "game history from this device. " +
                            "Your preferences will not be changed."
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

        // NEW: one shared header in both orientations.
        topBar = {
            AdventureTopBar(
                title = "Settings",
                onBack = goBack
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
                    vertical = if (landscape) 6.dp else 16.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (!landscape) {
                Text(
                    text = "Personalise your Maths Adventure",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (landscape) {

                // Landscape: three adjacent settings cards.
                Row(
                    modifier = Modifier
                        .widthIn(max = 1000.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {

                    SettingsCard(
                        modifier = Modifier.weight(1f),
                        compact = true
                    ) {
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleSmall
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

                    SettingsCard(
                        modifier = Modifier.weight(1f),
                        compact = true
                    ) {
                        Text(
                            text = "Audio",
                            style = MaterialTheme.typography.titleSmall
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

                    SettingsCard(
                        modifier = Modifier.weight(1f),
                        compact = true
                    ) {
                        Text(
                            text = "Saved Scores",
                            style = MaterialTheme.typography.titleSmall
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

            } else {

                // Portrait: cards are stacked vertically.
                SettingsCard {

                    Text(
                        text = "Appearance",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Choose your preferred colour theme.",
                        style = MaterialTheme.typography.bodyMedium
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
                        description =
                            "Correct and incorrect answer sounds",
                        checked = soundEffectsEnabled,
                        onCheckedChange = onSoundEffectsEnabledChange
                    )
                }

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
            }
        }
    }
}

/**
 * Reusable coloured Settings card.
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
 * One light/dark/system preference.
 *
 * The selected value is saved by MainActivity.
 */
@Composable
private fun ThemeOption(
    title: String,
    value: String,
    selectedValue: String,
    onSelect: (String) -> Unit
) {

    Row(
        modifier = Modifier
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
 * One audio preference.
 *
 * Actual playback will be implemented separately.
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
            .padding(vertical = 3.dp),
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
 * Reset scores section.
 *
 * This only requests confirmation.
 * The ViewModel performs the actual Room deletion.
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

        if (isDeleting) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                CircularProgressIndicator()

                Text(
                    text = "Deleting...",
                    style = MaterialTheme.typography.bodySmall
                )
            }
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
