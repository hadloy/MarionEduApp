package com.example.marioneduapp.ui.components.puzzle

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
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
import com.example.marioneduapp.data.model.MathsQuestion
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.theme.AdventureDarkPurple
import com.example.marioneduapp.ui.theme.AdventureLavender
import com.example.marioneduapp.ui.theme.AdventureMint
import com.example.marioneduapp.ui.theme.AdventurePurple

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
    val symbol = when (question.operation) {
        "addition" -> "+"
        "subtraction" -> "−"
        "multiplication" -> "×"
        "division" -> "÷"
        else -> "?"
    }

    val tileWidth = if (compact) 60.dp else 72.dp
    val tileHeight = if (compact) 48.dp else 72.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 10.dp else 20.dp
        )
    ) {
        if (compact) {
            Text(
                text = "Solve the calculation",
                style = MaterialTheme.typography.titleSmall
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

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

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
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            BasicTextField(
                value = answerText,
                onValueChange = onAnswerChange,
                enabled = !answerSubmitted,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                textStyle = TextStyle(
                    color = AdventureDarkPurple,
                    fontSize = MaterialTheme.typography
                        .titleLarge.fontSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier
                    .size(tileWidth, tileHeight)
                    .background(
                        AdventureMint,
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        2.dp,
                        AdventurePurple,
                        RoundedCornerShape(12.dp)
                    ),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.size(
                            tileWidth,
                            tileHeight
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (answerText.isEmpty()) {
                            Text(
                                text = "?",
                                color = AdventureDarkPurple,
                                style = MaterialTheme.typography
                                    .titleLarge
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        if (!compact) {
            Text(
                text = "Enter your answer in the green block",
                style = MaterialTheme.typography.bodySmall
            )
        }

        AdventureButton(
            text = "Submit Answer",
            compact = compact,
            enabled = !answerSubmitted &&
                    answerText.toIntOrNull() != null,
            onClick = onAnswerSubmitted
        )

        if (feedback != null) {
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CalculationNumberTile(
    number: Int,
    background: Color,
    foreground: Color,
    width: Dp,
    height: Dp,
    compact: Boolean
) {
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
            color = foreground,
            style = if (compact) {
                MaterialTheme.typography.titleLarge
            } else {
                MaterialTheme.typography.headlineMedium
            },
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
