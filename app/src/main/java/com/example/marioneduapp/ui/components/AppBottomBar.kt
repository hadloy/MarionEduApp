
package com.example.marioneduapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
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

@Composable
fun AppBottomBar(
    selectedDestination: String,
    landscape: Boolean,
    onHome: () -> Unit,
    onScores: () -> Unit,
    onSettings: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    // Fill the entire bottom area, including system navigation space.
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.surface,
        tonalElevation = 3.dp,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.navigationBars.only(
                        WindowInsetsSides.Horizontal +
                                WindowInsetsSides.Bottom
                    )
                )
                .height(
                    if (landscape) 48.dp else 64.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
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

@Composable
private fun BottomBarItem(
    title: String,
    symbol: String,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    val itemColor = if (selected) {
        colors.primary
    } else {
        colors.onSurfaceVariant
    }

    val itemModifier = modifier
        .fillMaxHeight()
        .semantics {
            this.selected = selected
        }
        .clickable(
            role = Role.Tab,
            onClick = onClick
        )

    if (compact) {

        // Compact horizontal tabs in landscape.
        Row(
            modifier = itemModifier,
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = symbol,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = itemColor,
                maxLines = 1
            )

            Text(
                text = title,
                modifier = Modifier.padding(start = 6.dp),
                fontSize = 13.sp,
                fontWeight = if (selected) {
                    FontWeight.Bold
                } else {
                    FontWeight.Medium
                },
                color = itemColor,
                maxLines = 1
            )
        }

    } else {

        // Vertical tabs in portrait.
        Column(
            modifier = itemModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = symbol,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = itemColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Text(
                text = title,
                fontSize = 13.sp,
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
}
