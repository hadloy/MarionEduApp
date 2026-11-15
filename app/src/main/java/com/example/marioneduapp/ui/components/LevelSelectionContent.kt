package com.example.marioneduapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.marioneduapp.ui.theme.AdventureDarkPurple
import com.example.marioneduapp.ui.theme.AdventureGreen
import com.example.marioneduapp.ui.theme.AdventureLavender
import com.example.marioneduapp.ui.theme.AdventureMint
import com.example.marioneduapp.ui.theme.AdventureYellow

/**
 * Level Selection screen content.
 *
 * Displays three difficulty levels:
 * - Easy
 * - Medium
 * - Hard
 *
 * The selected level is returned through onLevelSelected.
 * This component does not create questions itself.
 */
@Composable
fun LevelSelectionContent(
    username: String,
    landscape: Boolean,
    onLevelSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (landscape) 10.dp else 18.dp
        )
    ) {

        // Personal greeting using the nickname from Landing.
        Text(
            text = "Welcome, $username!",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        // Main instruction.
        Text(
            text = "Choose Your Adventure",
            style = if (landscape) {
                MaterialTheme.typography.titleLarge
            } else {
                MaterialTheme.typography.headlineSmall
            },
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Pick a level to begin!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (landscape) {

            /**
             * LANDSCAPE
             *
             * Three cards share the available width.
             * Each card stays at least 76dp tall.
             */
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                LevelCard(
                    title = "Easy",
                    subtitle = "Start exploring",
                    symbol = "+",
                    background = AdventureMint,
                    foreground = AdventureGreen,
                    compact = true,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onLevelSelected(1)
                    }
                )

                LevelCard(
                    title = "Medium",
                    subtitle = "Keep growing",
                    symbol = "×",
                    background = AdventureLavender,
                    foreground = AdventureDarkPurple,
                    compact = true,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onLevelSelected(2)
                    }
                )

                LevelCard(
                    title = "Hard",
                    subtitle = "Challenge yourself",
                    symbol = "÷",
                    background = AdventureYellow,
                    foreground = AdventureDarkPurple,
                    compact = true,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onLevelSelected(3)
                    }
                )
            }

        } else {

            /**
             * PORTRAIT
             *
             * Cards appear vertically and are at least 88dp tall.
             * The larger area makes them easier to read and tap.
             */
            LevelCard(
                title = "Easy",
                subtitle = "Start exploring",
                symbol = "+",
                background = AdventureMint,
                foreground = AdventureGreen,
                compact = false,
                onClick = {
                    onLevelSelected(1)
                }
            )

            LevelCard(
                title = "Medium",
                subtitle = "Keep growing",
                symbol = "×",
                background = AdventureLavender,
                foreground = AdventureDarkPurple,
                compact = false,
                onClick = {
                    onLevelSelected(2)
                }
            )

            LevelCard(
                title = "Hard",
                subtitle = "Challenge yourself",
                symbol = "÷",
                background = AdventureYellow,
                foreground = AdventureDarkPurple,
                compact = false,
                onClick = {
                    onLevelSelected(3)
                }
            )
        }
    }
}

/**
 * One selectable difficulty card.
 *
 * @param title Difficulty name.
 * @param subtitle Short description.
 * @param symbol Maths symbol displayed at the left.
 * @param compact Whether to use landscape dimensions.
 * @param onClick Starts the selected difficulty.
 */
@Composable
private fun LevelCard(
    title: String,
    subtitle: String,
    symbol: String,
    background: Color,
    foreground: Color,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(
                min = if (compact) 76.dp else 88.dp
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = background,
            contentColor = foreground
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (compact) 12.dp else 18.dp,
                    vertical = if (compact) 12.dp else 16.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                if (compact) 10.dp else 16.dp
            )
        ) {

            // A large maths symbol helps identify each level.
            Text(
                text = symbol,
                fontSize = if (compact) 28.sp else 34.sp,
                fontWeight = FontWeight.Bold,
                color = foreground
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                // Difficulty title.
                Text(
                    text = title,
                    fontSize = if (compact) 17.sp else 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = foreground
                )

                // Short, readable difficulty description.
                Text(
                    text = subtitle,
                    fontSize = if (compact) 14.sp else 16.sp,
                    color = foreground
                )
            }
        }
    }
}
