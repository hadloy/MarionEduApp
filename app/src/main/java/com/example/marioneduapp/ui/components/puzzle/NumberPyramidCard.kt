
package com.example.marioneduapp.ui.components.puzzle

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.marioneduapp.data.model.NumberPyramid
import com.example.marioneduapp.ui.components.AdventureButton

import com.example.marioneduapp.ui.theme.AdventureDarkPurple
import com.example.marioneduapp.ui.theme.AdventureGreen
import com.example.marioneduapp.ui.theme.AdventureLavender
import com.example.marioneduapp.ui.theme.AdventureMint
import com.example.marioneduapp.ui.theme.AdventurePurple

/**
 * Displays a number pyramid puzzle.
 *
 * The player must calculate the missing block using
 * the rule that each block equals the sum of the two
 * blocks immediately below it.
 *
 * The answer is stored in ImagePuzzleViewModel.
 */
@Composable
fun NumberPyramidCard(
    pyramid: NumberPyramid,
    answerText: String,
    onAnswerChange: (String) -> Unit,
    feedback: String?,
    answerSubmitted: Boolean,
    onAnswerSubmitted: () -> Unit,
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

        // Main heading for this type of puzzle.
        Text(
            text = "Number Pyramid",
            style = if (compact) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.titleLarge
            },
            fontWeight = FontWeight.Bold
        )

        // Show the full explanation in portrait.
        if (!compact) {
            Text(
                text = "Each block is the sum of the two below it.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        /**
         * Measure the available width before sizing the tiles.
         *
         * There are three blocks in the bottom row,
         * so tileWidth must leave room for two gaps.
         */
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {

            val gap = if (compact) 5.dp else 8.dp

            // Use larger tiles when enough width is available.
            val preferredWidth = if (compact) 90.dp else 104.dp

            // Prevent the bottom row from overflowing the screen.
            val tileWidth = minOf(
                preferredWidth,
                (maxWidth - gap * 2) / 3
            )

            val tileHeight = if (compact) 52.dp else 76.dp

            // Keep all three rows together as one pyramid.
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {

                // TOP ROW: one block.
                PyramidTile(
                    number = pyramid.topNumber,
                    background = AdventurePurple,
                    foreground = Color.White,
                    width = tileWidth,
                    height = tileHeight,
                    compact = compact
                )

                // MIDDLE ROW: one missing answer and one number.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {

                    pyramid.middleRow.forEachIndexed { index, number ->

                        if (index == pyramid.missingIndex) {

                            // Editable tile for the missing number.
                            PyramidAnswerTile(
                                answerText = answerText,
                                onAnswerChange = onAnswerChange,
                                enabled = !answerSubmitted,
                                width = tileWidth,
                                height = tileHeight,
                                compact = compact
                            )

                        } else {

                            PyramidTile(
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

                        PyramidTile(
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

        // Submit uses the shared answer state in the ViewModel.
        AdventureButton(
            text = "Submit Answer",
            compact = compact,
            enabled = !answerSubmitted &&
                    answerText.toIntOrNull() != null,
            onClick = onAnswerSubmitted
        )

        // Correct or incorrect answer feedback.
        if (feedback != null) {
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Displays one non-editable number tile.
 *
 * The number's font size adjusts slightly depending
 * on screen orientation and number length.
 */
@Composable
private fun PyramidTile(
    number: Int,
    background: Color,
    foreground: Color,
    width: Dp,
    height: Dp,
    compact: Boolean
) {

    val fontSize = when {
        number.toString().length >= 4 -> 18.sp
        compact -> 22.sp
        else -> 27.sp
    }

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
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
 * Editable tile for the missing pyramid number.
 *
 * BasicTextField lets us place the answer directly
 * inside the coloured pyramid block.
 *
 * The ViewModel owns the answerText value.
 */
@Composable
private fun PyramidAnswerTile(
    answerText: String,
    onAnswerChange: (String) -> Unit,
    enabled: Boolean,
    width: Dp,
    height: Dp,
    compact: Boolean
) {

    BasicTextField(
        value = answerText,
        onValueChange = onAnswerChange,
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),
        textStyle = TextStyle(
            fontSize = if (compact) 22.sp else 27.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = AdventureDarkPurple
        ),
        modifier = Modifier
            .width(width)
            .height(height)
            .background(
                AdventureMint,
                RoundedCornerShape(12.dp)
            )
            .border(
                width = 2.dp,
                color = AdventurePurple,
                shape = RoundedCornerShape(12.dp)
            ),
        decorationBox = { innerTextField ->

            Box(
                contentAlignment = Alignment.Center
            ) {

                // Show ? only when the player hasn't typed yet.
                if (answerText.isEmpty()) {
                    Text(
                        text = "?",
                        fontSize = if (compact) 22.sp else 27.sp,
                        color = AdventureDarkPurple,
                        fontWeight = FontWeight.Bold
                    )
                }

                innerTextField()
            }
        }
    )
}
