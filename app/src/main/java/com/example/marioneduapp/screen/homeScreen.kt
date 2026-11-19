
package com.example.marioneduapp.screen

import android.net.Uri

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.room.Room

import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.ui.components.isLandscape

import java.util.Locale

@Composable
fun HomeScreen(
    navController: NavHostController,
    username: String,
    modifier: Modifier = Modifier
) {
    val landscape = isLandscape()
    val context = LocalContext.current.applicationContext

    // Read saved scores from the existing Room database.
    val database = remember(context) {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    val results by remember(database) {
        database.appDao().getAllUsers()
    }.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    // Match player names without case or extra spaces.
    val playerKey = remember(username) {
        username.trim().lowercase(Locale.ROOT)
    }

    val playerResults = remember(results, playerKey) {
        results.filter { result ->
            result.username.trim().lowercase(Locale.ROOT) ==
                    playerKey
        }
    }

    val completedRounds = playerResults.size

    val bestScore = playerResults.maxOfOrNull {
        it.score
    }

    val bestScoreText = bestScore?.let {
        "$it/10"
    } ?: "—"

    // Open the existing level-selection screen.
    val startChallenge: () -> Unit = {
        navController.navigate(
            "game/${Uri.encode(username)}"
        ) {
            launchSingleTop = true
        }
    }

    // Return to nickname entry without deleting scores.
    val changePlayer: () -> Unit = {
        navController.navigate("landing") {
            popUpTo(navController.graph.id) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    if (landscape) {

        HomeLandscapeContent(
            username = username,
            bestScore = bestScoreText,
            completedRounds = completedRounds,
            onStart = startChallenge,
            onChangePlayer = changePlayer,
            modifier = modifier
        )

    } else {

        HomePortraitContent(
            username = username,
            bestScore = bestScoreText,
            completedRounds = completedRounds,
            onStart = startChallenge,
            onChangePlayer = changePlayer,
            modifier = modifier
        )
    }
}

// ==================================================
// PORTRAIT HOME
// ==================================================

@Composable
private fun HomePortraitContent(
    username: String,
    bestScore: String,
    completedRounds: Int,
    onStart: () -> Unit,
    onChangePlayer: () -> Unit,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 20.dp,
                    vertical = 16.dp
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Player greeting and Change Player button.
            HomeGreeting(
                username = username,
                onChangePlayer = onChangePlayer,
                compact = false
            )

            // Main gameplay action.
            ChallengeCard(
                onStart = onStart,
                compact = false
            )

            // Both statistics share the same fixed height.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                PlayerStatisticCard(
                    title = "Personal Best",
                    value = bestScore,
                    modifier = Modifier.weight(1f),
                    height = 110.dp
                )

                PlayerStatisticCard(
                    title = "Completed Rounds",
                    value = completedRounds.toString(),
                    modifier = Modifier.weight(1f),
                    height = 110.dp
                )
            }

            Text(
                text = if (completedRounds == 0) {
                    "Your adventure starts with your first challenge!"
                } else {
                    "Keep exploring and learning at your own pace."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ==================================================
// LANDSCAPE HOME
// ==================================================

@Composable
private fun HomeLandscapeContent(
    username: String,
    bestScore: String,
    completedRounds: Int,
    onStart: () -> Unit,
    onChangePlayer: () -> Unit,
    modifier: Modifier = Modifier
) {

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        // Use short spacing on landscape phones.
        val shortScreen = maxHeight < 360.dp

        val horizontalPadding = if (shortScreen) {
            12.dp
        } else {
            20.dp
        }

        val verticalPadding = if (shortScreen) {
            4.dp
        } else {
            12.dp
        }

        val contentSpacing = if (shortScreen) {
            6.dp
        } else {
            12.dp
        }

        // Vertical scrolling remains an accessibility fallback.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 1100.dp)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = horizontalPadding,
                    vertical = verticalPadding
                ),
            verticalArrangement = Arrangement.spacedBy(
                contentSpacing
            )
        ) {

            HomeGreeting(
                username = username,
                onChangePlayer = onChangePlayer,
                compact = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {

                // Give the main challenge card more width.
                ChallengeCard(
                    onStart = onStart,
                    compact = true,
                    modifier = Modifier.weight(1.2f)
                )

                // Display matching-height statistics beside it.
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    PlayerStatisticCard(
                        title = "Personal Best",
                        value = bestScore,
                        height = if (shortScreen) {
                            65.dp
                        } else {
                            80.dp
                        },
                        compact = true
                    )

                    PlayerStatisticCard(
                        title = "Completed Rounds",
                        value = completedRounds.toString(),
                        height = if (shortScreen) {
                            65.dp
                        } else {
                            80.dp
                        },
                        compact = true
                    )
                }
            }
        }
    }
}

// ==================================================
// PLAYER GREETING
// ==================================================

@Composable
private fun HomeGreeting(
    username: String,
    onChangePlayer: () -> Unit,
    compact: Boolean
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(
                if (compact) 1.dp else 4.dp
            )
        ) {

            Text(
                text = "Hello, ${username.trim()}!",
                style = if (compact) {
                    MaterialTheme.typography.titleLarge
                } else {
                    MaterialTheme.typography.headlineMedium
                },
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "Ready for your next adventure?",
                style = if (compact) {
                    MaterialTheme.typography.bodySmall
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (compact) 1 else 2
            )
        }

        OutlinedButton(
            onClick = onChangePlayer,
            contentPadding =
                androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 10.dp,
                    vertical = 6.dp
                )
        ) {

            Text(
                text = "Change Player",
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

// ==================================================
// START CHALLENGE CARD
// ==================================================

@Composable
private fun ChallengeCard(
    onStart: () -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {

        Column(
            modifier = Modifier.padding(
                if (compact) 12.dp else 18.dp
            ),
            verticalArrangement = Arrangement.spacedBy(
                if (compact) 7.dp else 12.dp
            )
        ) {

            Text(
                text = "Start a Challenge",
                style = if (compact) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.titleLarge
                },
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )

            Text(
                text = if (compact) {
                    "Choose a difficulty and solve 10 maths puzzles."
                } else {
                    "Choose Easy, Medium or Hard and solve " +
                            "10 maths puzzles."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                maxLines = if (compact) 2 else 3
            )

            // A contrasting button makes the action obvious.
            Button(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (compact) 40.dp else 52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF382A78)
                ),
                contentPadding =
                    androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 12.dp,
                        vertical = 6.dp
                    )
            ) {

                Text(
                    text = "Choose a Level",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

// ==================================================
// PLAYER STATISTICS
// ==================================================

@Composable
private fun PlayerStatisticCard(
    title: String,
    value: String,
    height: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (compact) 10.dp else 14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {

            Text(
                text = value,
                style = if (compact) {
                    MaterialTheme.typography.titleLarge
                } else {
                    MaterialTheme.typography.headlineMedium
                },
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
