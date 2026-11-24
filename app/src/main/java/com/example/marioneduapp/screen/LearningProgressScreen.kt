
package com.example.marioneduapp.screen

import android.content.Context
import android.content.SharedPreferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.navigation.NavHostController

import com.example.marioneduapp.background.ProgressStorage
import com.example.marioneduapp.background.ProgressWorkScheduler
import com.example.marioneduapp.ui.components.AdventureTopBar
import com.example.marioneduapp.ui.components.isLandscape

import org.json.JSONObject

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LearningProgressScreen(
    navController: NavHostController,
    username: String
) {
    val context = LocalContext.current.applicationContext
    val landscape = isLandscape()

    // Refresh Compose when locally saved progress changes.
    var revision by remember {
        mutableIntStateOf(0)
    }

    // Keep the explanation optional but always accessible.
    var privacyExpanded by rememberSaveable {
        mutableStateOf(value = false)
    }

    // Listen for changes saved by WorkManager.
    DisposableEffect(context) {
        val preferences = context.getSharedPreferences(
            "maths_learning_progress",
            Context.MODE_PRIVATE
        )

        val listener =
            SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
                revision++
            }

        preferences.registerOnSharedPreferenceChangeListener(listener)

        onDispose {
            preferences.unregisterOnSharedPreferenceChangeListener(
                listener
            )
        }
    }

    // Refresh an existing summary only after opt-in.
    LaunchedEffect(username) {
        if (ProgressStorage.isEnabled(context, username)) {
            ProgressWorkScheduler.updateSchedule(context)
            ProgressWorkScheduler.refresh(context)
        }
    }

    // Read the choice and summary for this player only.
    val enabled = remember(username, revision) {
        ProgressStorage.isEnabled(context, username)
    }

    val summary = remember(username, enabled, revision) {
        ProgressStorage.readSummary(context, username)
    }

    // A switch change also updates the background work schedule.
    val changeEnabled: (Boolean) -> Unit = { checked ->
        ProgressStorage.setEnabled(context, username, checked)
        ProgressWorkScheduler.updateSchedule(context)

        if (checked) {
            ProgressWorkScheduler.refresh(context)
        }

        revision++
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AdventureTopBar(
                title = "Learning Progress",
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    ) { innerPadding ->

        // Only the whole page scrolls, not individual text cards.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = if (landscape) 12.dp else 16.dp,
                    vertical = if (landscape) 6.dp else 10.dp
                ),
            verticalArrangement = Arrangement.spacedBy(
                if (landscape) 6.dp else 10.dp
            )
        ) {

            if (landscape) {

                // Keep consent on the left and results on the right.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProgressHeading(username)

                        ProgressConsentSwitch(
                            enabled = enabled,
                            onCheckedChange = changeEnabled
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1.2f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ProgressSummary(
                            enabled = enabled,
                            summary = summary,
                            compact = true
                        )
                    }
                }

            } else {

                // Portrait presents the same information vertically.
                ProgressHeading(username)

                ProgressConsentSwitch(
                    enabled = enabled,
                    onCheckedChange = changeEnabled
                )

                ProgressSummary(
                    enabled = enabled,
                    summary = summary,
                    compact = false
                )
            }

            // The privacy explanation spans full width in both layouts.
            ProgressPrivacyExplanation(
                expanded = privacyExpanded,
                onToggle = {
                    privacyExpanded = !privacyExpanded
                }
            )
        }
    }
}

// Explain the purpose without asking users to play more.
@Composable
private fun ProgressHeading(
    username: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = "Your learning, your choice",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Weekly summaries for ${username.trim()}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// The weekly summary is optional and off for new players.
@Composable
private fun ProgressConsentSwitch(
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Weekly progress summaries",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Optional · No reminders",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(
                checked = enabled,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

// Display statistics only if this player opted in.
@Composable
private fun ProgressSummary(
    enabled: Boolean,
    summary: JSONObject?,
    compact: Boolean
) {
    when {
        !enabled -> {
            ProgressMessage(
                "Summaries are off. You can still play and view scores."
            )
        }

        summary == null -> {
            ProgressMessage(
                "Preparing your summary from saved results."
            )
        }

        else -> {
            val weeklyRounds = summary.optInt("weeklyRounds", 0)
            val totalRounds = summary.optInt("totalRounds", 0)
            val updatedAt = summary.optLong("updatedAt", 0L)

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    if (compact) 4.dp else 8.dp
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProgressStatCard(
                        title = "This week",
                        value = weeklyRounds.toString(),
                        modifier = Modifier.weight(1f),
                        compact = compact
                    )

                    ProgressStatCard(
                        title = "All rounds",
                        value = totalRounds.toString(),
                        modifier = Modifier.weight(1f),
                        compact = compact
                    )
                }

                Text(
                    text = "Last 7 days, by difficulty",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                // Do not combine different difficulties into one ranking.
                for (level in 1..3) {
                    val name = when (level) {
                        1 -> "Easy"
                        2 -> "Medium"
                        else -> "Hard"
                    }

                    val count = summary.optInt(
                        "level${level}Rounds",
                        0
                    )

                    val averageKey = "level${level}Average"

                    val average = if (
                        !summary.has(averageKey) ||
                        summary.isNull(averageKey)
                    ) {
                        "—"
                    } else {
                        String.format(
                            Locale.US,
                            "%.1f/10",
                            summary.optDouble(averageKey)
                        )
                    }

                    ProgressDifficultyCard(
                        title = name,
                        rounds = count,
                        average = average,
                        compact = compact
                    )
                }

                if (updatedAt > 0) {
                    val currentLocale = LocalConfiguration.current.locales[0] ?: Locale.US
                    Text(
                        text = "Updated " + SimpleDateFormat(
                            "dd MMM, HH:mm",
                            currentLocale
                        ).format(Date(updatedAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// Keep the primary statistics compact.
@Composable
private fun ProgressStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    compact: Boolean
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = if (compact) 5.dp else 9.dp
            ),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

// Show completed rounds and averages for one level.
@Composable
private fun ProgressDifficultyCard(
    title: String,
    rounds: Int,
    average: String,
    compact: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(9.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 10.dp,
                    vertical = if (compact) 4.dp else 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "$rounds completed " +
                            if (rounds == 1) "round" else "rounds",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = average,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Average score",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Allow the player to read the entire privacy explanation.
@Composable
private fun ProgressPrivacyExplanation(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TextButton(
            onClick = onToggle
        ) {
            Text(
                if (expanded) {
                    "Hide privacy explanation −"
                } else {
                    "How is my data used? +"
                }
            )
        }

        if (expanded) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Maths Adventure saves your nickname, " +
                                "difficulty, score, duration and date " +
                                "on this device so you can view your results.",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "If you turn on weekly summaries, " +
                                "WorkManager uses those completed games " +
                                "to calculate progress for your nickname. " +
                                "It does not record extra taps or answers.",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "Turning summaries off stops future " +
                                "updates for your nickname and removes " +
                                "its calculated summary. Existing game " +
                                "scores remain available.",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "The feature has no reminders or " +
                                "advertising analytics. You can delete " +
                                "saved scores in Settings.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

// Explain unavailable progress without prompting more gameplay.
@Composable
private fun ProgressMessage(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(10.dp),
            style = MaterialTheme.typography.bodySmall
        )
    }
}
