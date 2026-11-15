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
 * Maths Adventure Settings screen.
 *
 * The screen displays three preferences:
 * 1. Appearance: Light, Dark or System
 * 2. Background music: On or Off
 * 3. Sound effects: On or Off
 *
 * MainActivity owns the current values and saves them.
 * This screen only displays the values and reports changes.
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

    // Detect orientation using our existing helper.
    val landscape = isLandscape()

    // Surface gives the entire page the correct theme colours.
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

            // Scrolling remains available on smaller devices.
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    if (landscape) 10.dp else 16.dp
                )
            ) {

                // PAGE TITLE
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Personalise your Maths Adventure",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // APPEARANCE SETTINGS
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

                    if (landscape) {

                        // Landscape: choices side by side.
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            ThemeOption(
                                title = "Light",
                                value = AppPreferences.THEME_LIGHT,
                                selectedValue = themeMode,
                                onSelect = onThemeModeChange,
                                modifier = Modifier.weight(1f)
                            )

                            ThemeOption(
                                title = "Dark",
                                value = AppPreferences.THEME_DARK,
                                selectedValue = themeMode,
                                onSelect = onThemeModeChange,
                                modifier = Modifier.weight(1f)
                            )

                            ThemeOption(
                                title = "System",
                                value = AppPreferences.THEME_SYSTEM,
                                selectedValue = themeMode,
                                onSelect = onThemeModeChange,
                                modifier = Modifier.weight(1f)
                            )
                        }

                    } else {

                        // Portrait: choices stacked vertically.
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
                }

                // AUDIO SETTINGS
                SettingsCard {

                    Text(
                        text = "Audio",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    // Music preference will control looping
                    // background music once playback is implemented.
                    AudioSettingRow(
                        title = "Background music",
                        description = "Gentle music during gameplay",
                        checked = musicEnabled,
                        onCheckedChange = onMusicEnabledChange
                    )

                    // This preference will control correct and
                    // incorrect answer sounds in a later step.
                    AudioSettingRow(
                        title = "Sound effects",
                        description = "Sounds for correct and incorrect answers",
                        checked = soundEffectsEnabled,
                        onCheckedChange = onSoundEffectsEnabledChange
                    )
                }

                // Return to the previous screen.
                AdventureButton(
                    text = "Back",
                    secondary = true,
                    compact = landscape,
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

/**
 * Reusable Settings card.
 *
 * Uses the active Material 3 theme rather than
 * defining separate fixed light/dark colours.
 */
@Composable
private fun SettingsCard(
    content: @Composable () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content()
        }
    }
}

/**
 * One appearance choice.
 *
 * selectedValue is the current preference.
 * onSelect reports changes back to MainActivity.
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
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/**
 * One audio setting with a switch.
 *
 * This component has no local state.
 * It always receives the current saved value.
 */
@Composable
private fun AudioSettingRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                // Allow tapping anywhere in the row.
                onCheckedChange(!checked)
            }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Give the description most of the horizontal space.
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Material 3 switch follows the selected theme.
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
