
package com.example.marioneduapp.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.room.Room

import com.example.marioneduapp.R
import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.database.User
import com.example.marioneduapp.ui.components.AdventureTopBar
import com.example.marioneduapp.ui.components.isLandscape

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val SORT_NEWEST = "Newest first"
private const val SORT_OLDEST = "Oldest first"
private const val SORT_SCORE_HIGH = "Highest score"
private const val SORT_SCORE_LOW = "Lowest score"
private const val SORT_TIME_SHORT = "Shortest time"
private const val SORT_TIME_LONG = "Longest time"

// Group nicknames regardless of capitalisation.
private fun scoreboardPlayerKey(name: String): String =
    name.trim().lowercase(Locale.ROOT)

// Rank by score, duration and date.
private val scoreboardRanking =
    compareByDescending<User> { it.score }
        .thenBy { it.duration }
        .thenByDescending { it.date }
        .thenByDescending { it.id }

// Convert numeric levels to readable names.
private fun scoreboardLevelName(level: Int): String =
    when (level) {
        1 -> "Easy"
        2 -> "Medium"
        3 -> "Hard"
        else -> "Unknown"
    }

// Format the saved game date.
private fun scoreboardDate(timestamp: Long): String =
    SimpleDateFormat(
        "dd MMM yyyy",
        Locale.getDefault()
    ).format(Date(timestamp))

// Display game duration in minutes and seconds.
private fun scoreboardTime(seconds: Int): String =
    String.format(
        Locale.US,
        "%02d:%02d",
        seconds / 60,
        seconds % 60
    )

