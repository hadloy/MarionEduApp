package com.example.marioneduapp.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp
import com.example.marioneduapp.data.model.MathsQuestion

// Maths Adventure colour palette
private val PuzzlePurple = Color(0xFF6255D8)
private val PuzzleLavender = Color(0xFFDAD1FA)
private val PuzzleMint = Color(0xFFCDEDE3)
private val PuzzleDarkPurple = Color(0xFF382A78)

@Composable
fun CalculationPuzzleCard(
    question: MathsQuestion,
    feedback: String?,
    answerSubmitted: Boolean,
    onAnswerSubmitted: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    // Reset input when a different calculation is displayed.
    var answerText by rememberSaveable(
        question.id,
        question.operation
    ) {
        mutableStateOf("")
    }

    // Convert the API operation to a maths symbol.
    val symbol = when (question.operation) {
        "addition" -> "+"
        "subtraction" -> "−"
        "multiplication" -> "×"
        "division" -> "÷"
        else -> "?"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Title
        Text(
            text = "Maths Challenge",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Solve the calculation",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(28.dp))

        // The equation uses blocks matching Number Pyramid.
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            CalculationNumberTile(
                number = question.firstNumber,
                backgroundColor = PuzzlePurple,
                textColor = Color.White
            )

            Text(
                text = symbol,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            CalculationNumberTile(
                number = question.secondNumber,
                backgroundColor = PuzzleLavender,
                textColor = PuzzleDarkPurple
            )

            Text(
                text = "=",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Editable answer block
            BasicTextField(
                value = answerText,
                onValueChange = { newValue ->

                    // Allow digits and an optional minus sign.
                    if (
                        newValue.length <= 8 &&
                        newValue.matches(Regex("-?\\d*"))
                    ) {
                        answerText = newValue
                    }
                },
                enabled = !answerSubmitted,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                textStyle = TextStyle(
                    color = PuzzleDarkPurple,
                    fontSize = MaterialTheme.typography
                        .headlineMedium.fontSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier
                    .size(width = 76.dp, height = 72.dp)
                    .background(
                        PuzzleMint,
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        width = 2.dp,
                        color = PuzzlePurple,
                        shape = RoundedCornerShape(12.dp)
                    ),
                decorationBox = { innerTextField ->

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {

                        // Show ? until the player enters a value.
                        if (answerText.isEmpty()) {
                            Text(
                                text = "?",
                                color = PuzzleDarkPurple,
                                style = MaterialTheme.typography
                                    .headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        innerTextField()
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Enter your answer in the green block",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Send the answer to GameScreen/ViewModel.
        Button(
            onClick = {
                answerText.toIntOrNull()?.let { answer ->
                    onAnswerSubmitted(answer)
                }
            },
            enabled = !answerSubmitted &&
                    answerText.toIntOrNull() != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit Answer")
        }

        // Display feedback after submission.
        if (feedback != null) {

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = feedback,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Reusable number tile, similar to the Number Pyramid.
@Composable
private fun CalculationNumberTile(
    number: Int,
    backgroundColor: Color,
    textColor: Color
) {

    Box(
        modifier = Modifier
            .size(width = 62.dp, height = 72.dp)
            .background(
                backgroundColor,
                RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = number.toString(),
            color = textColor,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(
    showBackground = true
)
@Composable
private fun CalculationPuzzleCardPreview() {

    val sampleQuestion = MathsQuestion(
        id = "preview_1",
        operation = "multiplication",
        firstNumber = 7,
        secondNumber = 8,
        correctAnswer = 56
    )

    MaterialTheme {

        CalculationPuzzleCard(
            question = sampleQuestion,
            feedback = null,
            answerSubmitted = false,
            onAnswerSubmitted = {}
        )
    }
}
