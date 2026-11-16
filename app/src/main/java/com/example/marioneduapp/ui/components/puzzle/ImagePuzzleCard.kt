
package com.example.marioneduapp.ui.components.puzzle

import android.graphics.BitmapFactory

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
 * Image-based maths puzzle component.
 *
 * PORTRAIT:
 * - Large instruction heading.
 * - Image underneath the heading.
 * - Answer field and Submit button below.
 *
 * LANDSCAPE:
 * - Image on the left.
 * - Answer controls on the right.
 *
 * The answer remains stored in ImagePuzzleViewModel
 * so it does not disappear during device rotation.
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

    // Obtain the current Android context to read assets.
    val context = LocalContext.current

    /**
     * Load the PNG puzzle from the assets folder.
     *
     * remember avoids decoding the image repeatedly
     * when the timer or game state updates.
     *
     * The path is provided by PuzzleAssetRepository.
     */
    val imageBitmap = remember(context, imagePath) {

        try {

            context.assets.open(imagePath).use { inputStream ->

                BitmapFactory.decodeStream(inputStream)
                    ?.asImageBitmap()
            }

        } catch (exception: Exception) {

            // Show an error message instead of crashing
            // when an asset cannot be loaded.
            null
        }
    }

    if (compact) {

        // =========================================
        // LANDSCAPE LAYOUT
        // =========================================

        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            /**
             * IMAGE SECTION
             *
             * Give more space to the illustration.
             *
             * weight(2.4f) makes the image area wider
             * than the input controls.
             *
             * ContentScale.Fit keeps the complete
             * mathematical image visible.
             */
            Box(
                modifier = Modifier
                    .weight(2.4f)
                    .height(205.dp),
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
             * ANSWER SECTION
             *
             * The controls occupy the remaining width.
             *
             * The Submit button disappears once answered,
             * leaving more room for feedback and Next Question.
             */
            Column(
                modifier = Modifier.weight(1.1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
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

        // =========================================
        // PORTRAIT LAYOUT
        // =========================================

        Column(
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Main instruction heading.
            Text(
                text = "Find the missing number",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            /**
             * Display the complete image at a larger size.
             *
             * ContentScale.Fit prevents cropping important
             * mathematical information.
             */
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

            // Answer input, Submit button and feedback.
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
 * Shared answer controls for image-based puzzles.
 *
 * Both portrait and landscape use this component.
 *
 * No answer state is created here.
 * Input changes are passed to ImagePuzzleViewModel.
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
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        /**
         * Numeric answer field.
         *
         * The player can type only while the
         * current question is unanswered.
         */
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
         * Submit button.
         *
         * Enabled only when:
         * - The image was loaded successfully.
         * - The answer is a valid integer.
         * - The player has not submitted yet.
         *
         * After submission, GameScreen provides
         * the Next Question button instead.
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

        // Show positive or negative answer feedback.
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
