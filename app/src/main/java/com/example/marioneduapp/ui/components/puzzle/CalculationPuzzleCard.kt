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

import com.example.marioneduapp.data.model.MathsQuestion
import com.example.marioneduapp.ui.theme.AdventureDarkPurple
import com.example.marioneduapp.ui.theme.AdventureLavender
import com.example.marioneduapp.ui.theme.AdventureMint
import com.example.marioneduapp.ui.theme.AdventurePurple

/**
 * Displays an arithmetic calculation.
 *
 * Example:
 * [ 69 ] - [ 7 ] = [ ? ]
 *
 * The equation remains on one horizontal line.
 *
 * Answers are chosen using AnswerChoices in GameScreen.
 * This component no longer contains an input field.
 */
@Composable
fun CalculationPuzzleCard(
    question: MathsQuestion,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {

    /**
     * Convert the API operation name into
     * a mathematical symbol.
     */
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
            if (compact) 10.dp else 18.dp
        )
    ) {

        // Question heading.
        Text(
            text = if (compact) {
                "Maths Challenge"
            } else {
                "Solve the calculation"
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        /**
         * Calculate tile width from the available space.
         *
         * The equation contains:
         * - Three coloured tiles
         * - Two symbols
         *
         * Reserve space for symbols and gaps.
         */
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {

            val tileWidth = minOf(
                if (compact) 90.dp else 108.dp,
                ((maxWidth - 68.dp) / 3).coerceAtLeast(30.dp)
            )

            val tileHeight = if (compact) 66.dp else 86.dp

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // FIRST NUMBER
                CalculationTile(
                    text = question.firstNumber.toString(),
                    background = AdventurePurple,
                    foreground = Color.White,
                    width = tileWidth,
                    height = tileHeight,
                    compact = compact
                )

                // OPERATION SYMBOL
                Text(
                    text = symbol,
                    fontSize = if (compact) 23.sp else 28.sp,
                    fontWeight = FontWeight.Bold
                )

                // SECOND NUMBER
                CalculationTile(
                    text = question.secondNumber.toString(),
                    background = AdventureLavender,
                    foreground = AdventureDarkPurple,
                    width = tileWidth,
                    height = tileHeight,
                    compact = compact
                )

                // EQUALS SIGN
                Text(
                    text = "=",
                    fontSize = if (compact) 23.sp else 28.sp,
                    fontWeight = FontWeight.Bold
                )

                // MISSING ANSWER
                CalculationTile(
                    text = "?",
                    background = AdventureMint,
                    foreground = AdventureDarkPurple,
                    width = tileWidth,
                    height = tileHeight,
                    compact = compact
                )
            }
        }
    }
}

/**
 * Coloured calculation tile.
 *
 * The font size depends on the number of digits.
 * This is useful for Hard questions with larger numbers.
 */
@Composable
private fun CalculationTile(
    text: String,
    background: Color,
    foreground: Color,
    width: Dp,
    height: Dp,
    compact: Boolean
) {

    val fontSize = when {
        text.length >= 5 -> 15.sp
        text.length == 4 -> 18.sp
        compact -> 23.sp
        else -> 28.sp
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
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = foreground,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
