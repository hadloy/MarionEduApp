package com.example.marioneduapp.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.marioneduapp.data.model.MathsQuestion

@Composable
fun CalculationPuzzleCard(
    question: MathsQuestion,
    feedback: String?,
    answerSubmitted: Boolean,
    onAnswerSubmitted: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    // Keep the typed answer when the screen rotates.
    var answerText by rememberSaveable(
        question.id,
        question.operation
    ) {
        mutableStateOf("")
    }

    // Convert the operation name into a maths symbol.
    val symbol = when (question.operation) {
        "addition" -> "+"
        "subtraction" -> "−"
        "multiplication" -> "×"
        "division" -> "÷"
        else -> "?"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Maths Challenge",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Solve the calculation",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Display the calculation without revealing its answer.
        Text(
            text = "${question.firstNumber} $symbol " +
                    "${question.secondNumber} = ?",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Child enters an integer answer.
        OutlinedTextField(
            value = answerText,
            onValueChange = { value ->
                if (
                    value.length <= 8 &&
                    (value.isEmpty() ||
                            value.matches(Regex("-?\\d*")))
                ) {
                    answerText = value
                }
            },
            label = { Text("Your answer") },
            singleLine = true,
            enabled = !answerSubmitted,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Send the answer to the game's ViewModel.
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

        // Display feedback provided by the ViewModel.
        if (feedback != null) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = feedback,
                style = MaterialTheme.typography.bodyLarge
            )
        }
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

