package com.example.marioneduapp.ui.components.puzzle

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.utils.rememberAssetImage

@Composable
fun ImagePuzzleCard(
    imagePath: String,
    feedback: String?,
    answerSubmitted: Boolean,
    onAnswerSubmitted: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    var answerText by rememberSaveable(imagePath) {
        mutableStateOf("")
    }

    val imageBitmap = rememberAssetImage(imagePath)

    if (compact) {
        // Larger image on the left; answer controls on the right.
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Maths puzzle with a missing number",
                    modifier = Modifier
                        .weight(1.6f)
                        .height(215.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(
                    "Image unavailable",
                    modifier = Modifier.weight(1.6f),
                    color = MaterialTheme.colorScheme.error
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Find the missing number",
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center
                )

                ImageAnswerControls(
                    answerText = answerText,
                    onAnswerChange = { answerText = it },
                    answerSubmitted = answerSubmitted,
                    imageAvailable = imageBitmap != null,
                    feedback = feedback,
                    compact = true,
                    onAnswerSubmitted = onAnswerSubmitted
                )
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Find the missing number",
                style = MaterialTheme.typography.titleMedium
            )

            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Maths puzzle with a missing number",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(205.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(
                    "Image unavailable",
                    color = MaterialTheme.colorScheme.error
                )
            }

            ImageAnswerControls(
                answerText = answerText,
                onAnswerChange = { answerText = it },
                answerSubmitted = answerSubmitted,
                imageAvailable = imageBitmap != null,
                feedback = feedback,
                compact = false,
                onAnswerSubmitted = onAnswerSubmitted
            )
        }
    }
}

@Composable
private fun ImageAnswerControls(
    answerText: String,
    onAnswerChange: (String) -> Unit,
    answerSubmitted: Boolean,
    imageAvailable: Boolean,
    feedback: String?,
    compact: Boolean,
    onAnswerSubmitted: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = answerText,
            onValueChange = { value ->
                if (
                    value.length <= 6 &&
                    value.all { it.isDigit() }
                ) {
                    onAnswerChange(value)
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

        AdventureButton(
            text = "Submit Answer",
            enabled = !answerSubmitted &&
                    imageAvailable &&
                    answerText.toIntOrNull() != null,
            compact = compact,
            onClick = {
                answerText.toIntOrNull()?.let(onAnswerSubmitted)
            }
        )

        if (feedback != null) {
            Text(
                feedback,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
