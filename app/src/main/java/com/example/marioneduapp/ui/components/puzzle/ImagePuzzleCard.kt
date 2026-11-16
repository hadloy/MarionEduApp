package com.example.marioneduapp.ui.components.puzzle

import android.graphics.BitmapFactory

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Displays the visual part of an image-based puzzle.
 *
 * The player no longer types an answer in this component.
 *
 * Four answer choices, feedback and the Submit button
 * are displayed by the parent GameScreen.
 *
 * Keeping the image separate allows us to create
 * a consistent layout for all three puzzle types.
 */
@Composable
fun ImagePuzzleCard(
    imagePath: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {

    // Access the puzzle images stored in Android assets.
    val context = LocalContext.current

    /**
     * Decode the image once for each asset path.
     *
     * remember prevents unnecessary image decoding
     * when the game timer updates.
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

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 6.dp else 12.dp
        )
    ) {

        // Short, readable puzzle instruction.
        Text(
            text = "Find the missing number",
            style = if (compact) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.titleLarge
            },
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        /**
         * Only the image is displayed here.
         *
         * The answer choices will appear alongside
         * this image in landscape and below in portrait.
         */
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 185.dp else 220.dp),
            contentAlignment = Alignment.Center
        ) {

            if (imageBitmap != null) {

                Image(
                    bitmap = imageBitmap,
                    contentDescription =
                        "Visual maths puzzle. Find the missing number.",
                    modifier = Modifier.fillMaxWidth(),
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
    }
}
