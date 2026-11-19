package com.example.marioneduapp.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.room.Room

import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.database.User

import com.example.marioneduapp.ui.components.AdventureTopBar
import com.example.marioneduapp.ui.components.isLandscape

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Displays all completed Maths Adventure games.
 *
 * Records are read directly from the existing Room DAO.
 *
 * Results are organised by:
 * - Level 1: Easy
 * - Level 2: Medium
 * - Level 3: Hard
 *
 * The Back button is fixed in AdventureTopBar.
 * Only the results list scrolls.
 *
 * Filtering will be added in a later milestone.
 */
@Composable
fun ScoreScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {

    val landscape = isLandscape()
    val context = LocalContext.current.applicationContext

    // Open the existing Room database.
    val database = remember(context) {

        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    /**
     * Collect the Room Flow.
     *
     * Whenever a game is saved or scores are reset,
     * Room emits an updated list automatically.
     */
    val results by database.appDao()
        .getAllUsers()
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    val goBack: () -> Unit = {
        if (!navController.popBackStack()) {
            navController.navigate("landing")
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,

        // NEW: fixed, aligned Back button.
        topBar = {
            AdventureTopBar(
                title = "Score History",
                onBack = goBack
            )
        }
    ) { innerPadding ->

        /**
         * LazyColumn keeps the header fixed and
         * scrolls only the score history content.
         *
         * It also avoids composing every saved
         * score card at once.
         */
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = if (landscape) 12.dp else 16.dp,
                vertical = if (landscape) 8.dp else 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(
                if (landscape) 8.dp else 14.dp
            )
        ) {

            // Introductory heading.
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        text = "Your Adventures",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Completed maths challenges",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Display three level groups.
            for (level in 1..3) {

                // Room stores the level as a String.
                val levelResults = results
                    .filter { result ->
                        result.level == level.toString()
                    }
                    .sortedByDescending { result ->
                        result.date
                    }

                // The best score for this difficulty.
                val bestScore = levelResults.maxOfOrNull {
                    it.score
                }

                val levelName = when (level) {
                    1 -> "Easy"
                    2 -> "Medium"
                    else -> "Hard"
                }

                // Difficulty heading and record count.
                item(key = "level_header_$level") {

                    ScoreLevelHeader(
                        level = level,
                        levelName = levelName,
                        numberOfGames = levelResults.size,
                        bestScore = bestScore
                    )
                }

                if (levelResults.isEmpty()) {

                    item(key = "empty_level_$level") {

                        Text(
                            text = "No completed games yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(
                                horizontal = 8.dp,
                                vertical = 12.dp
                            )
                        )
                    }

                } else {

                    /**
                     * Display this level's records.
                     *
                     * Items use their Room IDs as stable
                     * identities for list updates.
                     */
                    items(
                        items = levelResults,
                        key = { result -> result.id }
                    ) { result ->

                        ScoreResultCard(
                            result = result,
                            isBest = result.score == bestScore,
                            compact = landscape
                        )
                    }
                }
            }
        }
    }
}

/**
 * Difficulty heading with number of completed games
 * and the best score for the level.
 */
@Composable
private fun ScoreLevelHeader(
    level: Int,
    levelName: String,
    numberOfGames: Int,
    bestScore: Int?
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {

            Text(
                text = "Level $level - $levelName",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "$numberOfGames completed " +
                        if (numberOfGames == 1) "game" else "games",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (bestScore != null) {

            Text(
                text = "Best: $bestScore/10",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * One saved Room record.
 *
 * Every record displays:
 * - Username
 * - Date
 * - Duration in mm:ss
 * - Score
 * - Best-score label where applicable
 */
@Composable
private fun ScoreResultCard(
    result: User,
    isBest: Boolean,
    compact: Boolean
) {

    // Convert the stored epoch milliseconds to a date.
    val dateText = remember(result.date) {

        SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        ).format(Date(result.date))
    }

    val timeText = String.format(
        Locale.US,
        "%02d:%02d",
        result.duration / 60,
        result.duration % 60
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    if (compact) 10.dp else 14.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = result.username,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "$dateText  |  $timeText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (isBest) {

                    Text(
                        text = "★ Best score",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = "${result.score}/10",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
