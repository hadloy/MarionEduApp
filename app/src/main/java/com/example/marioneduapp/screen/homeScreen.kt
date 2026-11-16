package com.example.marioneduapp.screen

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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.isLandscape

/**
 * Personalised Home screen displayed after entering a nickname.
 *
 * It contains navigation actions but no gameplay logic.
 * The game continues to handle difficulty selection itself.
 */
@Composable
fun HomeScreen(
    username: String,
    onPlay: () -> Unit,
    onScores: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val landscape = isLandscape()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 700.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    if (landscape) 10.dp else 20.dp
                )
            ) {

                // Personal welcome using the nickname.
                Text(
                    text = "Welcome, $username!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Ready for your next maths challenge?",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                // Primary action for starting a game.
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.primaryContainer,
                        contentColor =
                            MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Start Playing",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Choose Easy, Medium or Hard and " +
                                    "complete ten maths challenges.",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        AdventureButton(
                            text = "Choose a Level",
                            compact = landscape,
                            onClick = onPlay
                        )
                    }
                }

                // Secondary destinations use the same callbacks
                // as the shared navigation bar.
                if (landscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeActionCard(
                            title = "Score History",
                            description = "See your completed games.",
                            onClick = onScores,
                            modifier = Modifier.weight(1f)
                        )

                        HomeActionCard(
                            title = "Settings",
                            description = "Personalise your adventure.",
                            onClick = onSettings,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    HomeActionCard(
                        title = "Score History",
                        description = "See your completed games.",
                        onClick = onScores
                    )

                    HomeActionCard(
                        title = "Settings",
                        description = "Personalise your adventure.",
                        onClick = onSettings
                    )
                }
            }
        }
    }
}

/**
 * Reusable Home action card.
 *
 * Buttons use our shared styling for accessibility,
 * light/dark theme support and consistent behaviour.
 */
@Composable
private fun HomeActionCard(
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )

            AdventureButton(
                text = "Open $title",
                secondary = true,
                onClick = onClick
            )
        }
    }
}
