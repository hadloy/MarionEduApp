package com.example.marioneduapp.ui.components.puzzle

import android.graphics.BitmapFactory

// Compose layouts and image display.
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions

// Material 3 components.
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text

// Compose state and UI utilities.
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
 * The layout now accounts for the application's bottom
 * navigation bar, which reduces the available game height.
 *
 * PORTRAIT:
 * - Instruction above the image.
 * - Image above answer controls.
 *
 * LANDSCAPE:
 * - Image on the left.
 * - Instructions and answer controls on the right.
 *
 * Important:
 * The current answer is stored in ImagePuzzleViewModel.
 * This component does not create its own answer state.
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

    // Obtain access to Android's bundled assets.
    val context = LocalContext.current

    /**
     * Load the puzzle image from the assets folder.
     *
     * remember prevents repeated image decoding
     * whenever the timer or score updates.
     */
    val imageBitmap = remember(context, imagePath) {
        try {
            context.assets.open(imagePath).use { stream ->
                BitmapFactory.decodeStream(stream)
                    ?.asImageBitmap()
            }
        } catch (exception: Exception) {
            null
        }
    }

    if (compact) {

        // ==========================================
        // LANDSCAPE IMAGE PUZZLE
        // ==========================================

        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            /**
             * IMAGE AREA
             *
             * We previously reserved 205dp in height.
             * That became too tall after adding navigation.
             *
             * The new height is 150dp, allowing room
             * for an always-visible Next Question button
             * provided by GameScreen.
             */
            Box(
                modifier = Modifier
                    .weight(2f)
                    .height(150.dp),
                contentAlignment = Alignment.Center
            ) {

                if (imageBitmap != null) {

                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "Visual maths puzzle",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )

                } else {

                    Text(
                        text = "Puzzle image unavailable",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }

            /**
             * ANSWER CONTROLS
             *
             * These remain beside the illustration,
             * reducing the total vertical height.
             */
            Column(
                modifier = Modifier.weight(1.2f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    text = "Find the missing number",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                ImageAnswerControls(
                    answerText = answerText,
                    onAnswerChange = onAnswerChange,
                    feedback = feedback,
                    answerSubmitted = answerSubmitted,
                    imageAvailable = imageBitmap != null,
                    compact = true,
                    onAnswerSubmitted = onAnswerSubmitted
                )
            }
        }

    } else {

        // ==========================================
        // PORTRAIT IMAGE PUZZLE
        // ==========================================

        Column(
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // Keep the instruction large and readable.
            Text(
                text = "Find the missing number",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            /**
             * IMAGE AREA
             *
             * The previous 280dp container left too
             * little space for input and navigation.
             *
             * 190dp is a starting point for smaller phones.
             * ContentScale.Fit prevents image cropping.
             */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                contentAlignment = Alignment.Center
            ) {

                if (imageBitmap != null) {

                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "Visual maths puzzle",
                        modifier = Modifier.fillMaxSize(),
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
                compact = false,
                onAnswerSubmitted = onAnswerSubmitted
            )
        }
    }
}

/**
 * Shared answer input, Submit button and feedback.
 *
 * The ViewModel owns answerText.
 * onAnswerChange sends every new value to that ViewModel.
 */
@Composable
private fun ImageAnswerControls(
    answerText: String,
    onAnswerChange: (String) -> Unit,
    feedback: String?,
    answerSubmitted: Boolean,
    imageAvailable: Boolean,
    compact: Boolean,
    onAnswerSubmitted: () -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        // Display a numeric answer field.
        OutlinedTextField(
            value = answerText,
            onValueChange = onAnswerChange,
            label = {
                Text(
                    text = "Your answer",
                    style = MaterialTheme.typography.bodySmall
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

        /**
         * Show Submit only before validation.
         *
         * Once answered, GameScreen displays its
         * dedicated Next Question button outside
         * the scrollable question area.
         */
        if (!answerSubmitted) {

            AdventureButton(
                text = "Submit Answer",
                compact = compact,
                enabled = imageAvailable &&
                        answerText.toIntOrNull() != null,
                onClick = onAnswerSubmitted
            )
        }

        // Display correct/incorrect feedback.
        if (feedback != null) {

            Text(
                text = feedback,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}
