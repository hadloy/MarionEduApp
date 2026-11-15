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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.isLandscape

/**
 * Settings screen.
 *
 * Receives the active theme from MainActivity and
 * reports any theme change through onThemeModeChange.
 */
@Composable
fun SettingScreen(
    navController: NavHostController,
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    val landscape = isLandscape()

    // Surface ensures the entire screen follows the theme.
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

            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    if (landscape) 10.dp else 20.dp
                )
            ) {

                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Personalise your Maths Adventure",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )

                // Theme choices share the selected colour scheme.
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surfaceVariant,
                        contentColor =
                            MaterialTheme.colorScheme.onSurface
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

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

                            // Horizontal options for shorter screens.
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                ThemeOption(
                                    title = "Light",
                                    value = "LIGHT",
                                    selectedValue = themeMode,
                                    onSelect = onThemeModeChange,
                                    modifier = Modifier.weight(1f)
                                )

                                ThemeOption(
                                    title = "Dark",
                                    value = "DARK",
                                    selectedValue = themeMode,
                                    onSelect = onThemeModeChange,
                                    modifier = Modifier.weight(1f)
                                )

                                ThemeOption(
                                    title = "System",
                                    value = "SYSTEM",
                                    selectedValue = themeMode,
                                    onSelect = onThemeModeChange,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                        } else {

                            ThemeOption(
                                title = "Light mode",
                                value = "LIGHT",
                                selectedValue = themeMode,
                                onSelect = onThemeModeChange
                            )

                            ThemeOption(
                                title = "Dark mode",
                                value = "DARK",
                                selectedValue = themeMode,
                                onSelect = onThemeModeChange
                            )

                            ThemeOption(
                                title = "Follow device",
                                value = "SYSTEM",
                                selectedValue = themeMode,
                                onSelect = onThemeModeChange
                            )
                        }
                    }
                }

                // Return to whichever screen opened Settings.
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
 * One selectable theme option.
 *
 * Clicking anywhere on the row changes the selection.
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
