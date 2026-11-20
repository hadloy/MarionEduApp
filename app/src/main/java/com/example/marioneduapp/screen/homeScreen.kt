
package com.example.marioneduapp.screen

import android.net.Uri

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.room.Room

import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.ui.components.AdventureBackground
import com.example.marioneduapp.ui.components.isLandscape

import java.util.Locale

@Composable
fun HomeScreen(
    navController: NavHostController,
    username: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current.applicationContext
    val landscape = isLandscape()

    // Read existing results without modifying the database.
    val database = remember(context) {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    // Observe scores so Home updates after a completed game.
    val results by remember(database) {
        database.appDao().getAllUsers()
    }.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    // Treat nicknames with different capitalisation as one player.
    val playerKey = remember(username) {
        username.trim().lowercase(Locale.ROOT)
    }

    // Show only the current player's completed rounds.
    val playerResults = remember(results, playerKey) {
        results.filter { result ->
            result.username.trim().lowercase(Locale.ROOT) ==
                    playerKey
        }
    }

    val personalBest = playerResults
        .maxOfOrNull { it.score }
        ?.let { "$it/10" } ?: "—"

    val completedRounds = playerResults.size.toString()

    // Start the chosen difficulty without an extra selection screen.
    val startLevel: (Int) -> Unit = { level ->
        navController.navigate(
            "game/${Uri.encode(username)}?level=$level"
        ) {
            launchSingleTop = true
        }
    }

    // Changing nicknames never removes Room results.
    val changePlayer: () -> Unit = {
        navController.navigate("landing") {
            popUpTo(navController.graph.id) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Display the general fantasy background behind Home.
        AdventureBackground(
            modifier = Modifier.fillMaxSize()
        )

        if (landscape) {
            HomeLandscape(
                username = username,
                best = personalBest,
                rounds = completedRounds,
                startLevel = startLevel,
                changePlayer = changePlayer
            )
        } else {
            HomePortrait(
                username = username,
                best = personalBest,
                rounds = completedRounds,
                startLevel = startLevel,
                changePlayer = changePlayer
            )
        }
    }
}

// Display level cards vertically on portrait screens.
@Composable
private fun HomePortrait(
    username: String,
    best: String,
    rounds: String,
    startLevel: (Int) -> Unit,
    changePlayer: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 18.dp,
                    vertical = 12.dp
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeHeader(
                username = username,
                changePlayer = changePlayer,
                compact = false
            )

            HomeInstructions(compact = false)

            HomeLevelCard(
                level = 1,
                title = "Easy",
                subtitle = "Practise the basics",
                startLevel = startLevel
            )

            HomeLevelCard(
                level = 2,
                title = "Medium",
                subtitle = "Challenge your thinking",
                startLevel = startLevel
            )

            HomeLevelCard(
                level = 3,
                title = "Hard",
                subtitle = "Take on bigger numbers",
                startLevel = startLevel
            )

            // Keep both statistics together beneath the levels.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeStatistic(
                    title = "Personal Best",
                    value = best,
                    modifier = Modifier.weight(1f)
                )

                HomeStatistic(
                    title = "Completed Rounds",
                    value = rounds,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// Fit all three level choices horizontally in landscape.
@Composable
private fun HomeLandscape(
    username: String,
    best: String,
    rounds: String,
    startLevel: (Int) -> Unit,
    changePlayer: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val compact = maxHeight < 320.dp

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 12.dp,
                    vertical = if (compact) 4.dp else 10.dp
                ),
            verticalArrangement = Arrangement.spacedBy(
                if (compact) 6.dp else 10.dp
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f)
                ) {
                    HomeHeader(
                        username = username,
                        changePlayer = changePlayer,
                        compact = true
                    )
                }

                HomeStatistic(
                    title = "Best",
                    value = best,
                    modifier = Modifier.weight(0.3f),
                    compact = true
                )

                HomeStatistic(
                    title = "Rounds",
                    value = rounds,
                    modifier = Modifier.weight(0.3f),
                    compact = true
                )
            }

            HomeInstructions(compact = true)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeLevelCard(
                    level = 1,
                    title = "Easy",
                    subtitle = "Practise the basics",
                    startLevel = startLevel,
                    modifier = Modifier.weight(1f),
                    compact = true
                )

                HomeLevelCard(
                    level = 2,
                    title = "Medium",
                    subtitle = "Challenge your thinking",
                    startLevel = startLevel,
                    modifier = Modifier.weight(1f),
                    compact = true
                )

                HomeLevelCard(
                    level = 3,
                    title = "Hard",
                    subtitle = "Take on bigger numbers",
                    startLevel = startLevel,
                    modifier = Modifier.weight(1f),
                    compact = true
                )
            }
        }
    }
}

// Display the nickname and player-switching action.
@Composable
private fun HomeHeader(
    username: String,
    changePlayer: () -> Unit,
    compact: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Hello, ${username.trim()}!",
                style = if (compact) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.headlineSmall
                },
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!compact) {
                Text(
                    text = "Ready for a maths adventure?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedButton(
            onClick = changePlayer,
            contentPadding =
                androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 8.dp,
                    vertical = 4.dp
                )
        ) {
            Text(
                text = "Change Player",
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

// Explain how to start and how points are earned.
@Composable
private fun HomeInstructions(
    compact: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = "Choose your challenge",
            style = if (compact) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.titleLarge
            },
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Tap a level to start. Solve 10 puzzles " +
                    "and earn 1 point for each correct answer.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (compact) 2 else 3
        )
    }
}

// Make each difficulty a large one-tap button.
@Composable
private fun HomeLevelCard(
    level: Int,
    title: String,
    subtitle: String,
    startLevel: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val background = when (level) {
        1 -> Color(0xFFCDEDE3)
        2 -> Color(0xFFDDD5FA)
        else -> Color(0xFFFFE4AB)
    }

    val foreground = when (level) {
        1 -> Color(0xFF23584A)
        2 -> Color(0xFF493A87)
        else -> Color(0xFF795011)
    }

    Card(
        onClick = { startLevel(level) },
        modifier = modifier
            .fillMaxWidth()
            .heightIn(
                min = if (compact) 94.dp else 78.dp
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = background
        )
    ) {
        if (compact) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "$level  $title",
                    color = foreground,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = subtitle,
                    color = foreground,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Tap to play →",
                    color = foreground,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }

        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 14.dp,
                        vertical = 12.dp
                    ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$level",
                    color = foreground,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        color = foreground,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = subtitle,
                        color = foreground,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "Play →",
                    color = foreground,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Display the current player's Room statistics.
@Composable
private fun HomeStatistic(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = if (compact) 10.dp else 14.dp,
                vertical = if (compact) 6.dp else 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                color = MaterialTheme.colorScheme.primary,
                style = if (compact) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.titleLarge
                },
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
