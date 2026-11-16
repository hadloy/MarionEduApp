package com.example.marioneduapp.ui.components.puzzle

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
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
 * Number Pyramid puzzle component.
 *
 * Each middle block equals the sum of the two blocks below.
 * The top block equals the sum of the middle blocks.
 *
 * PORTRAIT:
 * - Large pyramid displayed vertically.
 * - Submit button below the pyramid.
 *
 * LANDSCAPE:
 * - Pyramid on the left.
 * - Answer instructions and Submit button on the right.
 *
 * The player's answer is managed by ImagePuzzleViewModel,
 * so rotating the device does not erase the typed answer.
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

    if (compact) {

        // =========================================
        // LANDSCAPE LAYOUT
        // =========================================

        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            /**
             * Left section: the pyramid.
             *
             * Give the diagram more room than the controls.
             * The larger tiles make numbers easier to read.
             */
            Column(
                modifier = Modifier.weight(1.7f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    text = "Number Pyramid",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                PyramidDiagram(
                    pyramid = pyramid,
                    answerText = answerText,
                    onAnswerChange = onAnswerChange,
                    answerSubmitted = answerSubmitted,
                    compact = true
                )
            }

            /**
             * Right section: instructions and submission.
             *
             * Once the player submits an answer, the Submit
             * button disappears and feedback is displayed.
             *
             * The parent GameScreen then displays
             * the Next Question button.
             */
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Fill in the missing block",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )

                if (!answerSubmitted) {

                    AdventureButton(
                        text = "Submit",
                        compact = true,
                        enabled = answerText.toIntOrNull() != null,
                        onClick = onAnswerSubmitted
                    )
                }

                if (feedback != null) {

                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

    } else {

        // =========================================
        // PORTRAIT LAYOUT
        // =========================================

        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Number Pyramid",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Explain the mathematical rule to the player.
            Text(
                text = "Each block is the sum of the two below it.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            PyramidDiagram(
                pyramid = pyramid,
                answerText = answerText,
                onAnswerChange = onAnswerChange,
                answerSubmitted = answerSubmitted,
                compact = false
            )

            // Hide Submit after validation to avoid
            // keeping an unnecessary disabled button.
            if (!answerSubmitted) {

                AdventureButton(
                    text = "Submit Answer",
                    enabled = answerText.toIntOrNull() != null,
                    onClick = onAnswerSubmitted
                )
            }

            // Display feedback after checking the answer.
            if (feedback != null) {

                Text(
                    text = feedback,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Draws the three rows of the number pyramid.
 *
 * We use BoxWithConstraints to calculate how much
 * horizontal space is available.
 *
 * The diagram can shrink on narrow screens
 * without losing its three-row structure.
 */
@Composable
private fun PyramidDiagram(
    pyramid: NumberPyramid,
    answerText: String,
    onAnswerChange: (String) -> Unit,
    answerSubmitted: Boolean,
    compact: Boolean
) {

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {

        // Smaller gaps in landscape save vertical space.
        val gap = if (compact) 4.dp else 8.dp

        /**
         * Enlarged landscape dimensions:
         *
         * Previous compact tiles: 68dp x 36dp
         * New compact tiles:      88dp x 46dp
         *
         * Portrait dimensions are unchanged.
         */
        val preferredWidth = if (compact) 88.dp else 104.dp
        val tileHeight = if (compact) 46.dp else 76.dp

        // Three tiles and two gaps must fit the screen.
        val tileWidth = minOf(
            preferredWidth,
            (maxWidth - gap * 2) / 3
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {

            // =====================================
            // TOP ROW - ONE NUMBER
            // =====================================

            PyramidTile(
                number = pyramid.topNumber,
                background = AdventurePurple,
                foreground = Color.White,
                width = tileWidth,
                height = tileHeight,
                compact = compact
            )

            // =====================================
            // MIDDLE ROW - TWO BLOCKS
            // =====================================

            Row(
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {

                pyramid.middleRow.forEachIndexed { index, number ->

                    if (index == pyramid.missingIndex) {

                        // Missing number: interactive input block.
                        PyramidAnswerTile(
                            answerText = answerText,
                            onAnswerChange = onAnswerChange,
                            enabled = !answerSubmitted,
                            width = tileWidth,
                            height = tileHeight,
                            compact = compact
                        )

                    } else {

                        // Known middle-row value.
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

            // =====================================
            // BOTTOM ROW - THREE NUMBERS
            // =====================================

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
}

/**
 * Displays a fixed, non-editable number.
 *
 * Longer numbers use slightly smaller text
 * to prevent clipping within their blocks.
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

    // Choose a readable font size for each number.
    val fontSize = when {
        compact && number.toString().length >= 4 -> 18.sp
        compact -> 24.sp
        number.toString().length >= 4 -> 19.sp
        else -> 27.sp
    }

    Box(
        modifier = Modifier
            .size(width, height)
            .background(
                color = background,
                shape = RoundedCornerShape(10.dp)
            ),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = number.toString(),
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = foreground,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Editable block for the missing number.
 *
 * The text comes from the ViewModel.
 * No separate answer state is created in this Composable.
 *
 * This is essential for preserving typed answers
 * when the screen rotates.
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

    // Match the answer font size to the other number tiles.
    val answerFontSize = if (compact) 24.sp else 27.sp

    BasicTextField(
        value = answerText,
        onValueChange = onAnswerChange,
        enabled = enabled,
        singleLine = true,

        // Display a numeric keyboard when entering an answer.
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),

        textStyle = TextStyle(
            fontSize = answerFontSize,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = AdventureDarkPurple
        ),

        modifier = Modifier
            .size(width, height)
            .background(
                AdventureMint,
                RoundedCornerShape(10.dp)
            )
            .border(
                2.dp,
                AdventurePurple,
                RoundedCornerShape(10.dp)
            ),

        decorationBox = { innerTextField ->

            /**
             * Fill the answer tile so both the placeholder
             * and entered number stay centred.
             */
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                // Show ? while the player has not entered a value.
                if (answerText.isEmpty()) {

                    Text(
                        text = "?",
                        fontSize = answerFontSize,
                        fontWeight = FontWeight.Bold,
                        color = AdventureDarkPurple
                    )
                }

                // This renders the actual editable text field.
                innerTextField()
            }
        }
    )
}
