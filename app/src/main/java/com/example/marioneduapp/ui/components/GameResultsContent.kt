package com.example.marioneduapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Displays the final results of a Maths Adventure round.
 *
 * This Composable is responsible only for presentation.
 *
 * The gameplay ViewModel remains responsible for:
 * - Calculating the score
 * - Measuring duration
 * - Saving results to Room
 * - Starting or restarting game sessions
 *
 * The parent GameScreen provides the callbacks.
 */
@Composable
fun GameResultsContent(
    username: String,
    levelName: String,
    score: Int,
    totalQuestions: Int,
    formattedTime: String,
    landscape: Boolean,
    onPlayAgain: () -> Unit,
    onChangeLevel: () -> Unit,
    onScoreHistory: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 780.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (landscape) 8.dp else 16.dp
        )
    ) {

        // Main results heading.
        Text(
            text = "Adventure Complete!",
            style = if (landscape) {
                MaterialTheme.typography.titleLarge
            } else {
                MaterialTheme.typography.headlineSmall
            },
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        // Display the player's nickname and completed level.
        Text(
            text = "Well done, $username! Level $levelName completed.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        /**
         * Two equal result cards.
         *
         * weight(1f) gives each card half of the available width.
         * This makes score and duration equally important.
         */
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            ResultCard(
                label = "Your score",
                value = "$score/$totalQuestions",
                modifier = Modifier.weight(1f),
                compact = landscape
            )

            ResultCard(
                label = "Time",
                value = formattedTime,
                modifier = Modifier.weight(1f),
                compact = landscape
            )
        }

        /**
         * Action buttons.
         *
         * Portrait:
         * Three full-width buttons stacked vertically.
         *
         * Landscape:
         * Three equal-width buttons placed horizontally.
         *
         * The shared AdventureButton already handles
         * text size, button height and theme colours.
         */
        if (landscape) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                AdventureButton(
                    text = "Play Again",
                    compact = true,
                    modifier = Modifier.weight(1f),
                    onClick = onPlayAgain
                )

                AdventureButton(
                    text = "Change Level",
                    compact = true,
                    secondary = true,
                    modifier = Modifier.weight(1f),
                    onClick = onChangeLevel
                )

                AdventureButton(
                    text = "Score History",
                    compact = true,
                    secondary = true,
                    modifier = Modifier.weight(1f),
                    onClick = onScoreHistory
                )
            }

        } else {

            AdventureButton(
                text = "Play Again",
                onClick = onPlayAgain
            )

            AdventureButton(
                text = "Choose Another Level",
                secondary = true,
                onClick = onChangeLevel
            )

            AdventureButton(
                text = "Score History",
                secondary = true,
                onClick = onScoreHistory
            )
        }
    }
}

/**
 * A reusable card showing one results statistic.
 *
 * Examples:
 * - Your score: 8/10
 * - Time: 03:24
 *
 * Colours are taken from MaterialTheme so that
 * the cards remain readable in Light and Dark mode.
 */
@Composable
private fun ResultCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 12.dp,
                    vertical = if (compact) 10.dp else 18.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            // Example: "Your score".
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center
            )

            // Display the actual score or duration prominently.
            Text(
                text = value,
                fontSize = if (compact) 24.sp else 30.sp,
                lineHeight = if (compact) 29.sp else 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
