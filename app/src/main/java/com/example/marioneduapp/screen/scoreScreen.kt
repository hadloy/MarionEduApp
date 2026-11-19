
package com.example.marioneduapp.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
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

private const val ALL_LEVELS = 0
private const val ALL_PLAYERS = "All players"

private const val SORT_NEWEST = "Newest first"
private const val SORT_SCORE = "Highest score"
private const val SORT_FASTEST = "Fastest time"

// Use score, duration and date to rank completed games.
private val leaderboardOrder =
    compareByDescending<User> { it.score }
        .thenBy { it.duration }
        .thenByDescending { it.date }
        .thenByDescending { it.id }

// Treat different capitalisations of a nickname as one player.
private fun playerKey(name: String): String =
    name.trim().lowercase(Locale.ROOT)

private fun levelName(level: Int): String = when (level) {
    1 -> "Easy"
    2 -> "Medium"
    3 -> "Hard"
    else -> "Unknown"
}

@Composable
fun ScoreScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val landscape = isLandscape()
    val context = LocalContext.current.applicationContext

    // Connect to the existing Room database.
    val database = remember(context) {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    // Collect scores whenever Room emits updated records.
    val results by remember(database) {
        database.appDao().getAllUsers()
    }.collectAsStateWithLifecycle(
        initialValue = emptyList<User>()
    )

    // Preserve filters during screen rotation.
    var selectedLevel by rememberSaveable {
        mutableStateOf(ALL_LEVELS)
    }

    var selectedPlayerKey by rememberSaveable {
        mutableStateOf("")
    }

    var selectedSort by rememberSaveable {
        mutableStateOf(SORT_NEWEST)
    }

    // Build unique player names using case-insensitive grouping.
    val players = remember(results) {
        results
            .map { it.username.trim() }
            .filter { it.isNotBlank() }
            .groupBy(::playerKey)
            .toSortedMap()
            .map { (key, names) ->
                key to names.first()
            }
    }

    // Resolve the selected player's readable name.
    val selectedPlayerLabel = players
        .firstOrNull { it.first == selectedPlayerKey }
        ?.second ?: ALL_PLAYERS

    // Filter all completed results without modifying Room.
    val filteredResults = remember(
        results,
        selectedLevel,
        selectedPlayerKey,
        selectedSort
    ) {
        val matching = results.filter { result ->
            val levelMatches =
                selectedLevel == ALL_LEVELS ||
                        result.level == selectedLevel.toString()

            val playerMatches =
                selectedPlayerKey.isBlank() ||
                        playerKey(result.username) == selectedPlayerKey

            levelMatches && playerMatches
        }

        when (selectedSort) {
            SORT_SCORE -> matching.sortedWith(leaderboardOrder)

            SORT_FASTEST -> matching.sortedWith(
                compareBy<User> { it.duration }
                    .thenByDescending { it.score }
                    .thenByDescending { it.date }
                    .thenByDescending { it.id }
            )

            else -> matching.sortedWith(
                compareByDescending<User> { it.date }
                    .thenByDescending { it.id }
            )
        }
    }

    // Show independent leaderboards instead of mixing difficulties.
    val visibleLevels = if (selectedLevel == ALL_LEVELS) {
        listOf(1, 2, 3)
    } else {
        listOf(selectedLevel)
    }

    // Prepare leaderboard data before composing the LazyColumn.
    val leaderboardByLevel = remember(
        filteredResults,
        selectedLevel
    ) {
        visibleLevels.associateWith { level ->
            filteredResults
                .filter { it.level == level.toString() }
                .groupBy { playerKey(it.username) }
                .values
                .mapNotNull { attempts ->
                    attempts.minWithOrNull(leaderboardOrder)
                }
                .sortedWith(leaderboardOrder)
        }
    }

    val goBack: () -> Unit = {
        if (!navController.popBackStack()) {
            navController.navigate("landing")
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AdventureTopBar(
                title = "Score History",
                onBack = goBack
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                horizontal = if (landscape) 12.dp else 16.dp,
                vertical = 10.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            item(key = "intro") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Your Adventures",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Explore achievements and completed games.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Difficulty chips control both leaderboards and history.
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
                    ).forEach { (level, label) ->
                        FilterChip(
                            selected = selectedLevel == level,
                            onClick = { selectedLevel = level },
                            label = { Text(label) }
                        )
                    }
                }
            }

            // Filter by player and sort completed attempts.
            item(key = "player_and_sort") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScoreDropdown(
                        label = "Player",
                        value = selectedPlayerLabel,
                        options = listOf(
                            "" to ALL_PLAYERS
                        ) + players,
                        onSelected = {
                            selectedPlayerKey = it
                        },
                        modifier = Modifier.weight(1f)
                    )

                    ScoreDropdown(
                        label = "Sort",
                        value = selectedSort,
                        options = listOf(
                            SORT_NEWEST to SORT_NEWEST,
                            SORT_SCORE to SORT_SCORE,
                            SORT_FASTEST to SORT_FASTEST
                        ),
                        onSelected = {
                            selectedSort = it
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Display separate rankings for each chosen difficulty.
            for (level in visibleLevels) {

                val leaderboard = leaderboardByLevel[level].orEmpty()

                item(key = "leaderboard_title_$level") {
                    Text(
                        text = "${levelName(level)} Leaderboard",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                if (leaderboard.isEmpty()) {
                    item(key = "leaderboard_empty_$level") {
                        Text(
                            text = "No completed games for this level.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(
                        items = leaderboard,
                        key = { result ->
                            "leaderboard_${level}_${result.id}"
                        }
                    ) { result ->

                        val rank = leaderboard.indexOf(result) + 1

                        LeaderboardCard(
                            rank = rank,
                            result = result,
                            compact = landscape
                        )
                    }
                }
            }

            item(key = "history_title") {
                Text(
                    text = "All Completed Games",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            item(key = "history_count") {
                Text(
                    text = "${filteredResults.size} matching results",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (filteredResults.isEmpty()) {
                item(key = "history_empty") {
                    Text(
                        text = "No completed games match these filters.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                items(
                    items = filteredResults,
                    key = { result ->
                        "history_${result.id}"
                    }
                ) { result ->
                    ScoreResultCard(
                        result = result,
                        compact = landscape
                    )
                }
            }
        }
    }
}

// Reusable dropdown for player and sorting filters.
@Composable
private fun ScoreDropdown(
    label: String,
    value: String,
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
            text = label,
            style = MaterialTheme.typography.labelMedium
        )

        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (key, optionLabel) ->
                DropdownMenuItem(
                    text = { Text(optionLabel) },
                    onClick = {
                        expanded = false
                        onSelected(key)
                    }
                )
            }
        }
    }
}

// Show one player's best attempt for the selected level.
@Composable
private fun LeaderboardCard(
    rank: Int,
    result: User,
    compact: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compact) 8.dp else 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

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
                    text = formatDuration(result.duration),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "${result.score}/10",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Keep every completed round in the full history.
@Composable
private fun ScoreResultCard(
    result: User,
    compact: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compact) 8.dp else 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                    text = "${levelName(result.level.toIntOrNull() ?: 0)}" +
                            " · ${formatDate(result.date)}" +
                            " · ${formatDuration(result.duration)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "${result.score}/10",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat(
        "dd MMM yyyy",
        Locale.getDefault()
    ).format(Date(timestamp))

private fun formatDuration(seconds: Int): String =
    String.format(
        Locale.US,
        "%02d:%02d",
        seconds / 60,
        seconds % 60
    )
