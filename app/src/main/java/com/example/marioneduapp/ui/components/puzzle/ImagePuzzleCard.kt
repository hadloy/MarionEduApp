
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

    // Store the child's answer during screen rotation.
    var answerText by rememberSaveable(imagePath) {
        mutableStateOf("")
    }

    // Load the image from the assets folder.
    val imageBitmap = rememberAssetImage(imagePath)

    if (compact) {

        // LANDSCAPE:
        // Larger image on the left, answer controls on the right.
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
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
                    style = MaterialTheme.typography.titleMedium,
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

        // PORTRAIT:
        // A larger image with comfortable, consistent spacing.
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
                    contentDescription = "Maths puzzle with a missing number",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    contentScale = ContentScale.Fit
                )

            } else {

                Text(
                    text = "Unable to load puzzle image",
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

// Shared controls used in portrait and landscape.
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
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        // Numeric input field.
        OutlinedTextField(
            value = answerText,
            onValueChange = { value ->

                // Allow numeric answers containing up to six digits.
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

        // Use our shared Maths Adventure button.
        AdventureButton(
            text = "Submit Answer",
            compact = compact,
            enabled = !answerSubmitted &&
                    imageAvailable &&
                    answerText.toIntOrNull() != null,
            onClick = {
                answerText.toIntOrNull()?.let { answer ->
                    onAnswerSubmitted(answer)
                }
            }
        )

        // Feedback after submitting an answer.
        if (feedback != null) {

            Text(
                text = feedback,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}
