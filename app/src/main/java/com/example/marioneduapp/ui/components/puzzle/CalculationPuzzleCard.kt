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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.marioneduapp.ui.theme.AdventurePurple as PyramidPurple
import com.example.marioneduapp.ui.theme.AdventureLavender as PyramidLavender
import com.example.marioneduapp.ui.theme.AdventureMint as PyramidMint
import com.example.marioneduapp.ui.theme.AdventureDarkPurple as PyramidDarkPurple


@Composable
fun CalculationPuzzleCard(
    question: MathsQuestion,
    feedback: String?,
    answerSubmitted: Boolean,
    onAnswerSubmitted: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    var answerText by rememberSaveable(
        question.id,
        question.operation
    ) {
        mutableStateOf("")
    }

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
                "Solve the calculation",
                style = MaterialTheme.typography.titleSmall
            )
        } else {
            Text(
                "Maths Challenge",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Solve the calculation",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NumberTile(
                question.firstNumber,
                PyramidPurple,
                Color.White,
                tileWidth,
                tileHeight,
                compact
            )

            Text(
                symbol,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            NumberTile(
                question.secondNumber,
                PyramidLavender,
                PyramidDarkPurple,
                tileWidth,
                tileHeight,
                compact
            )

            Text(
                "=",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            BasicTextField(
                value = answerText,
                onValueChange = { value ->
                    if (
                        value.length <= 8 &&
                        value.matches(Regex("""-?\d*"""))
                    ) {
                        answerText = value
                    }
                },
                enabled = !answerSubmitted,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                textStyle = TextStyle(
                    color = PyramidDarkPurple,
                    fontSize = MaterialTheme.typography
                        .titleLarge.fontSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier
                    .size(
                        width = tileWidth,
                        height = tileHeight
                    )
                    .background(
                        PyramidMint,
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        2.dp,
                        PyramidPurple,
                        RoundedCornerShape(12.dp)
                    ),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.Center) {
                        if (answerText.isEmpty()) {
                            Text(
                                "?",
                                style = MaterialTheme.typography
                                    .titleLarge,
                                color = PyramidDarkPurple
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        if (!compact) {
            Text(
                "Enter your answer in the green block",
                style = MaterialTheme.typography.bodySmall
            )
        }

        AdventureButton(
            text = "Submit Answer",
            compact = compact,
            enabled = !answerSubmitted &&
                    answerText.toIntOrNull() != null,
            onClick = {
                answerText.toIntOrNull()?.let(onAnswerSubmitted)
            }
        )

        if (feedback != null) {
            Text(
                feedback,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NumberTile(
    number: Int,
    background: Color,
    foreground: Color,
    width: Dp,
    height: Dp,
    compact: Boolean
) {
    Box(
        modifier = Modifier
            .size(width = width, height = height)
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
