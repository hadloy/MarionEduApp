package com.example.marioneduapp.screen

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.room.Room

import com.example.marioneduapp.data.preferences.AppPreferences
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.ui.components.isLandscape
import com.example.marioneduapp.viewModel.ResetScoresViewModel
import com.example.marioneduapp.viewModel.ResetScoresViewModelFactory

/**
 * Maths Adventure Settings.
 *
 * The back arrow is always visible at the top.
 * Only the settings content scrolls.
 *
 * The screen manages:
 * - Appearance preferences
 * - Future audio preferences
 * - Resetting saved scores with confirmation
 */
@OptIn(ExperimentalMaterial3Api::class)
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

    // Open the same Room database used by gameplay.
    val database = remember(context) {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    // The repository handles database operations.
    val repository = remember(database) {
        GameResultRepository(database.appDao())
    }

    // Create the ViewModel responsible for deleting scores.
    val factory = remember(repository) {
        ResetScoresViewModelFactory(repository)
    }

    val resetViewModel: ResetScoresViewModel = viewModel(
        factory = factory
    )

    val resetState by resetViewModel.uiState
        .collectAsStateWithLifecycle()

    // Keep the confirmation dialog visible during rotation.
    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    // Navigate back to the screen that opened Settings.
    val goBack: () -> Unit = {
        if (!navController.popBackStack()) {
            navController.navigate("landing")
        }
    }

    /**
     * Never delete scores without confirmation.
     * Cancel does not modify Room.
     */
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
                    "This permanently removes all completed " +
                            "game results from this device. " +
                            "Your appearance and audio settings " +
                            "will not be changed."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        resetViewModel.deleteAllScores()
                    },
                    enabled = !resetState.isDeleting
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

    /**
     * Scaffold separates the fixed header
     * from the scrollable Settings content.
     *
     * The shared bottom bar is already managed by AppNav,
     * so we do not add another bottom bar here.
     */
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = if (landscape) {
                            MaterialTheme.typography.titleMedium
                        } else {
                            MaterialTheme.typography.titleLarge
                        }
                    )
                },
                navigationIcon = {
                    TextButton(onClick = goBack) {
                        Text(
                            text = "←",
                            fontSize = 28.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        // Only this area scrolls; the back arrow remains fixed.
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

                /**
                 * LANDSCAPE
                 *
                 * Three cards share the horizontal space.
                 * If accessibility settings enlarge text,
                 * only the content can scroll.
                 */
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
                            "Light",
                            AppPreferences.THEME_LIGHT,
                            themeMode,
                            onThemeModeChange
                        )
                        ThemeOption(
                            "Dark",
                            AppPreferences.THEME_DARK,
                            themeMode,
                            onThemeModeChange
                        )
                        ThemeOption(
                            "System",
                            AppPreferences.THEME_SYSTEM,
                            themeMode,
                            onThemeModeChange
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

                // PORTRAIT: stack the three cards vertically.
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
                        "Light mode",
                        AppPreferences.THEME_LIGHT,
                        themeMode,
                        onThemeModeChange
                    )
                    ThemeOption(
                        "Dark mode",
                        AppPreferences.THEME_DARK,
                        themeMode,
                        onThemeModeChange
                    )
                    ThemeOption(
                        "Follow device",
                        AppPreferences.THEME_SYSTEM,
                        themeMode,
                        onThemeModeChange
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
                        description = "Correct and incorrect answer sounds",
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
 * Shared card wrapper for related settings.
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
 * Radio choice for one appearance mode.
 *
 * MainActivity saves the selected value.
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
            .clickable { onSelect(value) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RadioButton(
            selected = selectedValue == value,
            onClick = { onSelect(value) }
        )

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/**
 * Reusable saved audio preference.
 *
 * Playback is not implemented yet; these controls
 * only store the player's preferences.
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
 * Reset controls, including deletion status.
 *
 * Room is only changed by ResetScoresViewModel
 * after the player confirms the dialog.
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
                Text("Deleting...")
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
