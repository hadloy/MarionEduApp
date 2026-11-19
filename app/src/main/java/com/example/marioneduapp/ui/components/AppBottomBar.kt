package com.example.marioneduapp.ui.components

import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shared bottom navigation for Maths Adventure.
 *
 * Four destinations:
 * - Home
 * - Play
 * - Scores
 * - Settings
 *
 * Updated to:
 * - Respect the Android gesture navigation area.
 * - Fit smaller landscape screens.
 * - Keep a consistent active-tab highlight.
 * - Provide large clickable regions.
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

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,

        /**
         * Reserve space for the Android navigation
         * gesture indicator.
         *
         * This is the main correction for the
         * overlapping labels in your screenshots.
         */
        modifier = Modifier.navigationBarsPadding()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(
                    if (landscape) 52.dp else 64.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            BottomBarItem(
                title = "Home",
                symbol = "⌂",
                selected = selectedDestination == "home",
                compact = landscape,
                onClick = onHome,
                modifier = Modifier.weight(1f)
            )

            BottomBarItem(
                title = "Play",
                symbol = "▶",
                selected = selectedDestination == "game",
                compact = landscape,
                onClick = onPlay,
                modifier = Modifier.weight(1f)
            )

            BottomBarItem(
                title = "Scores",
                symbol = "★",
                selected = selectedDestination == "score",
                compact = landscape,
                onClick = onScores,
                modifier = Modifier.weight(1f)
            )

            BottomBarItem(
                title = "Settings",
                symbol = "⚙",
                selected = selectedDestination == "setting",
                compact = landscape,
                onClick = onSettings,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * One navigation destination.
 *
 * The entire tab is clickable, not just the symbol.
 *
 * selected is also exposed to accessibility services.
 */
@Composable
private fun BottomBarItem(
    title: String,
    symbol: String,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val itemColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .semantics {
                this.selected = selected
            }
            .clickable(
                role = Role.Tab,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 1.dp else 2.dp,
            alignment = Alignment.CenterVertically
        )
    ) {

        // A small symbol above the destination label.
        Text(
            text = symbol,
            fontSize = if (compact) 19.sp else 23.sp,
            fontWeight = FontWeight.Bold,
            color = itemColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )

        // Label remains readable in both orientations.
        Text(
            text = title,
            fontSize = if (compact) 11.sp else 13.sp,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Medium
            },
            color = itemColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
