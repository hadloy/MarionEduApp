package com.example.marioneduapp.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.marioneduapp.data.model.NumberPyramid

@Composable
fun NumberPyramidCard(
    pyramid: NumberPyramid,
    feedback: String?,
    answerSubmitted: Boolean,
    onAnswerSubmitted: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    // Keep the entered answer during ordinary screen rotation.
    var answerText by rememberSaveable(pyramid) {
        mutableStateOf("")
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Number Pyramid",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Each block is the sum of the two below it.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Top block
        PyramidNumberTile(
            number = pyramid.topNumber,
            color = Color(0xFF6255D8),
            textColor = Color.White
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Middle row: one of the two tiles is editable.
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            pyramid.middleRow.forEachIndexed { index, number ->

                if (index == pyramid.missingIndex) {


                    OutlinedTextField(
                        value = answerText,
                        onValueChange = { value ->
                            if (value.all { it.isDigit() } && value.length <= 4) {
                                answerText = value
                            }
                        },
                        enabled = !answerSubmitted,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "?",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        textStyle = MaterialTheme.typography.titleLarge.copy(
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.size(
                            width = 84.dp,
                            height = 64.dp
                        )
                    )


                } else {

                    PyramidNumberTile(
                        number = number,
                        color = Color(0xFFDAD1FA),
                        textColor = Color(0xFF382A78)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Bottom row: all numbers are visible.
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            pyramid.bottomRow.forEach { number ->
                PyramidNumberTile(
                    number = number,
                    color = Color(0xFFCDEDE3),
                    textColor = Color(0xFF23544B)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Submit the answer once.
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

        if (feedback != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

// Reusable tile for the numbered blocks.
@Composable
private fun PyramidNumberTile(
    number: Int,
    color: Color,
    textColor: Color
) {
    Column(
        modifier = Modifier
            .size(width = 84.dp, height = 64.dp)
            .background(
                color = color,
                shape = RoundedCornerShape(12.dp)
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = number.toString(),
            color = textColor,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

//TEST

@androidx.compose.ui.tooling.preview.Preview(
    showBackground = true
)
@Composable
private fun NumberPyramidCardPreview() {

    val pyramid = NumberPyramid(
        bottomRow = listOf(4, 7, 1),
        middleRow = listOf(11, 8),
        topNumber = 19,
        missingIndex = 1,
        correctAnswer = 8
    )

    MaterialTheme {
        NumberPyramidCard(
            pyramid = pyramid,
            feedback = null,
            answerSubmitted = false,
            onAnswerSubmitted = {}
        )
    }
}
