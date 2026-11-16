package com.example.marioneduapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.Role

/**
 * Shared navigation bar for Maths Adventure.
 *
 * Navigation destinations:
 * - Home
 * - Play
 * - Scores
 * - Settings
 *
 * We use text symbols instead of Material Icons,
 * avoiding the need for an additional dependency.
 *
 * AppNav handles the actual navigation.
 */
@Composable
fun AppBottomBar(
    selectedDestination: String,
    landscape: Boolean,
    onHome: () -> Unit,
    onPlay: () -> Unit,
    onScores: () -> Unit,
    onSettings: () -> Unit
) {

    // Use theme-aware colours in light and dark mode.
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(
                    if (landscape) 52.dp else 70.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // HOME TAB
            BottomBarItem(
                title = "Home",
                symbol = "⌂",
                selected = selectedDestination == "home",
                onClick = onHome,
                modifier = Modifier.weight(1f)
            )

            // PLAY TAB
            BottomBarItem(
                title = "Play",
                symbol = "▶",
                selected = selectedDestination == "game",
                onClick = onPlay,
                modifier = Modifier.weight(1f)
            )

            // SCORE HISTORY TAB
            BottomBarItem(
                title = "Scores",
                symbol = "★",
                selected = selectedDestination == "score",
                onClick = onScores,
                modifier = Modifier.weight(1f)
            )

            // SETTINGS TAB
            BottomBarItem(
                title = "Settings",
                symbol = "⚙",
                selected = selectedDestination == "setting",
                onClick = onSettings,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Displays one clickable navigation item.
 *
 * The symbol is displayed above the label.
 *
 * The active destination uses the primary colour,
 * while other destinations use a secondary colour.
 */
@Composable
private fun BottomBarItem(
    title: String,
    symbol: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    // Highlight the currently selected destination.
    val itemColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                role = Role.Tab,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Symbol replacing the Material Icon.
        Text(
            text = symbol,
            fontSize = if (selected) 26.sp else 24.sp,
            fontWeight = FontWeight.Bold,
            color = itemColor,
            textAlign = TextAlign.Center
        )

        // Navigation destination label.
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = itemColor,
            textAlign = TextAlign.Center
        )
    }
}