@Composable
fun ScoreScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current.applicationContext
    val landscape = isLandscape()

    // Select background according to the active app theme.
    val isDarkMode =
        MaterialTheme.colorScheme.background.luminance() < 0.5f

    val backgroundResource = if (isDarkMode) {
        R.drawable.bg_general_dark
    } else {
        R.drawable.bg_general_light
    }

    // Open the existing Room database.
    val database = remember(context) {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    // Observe stored scores automatically.
    val results by remember(database) {
        database.appDao().getAllUsers()
    }.collectAsStateWithLifecycle(
        initialValue = emptyList<User>()
    )

    // Preserve selected filters across rotation.
    var selectedLevel by rememberSaveable {
        mutableStateOf(0)
    }

    var selectedPlayerKey by rememberSaveable {
        mutableStateOf("")
    }

    var selectedSort by rememberSaveable {
        mutableStateOf(SORT_NEWEST)
    }

    // Build a unique list of player nicknames.
    val players = remember(results) {
        results
            .map { it.username.trim() }
            .filter { it.isNotBlank() }
            .groupBy(::scoreboardPlayerKey)
            .toSortedMap()
            .map { (key, names) ->
                key to names.first()
            }
    }

    val playerLabel = players
        .firstOrNull { it.first == selectedPlayerKey }
        ?.second ?: "All players"

    // Filter results by level and selected player.
    val matchingResults = remember(
        results,
        selectedLevel,
        selectedPlayerKey
    ) {
        results.filter { result ->

            val levelMatches =
                selectedLevel == 0 ||
                        result.level == selectedLevel.toString()

            val playerMatches =
                selectedPlayerKey.isBlank() ||
                        scoreboardPlayerKey(result.username) ==
                        selectedPlayerKey

            levelMatches && playerMatches
        }
    }

    // Sort the complete game history.
    val sortedHistory = remember(
        matchingResults,
        selectedSort
    ) {
        when (selectedSort) {

            SORT_OLDEST -> matchingResults.sortedWith(
                compareBy<User> { it.date }
                    .thenBy { it.id }
            )

            SORT_SCORE_HIGH ->
                matchingResults.sortedWith(scoreboardRanking)

            SORT_SCORE_LOW -> matchingResults.sortedWith(
                compareBy<User> { it.score }
                    .thenBy { it.duration }
                    .thenByDescending { it.date }
            )

            SORT_TIME_SHORT -> matchingResults.sortedWith(
                compareBy<User> { it.duration }
                    .thenByDescending { it.score }
                    .thenByDescending { it.date }
            )

            SORT_TIME_LONG -> matchingResults.sortedWith(
                compareByDescending<User> { it.duration }
                    .thenByDescending { it.score }
                    .thenByDescending { it.date }
            )

            else -> matchingResults.sortedWith(
                compareByDescending<User> { it.date }
                    .thenByDescending { it.id }
            )
        }
    }

    // Keep one highest-ranking attempt per player.
    val leaderboard = remember(
        matchingResults,
        selectedLevel
    ) {
        if (selectedLevel == 0) {
            emptyList()
        } else {
            matchingResults
                .groupBy {
                    scoreboardPlayerKey(it.username)
                }
                .values
                .mapNotNull { attempts ->
                    attempts.minWithOrNull(scoreboardRanking)
                }
                .sortedWith(scoreboardRanking)
        }
    }

    // Calculate summary statistics.
    val totalRounds = matchingResults.size

    val uniquePlayers = matchingResults
        .map { scoreboardPlayerKey(it.username) }
        .distinct()
        .size

    val topScore = matchingResults.maxOfOrNull {
        it.score
    }

    val onBack: () -> Unit = {
        if (!navController.popBackStack()) {
            navController.navigate("landing")
        }
    }

    // Draw the theme-appropriate fantasy background.
    Scaffold(
        modifier = modifier.paint(
            painter = painterResource(id = backgroundResource),
            contentScale = ContentScale.Crop
        ),
        containerColor = Color.Transparent,
        topBar = {
            AdventureTopBar(
                title = "Scoreboard",
                onBack = onBack
            )
        }
    ) { innerPadding ->

        // Scroll the scoreboard without moving the background.
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                horizontal = if (landscape) 12.dp else 16.dp,
                vertical = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            item(key = "summary") {
                ScoreboardSummary(
                    rounds = totalRounds,
                    players = uniquePlayers,
                    topScore = topScore,
                    compact = landscape
                )
            }

            // Show all difficulties or one selected level.
            item(key = "level_filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0 to "All",
                        1 to "Easy",
                        2 to "Medium",
                        3 to "Hard"
                    ).forEach { (level, title) ->
                        FilterChip(
                            selected = selectedLevel == level,
                            onClick = {
                                selectedLevel = level
                            },
                            label = {
                                Text(title)
                            }
                        )
                    }
                }
            }

            // Provide player filtering and sorting.
            item(key = "dropdowns") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    ScoreboardDropdown(
                        title = "Player",
                        selected = playerLabel,
                        options = listOf(
                            "" to "All players"
                        ) + players,
                        onSelected = { key ->
                            selectedPlayerKey = key
                        },
                        modifier = Modifier.weight(1f)
                    )

                    ScoreboardDropdown(
                        title = "Sort by",
                        selected = selectedSort,
                        options = listOf(
                            SORT_NEWEST to SORT_NEWEST,
                            SORT_OLDEST to SORT_OLDEST,
                            SORT_SCORE_HIGH to SORT_SCORE_HIGH,
                            SORT_SCORE_LOW to SORT_SCORE_LOW,
                            SORT_TIME_SHORT to SORT_TIME_SHORT,
                            SORT_TIME_LONG to SORT_TIME_LONG
                        ),
                        onSelected = { sort ->
                            selectedSort = sort
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Display rankings for an individual level.
            if (selectedLevel != 0) {

                item(key = "ranking_title") {
                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "${scoreboardLevelName(selectedLevel)} Rankings",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Best round per player",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (leaderboard.isEmpty()) {

                    item(key = "empty_ranking") {
                        ScoreboardEmptyMessage(
                            "No rankings for this selection yet."
                        )
                    }

                } else {

                    items(
                        count = leaderboard.size,
                        key = { index ->
                            "rank_${leaderboard[index].id}"
                        }
                    ) { index ->
                        ScoreboardRankRow(
                            rank = index + 1,
                            result = leaderboard[index]
                        )
                    }
                }
            }

            item(key = "history_heading") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedLevel == 0) {
                            "All Completed Games"
                        } else {
                            "${scoreboardLevelName(selectedLevel)} History"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "$totalRounds rounds",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Display the full history or an empty-state message.
            if (sortedHistory.isEmpty()) {

                item(key = "empty_history") {
                    ScoreboardEmptyMessage(
                        "No completed games match these filters."
                    )
                }

            } else {

                item(key = "table_header") {
                    ScoreboardTableHeader()
                }

                items(
                    items = sortedHistory,
                    key = { result ->
                        "result_${result.id}"
                    }
                ) { result ->
                    ScoreboardResultRow(result)
                }
            }
        }
    }
}

