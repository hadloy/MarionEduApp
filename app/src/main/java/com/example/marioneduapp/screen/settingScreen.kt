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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.marioneduapp.data.preferences.AppPreferences
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.isLandscape

/**
 * Settings screen for Maths Adventure.
 *
 * Portrait uses vertically stacked settings.
 * Landscape places Appearance and Audio side by side,
 * avoiding unnecessary vertical scrolling.
 *
 * Preferences are still saved by MainActivity.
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

    // Use the theme's background and foreground colours.
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        if (landscape) {

            // LANDSCAPE LAYOUT
            // Two columns reduce the overall screen height.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SettingsCard(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        // Stack theme options in the left card.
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
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Audio",
                            style = MaterialTheme.typography.titleMedium,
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
                }

                // Keep Back visible below the two cards.
                AdventureButton(
                    text = "Back",
                    compact = true,
                    secondary = true,
                    onClick = {
                        if (!navController.popBackStack()) {
                            navController.navigate("landing")
                        }
                    }
                )
            }

        } else {

            // PORTRAIT LAYOUT
            // Keep the spacious vertical design.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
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
 * A reusable card containing related settings.
 *
 * The optional modifier lets landscape give
 * each card half of the available width.
 */
@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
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
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            content()
        }
    }
}

/**
 * Theme radio option.
 *
 * The selected value is managed in MainActivity
 * and saved through AppPreferences.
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
 * A switch for one audio preference.
 *
 * We keep the music and sound effects independent
 * so the player can choose either one.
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
