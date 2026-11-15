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
    answerText: String,
    onAnswerChange: (String) -> Unit,
    feedback: String?,
    answerSubmitted: Boolean,
    onAnswerSubmitted: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val imageBitmap = rememberAssetImage(imagePath)

    if (compact) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Maths image puzzle",
                    modifier = Modifier
                        .weight(1.6f)
                        .height(215.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(
                    text = "Image unavailable",
                    modifier = Modifier.weight(1.6f),
                    color = MaterialTheme.colorScheme.error
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Find the missing number",
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center
                )

                ImageAnswerControls(
                    answerText = answerText,
                    onAnswerChange = onAnswerChange,
                    feedback = feedback,
                    answerSubmitted = answerSubmitted,
                    imageAvailable = imageBitmap != null,
                    onAnswerSubmitted = onAnswerSubmitted,
                    compact = true
                )
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Find the missing number",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )

            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Maths image puzzle",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(
                    text = "Image unavailable",
                    color = MaterialTheme.colorScheme.error
                )
            }

            ImageAnswerControls(
                answerText = answerText,
                onAnswerChange = onAnswerChange,
                feedback = feedback,
                answerSubmitted = answerSubmitted,
                imageAvailable = imageBitmap != null,
                onAnswerSubmitted = onAnswerSubmitted,
                compact = false
            )
        }
    }
}

@Composable
private fun ImageAnswerControls(
    answerText: String,
    onAnswerChange: (String) -> Unit,
    feedback: String?,
    answerSubmitted: Boolean,
    imageAvailable: Boolean,
    onAnswerSubmitted: () -> Unit,
    compact: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = answerText,
            onValueChange = onAnswerChange,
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
            compact = compact,
            enabled = !answerSubmitted &&
                    imageAvailable &&
                    answerText.toIntOrNull() != null,
            onClick = onAnswerSubmitted
        )

        if (feedback != null) {
            Text(
                text = feedback,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
