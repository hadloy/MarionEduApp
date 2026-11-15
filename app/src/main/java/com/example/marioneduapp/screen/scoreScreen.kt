package com.example.marioneduapp.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.room.Room

import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.database.User
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.isLandscape
import com.example.marioneduapp.viewModel.ScoreHistoryViewModel
import com.example.marioneduapp.viewModel.ScoreHistoryViewModelFactory

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Displays saved Maths Adventure game results.
 *
 * Results are organised by level:
 * 1. Easy
 * 2. Medium
 * 3. Hard
 *
 * Within each level, the newest results appear first.
 * The highest score for each level is highlighted.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {

    // Obtain the application context for Room.
    val context = LocalContext.current.applicationContext

    // Use our existing orientation helper.
    val landscape = isLandscape()

    /**
     * Open the same database as the gameplay screen.
     *
     * IMPORTANT:
     * "app_db" must match the database name in GameScreen.
     * Otherwise, Score History would read a different database.
     */
    val database = remember(context) {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    // Give the DAO to the existing results repository.
    val repository = remember(database) {
        GameResultRepository(
            dao = database.appDao()
        )
    }

    // Create our Score History ViewModel.
    val factory = remember(repository) {
        ScoreHistoryViewModelFactory(
            repository = repository
        )
    }

    val scoreViewModel: ScoreHistoryViewModel = viewModel(
        factory = factory
    )

    // Collect saved results with lifecycle awareness.
    val results by scoreViewModel.results
        .collectAsStateWithLifecycle()

    /**
     * Define the supported difficulty levels.
     *
     * All three sections are displayed, even if a level
     * does not have any saved results yet.
     */
    val levels = listOf(
        1 to "Easy",
        2 to "Medium",
        3 to "Hard"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            // Hide the top bar in landscape to save height.
            if (!landscape) {
                TopAppBar(
                    title = {
                        Text("Score History")
                    }
                )
            }
        }
    ) { innerPadding ->

        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(
                    horizontal = if (landscape) 12.dp else 16.dp,
                    vertical = if (landscape) 6.dp else 12.dp
                ),
            contentAlignment = Alignment.TopCenter
        ) {

            Column(
                modifier = Modifier
                    .widthIn(max = 800.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(
                    if (landscape) 6.dp else 12.dp
                )
            ) {

                // Page heading, visible in both orientations.
                Text(
                    text = "Your Adventures",
                    style = if (landscape) {
                        MaterialTheme.typography.titleLarge
                    } else {
                        MaterialTheme.typography.headlineSmall
                    },
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Completed maths challenges",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                /**
                 * LazyColumn renders only the visible list items.
                 *
                 * This keeps the screen responsive even after
                 * many games have been saved.
                 */
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    levels.forEach { (level, levelName) ->

                        /**
                         * Match records belonging to this level.
                         *
                         * The existing User entity stores level
                         * as a String, so convert Int to String.
                         *
                         * Sort newest first using the date field.
                         */
                        val levelResults = results
                            .filter {
                                it.level == level.toString()
                            }
                            .sortedWith(
                                compareByDescending<User> {
                                    it.date
                                }.thenByDescending {
                                    it.id
                                }
                            )

                        // Find the highest score in this level.
                        val bestScore = levelResults.maxOfOrNull {
                            it.score
                        }

                        // Section heading.
                        item(
                            key = "level_header_$level"
                        ) {

                            LevelHistoryHeader(
                                level = level,
                                levelName = levelName,
                                bestScore = bestScore,
                                resultCount = levelResults.size
                            )
                        }

                        if (levelResults.isEmpty()) {

                            // Explain why a level has no records.
                            item(
                                key = "level_empty_$level"
                            ) {
                                Text(
                                    text = "No completed games yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme
                                        .onSurfaceVariant,
                                    modifier = Modifier.padding(
                                        start = 8.dp,
                                        bottom = 8.dp
                                    )
                                )
                            }

                        } else {

                            // Show each saved game for this level.
                            items(
                                items = levelResults,
                                key = { game ->
                                    game.id
                                }
                            ) { game ->

                                GameHistoryCard(
                                    game = game,

                                    // Highlight games that share
                                    // the highest score in this level.
                                    isBestScore = (
                                            game.score == bestScore
                                            ),
                                    compact = landscape
                                )
                            }
                        }
                    }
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
 * Heading for one difficulty group.
 *
 * Displays its name, number of saved games and
 * the highest score achieved at that difficulty.
 */
@Composable
private fun LevelHistoryHeader(
    level: Int,
    levelName: String,
    bestScore: Int?,
    resultCount: Int
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {

            Text(
                text = "Level $level - $levelName",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "$resultCount completed games",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Display the best score, if results exist.
        if (bestScore != null) {

            Text(
                text = "Best: $bestScore/10",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * One saved result from the existing Room User entity.
 *
 * Each card shows:
 * - Player nickname
 * - Score
 * - Completion date
 * - Duration
 * - Best-score label where applicable
 */
@Composable
private fun GameHistoryCard(
    game: User,
    isBestScore: Boolean,
    compact: Boolean
) {

    // Convert the stored timestamp to a readable date.
    val formattedDate = remember(game.date) {
        SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        ).format(
            Date(game.date)
        )
    }

    // The database stores duration in seconds.
    val minutes = game.duration / 60
    val seconds = game.duration % 60

    val formattedDuration = String.format(
        Locale.US,
        "%02d:%02d",
        minutes,
        seconds
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isBestScore) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 14.dp,
                    vertical = if (compact) 8.dp else 14.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = game.username,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "$formattedDate  |  $formattedDuration",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (isBestScore) {
                    Text(
                        text = "★ Best score",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Display the score prominently on the right.
            Text(
                text = "${game.score}/10",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End
            )
        }
    }
}
