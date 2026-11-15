
package com.example.marioneduapp.ui.components.puzzle

import android.graphics.BitmapFactory

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import com.example.marioneduapp.ui.components.AdventureButton

/**
 * Displays an image-based maths puzzle.
 *
 * Portrait:
 * - Large instruction heading.
 * - Large puzzle image.
 * - Answer field below the image.
 *
 * Landscape:
 * - Puzzle image on the left.
 * - Instruction and answer controls on the right.
 *
 * The answer is controlled by ImagePuzzleViewModel.
 */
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

    // Access the app's bundled puzzle images.
    val context = LocalContext.current

    /**
     * Load the image from the Android assets directory.
     *
     * remember avoids decoding the same image again
     * on every timer update or other recomposition.
     *
     * imagePath must be the relative asset path
     * supplied by PuzzleAssetRepository.
     */
    val imageBitmap = remember(context, imagePath) {
        try {
            context.assets.open(imagePath).use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        } catch (exception: Exception) {
            null
        }
    }

    if (compact) {

        // LANDSCAPE: image and controls share the screen width.
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .weight(1.4f)
                    .height(190.dp),
                contentAlignment = Alignment.Center
            ) {

                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "Visual maths puzzle",
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text(
                        text = "Puzzle image unavailable",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = "Find the missing number",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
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

        // PORTRAIT: image above the answer controls.
        Column(
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Find the missing number",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                contentAlignment = Alignment.Center
            ) {

                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "Visual maths puzzle",
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text(
                        text = "Puzzle image unavailable",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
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

/**
 * Shared answer controls used in both orientations.
 *
 * The field does NOT create its own answer state.
 * Every change is passed to ImagePuzzleViewModel.
 */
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

        // Material 3 input respects the selected light/dark theme.
        OutlinedTextField(
            value = answerText,
            onValueChange = onAnswerChange,
            label = {
                Text(
                    text = "Your answer",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge,
            singleLine = true,
            enabled = !answerSubmitted,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Disable submission when the input is not a valid integer.
        AdventureButton(
            text = "Submit Answer",
            compact = compact,
            enabled = !answerSubmitted &&
                    imageAvailable &&
                    answerText.toIntOrNull() != null,
            onClick = onAnswerSubmitted
        )

        // Feedback is displayed after the answer is submitted.
        if (feedback != null) {
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
