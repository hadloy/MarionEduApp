package com.example.marioneduapp.screen

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.marioneduapp.background.ProgressStorage
import com.example.marioneduapp.background.ProgressWorkScheduler
import com.example.marioneduapp.ui.components.AdventureTopBar
import com.example.marioneduapp.ui.components.isLandscape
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
    var revision by remember { mutableIntStateOf(0) }

    // Update the screen when the worker saves a newer summary.
    DisposableEffect(context) {
        val prefs = context.getSharedPreferences(
            "maths_learning_progress", Context.MODE_PRIVATE
        )
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            revision++
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    // Refresh a consenting player's saved summaries when revisiting.
    LaunchedEffect(username) {
        if (ProgressStorage.isEnabled(context, username)) {
            ProgressWorkScheduler.updateSchedule(context)
            ProgressWorkScheduler.refresh(context)
        }
    }

    val enabled = remember(username, revision) {
        ProgressStorage.isEnabled(context, username)
    }
    val summary = remember(username, enabled, revision) {
        ProgressStorage.readSummary(context, username)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AdventureTopBar(
                title = "Learning Progress",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = if (landscape) 6.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (landscape) 8.dp else 14.dp)
        ) {
            Text(
                text = "Your learning, your choice",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "For ${username.trim()}. Maths Adventure already saves your nickname, " +
                    "level, score, time and date for Scoreboard. This optional feature " +
                    "uses those completed rounds to prepare a weekly summary on this device.",
                style = MaterialTheme.typography.bodyMedium
            )
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Weekly progress summaries",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Optional · Off by default · No reminders",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { checked ->
                            ProgressStorage.setEnabled(context, username, checked)
                            ProgressWorkScheduler.updateSchedule(context)
                            if (checked) ProgressWorkScheduler.refresh(context)
                            revision++
                        }
                    )
                }
            }
            Text(
                text = "Switching this off stops future summary updates for this nickname " +
                    "and removes its saved summary. Your normal game scores stay available. " +
                    "There are no notifications, accounts or advertising analytics.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!enabled) {
                ProgressMessage("Weekly summaries are off. You can still play and view scores.")
            } else if (summary == null) {
                ProgressMessage("Preparing your first summary. Keep playing as normal.")
            } else {
                val weekly = summary.optInt("weeklyRounds", 0)
                val total = summary.optInt("totalRounds", 0)
                val updatedAt = summary.optLong("updatedAt", 0L)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProgressNumber("This week", weekly.toString(), Modifier.weight(1f))
                    ProgressNumber("All rounds", total.toString(), Modifier.weight(1f))
                }
                Text(
                    text = "Last 7 days, by difficulty",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                for (level in 1..3) {
                    val name = when (level) {
                        1 -> "Easy"
                        2 -> "Medium"
                        else -> "Hard"
                    }
                    val rounds = summary.optInt("level${level}Rounds", 0)
                    val average = if (summary.isNull("level${level}Average")) {
                        "—"
                    } else {
                        String.format(
                            Locale.US, "%.1f/10", summary.optDouble("level${level}Average")
                        )
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "$rounds completed ${if (rounds == 1) "round" else "rounds"}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                "Average $average",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                Text(
                    text = "Scores are shown separately by difficulty, not used to rank " +
                        "children against one another.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (updatedAt > 0L) {
                    Text(
                        text = "Updated: " + SimpleDateFormat(
                            "dd MMM, HH:mm", Locale.getDefault()
                        ).format(Date(updatedAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressNumber(title: String, number: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(number, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ProgressMessage(message: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(message, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
    }
}
