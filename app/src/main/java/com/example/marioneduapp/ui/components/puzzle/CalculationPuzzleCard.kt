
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

import com.example.marioneduapp.data.model.MathsQuestion
import com.example.marioneduapp.ui.components.AdventureButton

import com.example.marioneduapp.ui.theme.AdventureDarkPurple
import com.example.marioneduapp.ui.theme.AdventureLavender
import com.example.marioneduapp.ui.theme.AdventureMint
import com.example.marioneduapp.ui.theme.AdventurePurple

/**
 * Displays an arithmetic calculation puzzle.
 *
 * Supported operations:
 * - Addition
 * - Subtraction
 * - Multiplication
 * - Division
 *
 * The ViewModel controls the entered answer,
 * validation and scoring.
 */
@Composable
fun CalculationPuzzleCard(
    question: MathsQuestion,
    answerText: String,
    onAnswerChange: (String) -> Unit,
    feedback: String?,
    answerSubmitted: Boolean,
    onAnswerSubmitted: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {

    // Convert the API operation name to a readable symbol.
    val symbol = when (question.operation.lowercase()) {
        "addition", "add", "+" -> "+"
        "subtraction", "subtract", "-" -> "−"
        "multiplication", "multiply", "*" -> "×"
        "division", "divide", "/" -> "÷"
        else -> "?"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 10.dp else 16.dp
        )
    ) {

        if (compact) {

            // Shorter heading saves space in landscape.
            Text(
                text = "Solve the calculation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

        } else {

            Text(
                text = "Maths Challenge",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Solve the calculation",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        /**
         * Adapt the equation to the screen width.
         *
         * The row contains three number tiles:
         * first number, second number and answer.
         *
         * We reserve space for the operation symbols
         * and gaps so no horizontal scrolling is needed.
         */
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {

            val preferredWidth = if (compact) 94.dp else 108.dp

            val tileWidth = minOf(
                preferredWidth,
                (maxWidth - 88.dp) / 3
            )

            val tileHeight = if (compact) 54.dp else 78.dp

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // First operand.
                CalculationNumberTile(
                    number = question.firstNumber,
                    background = AdventurePurple,
                    foreground = Color.White,
                    width = tileWidth,
                    height = tileHeight,
                    compact = compact
                )

                Text(
                    text = symbol,
                    fontSize = if (compact) 21.sp else 26.sp,
                    fontWeight = FontWeight.Bold
                )

                // Second operand.
                CalculationNumberTile(
                    number = question.secondNumber,
                    background = AdventureLavender,
                    foreground = AdventureDarkPurple,
                    width = tileWidth,
                    height = tileHeight,
                    compact = compact
                )

                Text(
                    text = "=",
                    fontSize = if (compact) 21.sp else 26.sp,
                    fontWeight = FontWeight.Bold
                )

                // Editable answer block.
                CalculationAnswerTile(
                    answerText = answerText,
                    onAnswerChange = onAnswerChange,
                    enabled = !answerSubmitted,
                    width = tileWidth,
                    height = tileHeight,
                    compact = compact
                )
            }
        }

        // Explain which block is editable in portrait.
        if (!compact) {
            Text(
                text = "Enter your answer in the green block",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        // Allow submission only for a valid integer.
        AdventureButton(
            text = "Submit Answer",
            compact = compact,
            enabled = !answerSubmitted &&
                    answerText.toIntOrNull() != null,
            onClick = onAnswerSubmitted
        )

        // Show feedback after the answer is validated.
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
 * Displays one calculation operand.
 *
 * Long numbers automatically use smaller text
 * to avoid clipping inside the coloured blocks.
 */
@Composable
private fun CalculationNumberTile(
    number: Int,
    background: Color,
    foreground: Color,
    width: Dp,
    height: Dp,
    compact: Boolean
) {

    val numberLength = number.toString().length

    val fontSize = when {
        numberLength >= 5 -> 17.sp
        numberLength == 4 -> 20.sp
        compact -> 23.sp
        else -> 29.sp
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
 * Editable answer tile for arithmetic questions.
 *
 * The displayed value comes from ImagePuzzleViewModel.
 * The puzzle card never stores a separate answer state.
 */
@Composable
private fun CalculationAnswerTile(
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
            fontSize = if (compact) 23.sp else 29.sp,
            fontWeight = FontWeight.Bold,
            color = AdventureDarkPurple,
            textAlign = TextAlign.Center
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

                // A question mark indicates the missing answer.
                if (answerText.isEmpty()) {
                    Text(
                        text = "?",
                        fontSize = if (compact) 23.sp else 29.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdventureDarkPurple
                    )
                }

                innerTextField()
            }
        }
    )
}