// Summary of stored games and players.
@Composable
private fun ScoreboardSummary(
    rounds: Int,
    players: Int,
    topScore: Int?,
    compact: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Column(
            modifier = Modifier.padding(
                if (compact) 12.dp else 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "EVERY ADVENTURE COUNTS",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {

                ScoreboardStatistic(
                    value = rounds.toString(),
                    label = "Rounds",
                    modifier = Modifier.weight(1f)
                )

                ScoreboardStatistic(
                    value = players.toString(),
                    label = "Players",
                    modifier = Modifier.weight(1f)
                )

                ScoreboardStatistic(
                    value = topScore?.let { "$it/10" } ?: "—",
                    label = "Top Score",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// Reusable scoreboard statistic.
@Composable
private fun ScoreboardStatistic(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {

        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            textAlign = TextAlign.Center
        )
    }
}

// Reusable dropdown for player selection and sorting.
@Composable
private fun ScoreboardDropdown(
    title: String,
    selected: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )

        Box {

            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(
                    horizontal = 8.dp,
                    vertical = 6.dp
                )
            ) {
                Text(
                    text = selected,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                }
            ) {
                options.forEach { (key, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            expanded = false
                            onSelected(key)
                        }
                    )
                }
            }
        }
    }
}

// Display one player's best result at a selected level.
@Composable
private fun ScoreboardRankRow(
    rank: Int,
    result: User
) {
    val colors = MaterialTheme.colorScheme

    val rankColor = when (rank) {
        1 -> Color(0xFFFFC857)
        2 -> Color(0xFFDAD1FA)
        3 -> Color(0xFFCDEDE3)
        else -> colors.surfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = rankColor
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#$rank",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF382A78)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {

                Text(
                    text = result.username.trim(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Completed in ${scoreboardTime(result.duration)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }

            Text(
                text = "${result.score}/10",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.primary
            )
        }
    }
}

// Header for the four result columns.
@Composable
private fun ScoreboardTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 8.dp,
                vertical = 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ScoreboardHeaderText(
            "PLAYER",
            Modifier.weight(2.1f)
        )

        ScoreboardHeaderText(
            "LEVEL",
            Modifier.weight(1.25f)
        )

        ScoreboardHeaderText(
            "SCORE",
            Modifier.weight(1f)
        )

        ScoreboardHeaderText(
            "TIME",
            Modifier.weight(1f)
        )
    }
}

// Consistent header labels for the result table.
@Composable
private fun ScoreboardHeaderText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1
    )
}

// Display a completed game stored in Room.
@Composable
private fun ScoreboardResultRow(
    result: User
) {
    val colors = MaterialTheme.colorScheme
    val level = result.level.toIntOrNull() ?: 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        border = BorderStroke(
            1.dp,
            colors.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 8.dp,
                    vertical = 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(2.1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {

                Text(
                    text = result.username.trim(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = scoreboardDate(result.date),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier.weight(1.25f),
                contentAlignment = Alignment.CenterStart
            ) {
                ScoreboardLevelBadge(level)
            }

            Text(
                text = "${result.score}/10",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = colors.primary,
                maxLines = 1
            )

            Text(
                text = scoreboardTime(result.duration),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

// Draw consistent Easy, Medium and Hard badges.
@Composable
private fun ScoreboardLevelBadge(
    level: Int
) {
    val background = when (level) {
        1 -> Color(0xFFCDEDE3)
        2 -> Color(0xFFDAD1FA)
        3 -> Color(0xFFFFC857)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Surface(
        modifier = Modifier.width(58.dp),
        color = background,
        shape = RoundedCornerShape(7.dp)
    ) {
        Box(
            modifier = Modifier.padding(
                horizontal = 2.dp,
                vertical = 8.dp
            ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = scoreboardLevelName(level),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF382A78),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

// Display feedback when no matching results are found.
@Composable
private fun ScoreboardEmptyMessage(
    message: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
