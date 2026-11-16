package com.example.marioneduapp.ui.components.puzzle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.marioneduapp.data.model.NumberPyramid
import com.example.marioneduapp.ui.theme.AdventureDarkPurple
import com.example.marioneduapp.ui.theme.AdventureGreen
import com.example.marioneduapp.ui.theme.AdventureLavender
import com.example.marioneduapp.ui.theme.AdventureMint
import com.example.marioneduapp.ui.theme.AdventurePurple

/**
 * Displays a number pyramid maths challenge.
 *
 * Each upper block equals the sum of two blocks below.
 *
 * The missing block now displays a question mark only.
 * Answers are selected using the shared AnswerChoices
 * component in GameScreen.
 */
@Composable
fun NumberPyramidCard(
    pyramid: NumberPyramid,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 6.dp else 12.dp
        )
    ) {

        Text(
            text = "Number Pyramid",
            style = if (compact) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.titleLarge
            },
            fontWeight = FontWeight.Bold
        )

        // Explain the mathematical rule in portrait.
        if (!compact) {
            Text(
                text = "Each block is the sum of the two below it.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        /**
         * Measure available width.
         *
         * This lets the three bottom blocks fit on
         * smaller Android devices without clipping.
         */
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {

            val gap = if (compact) 5.dp else 8.dp

            val preferredWidth = if (compact) 82.dp else 104.dp

            val tileWidth = minOf(
                preferredWidth,
                (maxWidth - gap * 2) / 3
            )

            val tileHeight = if (compact) 45.dp else 70.dp

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {

                // TOP ROW: one number.
                PyramidNumberTile(
                    number = pyramid.topNumber,
                    background = AdventurePurple,
                    foreground = Color.White,
                    width = tileWidth,
                    height = tileHeight,
                    compact = compact
                )

                // MIDDLE ROW: two blocks.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {

                    pyramid.middleRow.forEachIndexed { index, number ->

                        if (index == pyramid.missingIndex) {

                            // The answer is selected elsewhere.
                            PyramidMissingTile(
                                width = tileWidth,
                                height = tileHeight,
                                compact = compact
                            )

                        } else {

                            PyramidNumberTile(
                                number = number,
                                background = AdventureLavender,
                                foreground = AdventureDarkPurple,
                                width = tileWidth,
                                height = tileHeight,
                                compact = compact
                            )
                        }
                    }
                }

                // BOTTOM ROW: three starting numbers.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {

                    pyramid.bottomRow.forEach { number ->

                        PyramidNumberTile(
                            number = number,
                            background = AdventureMint,
                            foreground = AdventureGreen,
                            width = tileWidth,
                            height = tileHeight,
                            compact = compact
                        )
                    }
                }
            }
        }
    }
}

/**
 * Displays one fixed number inside the pyramid.
 *
 * Long numbers use a smaller font to prevent clipping.
 */
@Composable
private fun PyramidNumberTile(
    number: Int,
    background: Color,
    foreground: Color,
    width: Dp,
    height: Dp,
    compact: Boolean
) {

    val digits = number.toString().length

    val fontSize = when {
        digits >= 5 -> 16.sp
        digits == 4 -> 18.sp
        compact -> 22.sp
        else -> 27.sp
    }

    Box(
        modifier = Modifier
            .size(width, height)
            .background(
                background,
                RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = number.toString(),
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = foreground,
            maxLines = 1
        )
    }
}

/**
 * Non-editable question-mark tile.
 *
 * It stays in the same place while the player
 * selects an answer from the multiple-choice panel.
 */
@Composable
private fun PyramidMissingTile(
    width: Dp,
    height: Dp,
    compact: Boolean
) {

    Box(
        modifier = Modifier
            .size(width, height)
            .background(
                AdventureMint,
                RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = "?",
            fontSize = if (compact) 24.sp else 30.sp,
            fontWeight = FontWeight.Bold,
            color = AdventureDarkPurple
        )
    }
}
