package com.example.marioneduapp.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.marioneduapp.utils.rememberAssetImage

@Composable
fun ImagePuzzleCard(
    imagePath: String,
    feedback: String?,
    answerSubmitted: Boolean,
    onAnswerSubmitted: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    // Stores the child's typed answer.
    // Resets when a different puzzle image is selected.
    var answerText by rememberSaveable(imagePath) {
        mutableStateOf("")
    }

    // Use the image-loading utility we already tested.
    val imageBitmap = rememberAssetImage(imagePath)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Find the missing number",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = "Maths puzzle with a missing number",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Text(
                text = "Unable to load puzzle image",
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Numeric input for the player's answer.
        OutlinedTextField(
            value = answerText,
            onValueChange = { newValue ->
                if (newValue.all { it.isDigit() }) {
                    answerText = newValue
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

        Spacer(modifier = Modifier.height(16.dp))

        // Send a valid number to the parent GameScreen.
        Button(
            onClick = {
                answerText.toIntOrNull()?.let { answer ->
                    onAnswerSubmitted(answer)
                }
            },
            enabled = !answerSubmitted &&
                    imageBitmap != null &&
                    answerText.toIntOrNull() != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit Answer")
        }

        // Show the feedback provided by GameScreen.
        if (feedback != null) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = feedback,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
