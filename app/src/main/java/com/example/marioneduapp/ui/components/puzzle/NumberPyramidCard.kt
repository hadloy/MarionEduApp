package com.example.marioneduapp.ui.components.puzzle

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.marioneduapp.data.model.NumberPyramid
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.theme.AdventureDarkPurple
import com.example.marioneduapp.ui.theme.AdventureGreen
import com.example.marioneduapp.ui.theme.AdventureLavender
import com.example.marioneduapp.ui.theme.AdventureMint
import com.example.marioneduapp.ui.theme.AdventurePurple

@Composable
fun NumberPyramidCard(
    pyramid: NumberPyramid,
    answerText: String,
    onAnswerChange: (String) -> Unit,
    feedback: String?,
    answerSubmitted: Boolean,
    onAnswerSubmitted: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val tileWidth = if (compact) 72.dp else 84.dp
    val tileHeight = if (compact) 44.dp else 64.dp
    val gap = if (compact) 4.dp else 8.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        Text(
            text = "Number Pyramid",
            style = if (compact) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.titleLarge
            },
            fontWeight = FontWeight.Bold
        )

        if (!compact) {
            Text(
                text = "Each block is the sum of the two below it.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        PyramidTile(
            number = pyramid.topNumber,
            background = AdventurePurple,
            foreground = Color.White,
            width = tileWidth,
            height = tileHeight
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            pyramid.middleRow.forEachIndexed { index, number ->
                if (index == pyramid.missingIndex) {
                    BasicTextField(
                        value = answerText,
                        onValueChange = onAnswerChange,
                        enabled = !answerSubmitted,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        textStyle = TextStyle(
                            color = AdventureDarkPurple,
                            fontSize = MaterialTheme.typography
                                .titleLarge.fontSize,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier
                            .size(tileWidth, tileHeight)
                            .background(
                                AdventureMint,
                                RoundedCornerShape(12.dp)
                            )
                            .border(
                                2.dp,
                                AdventurePurple,
                                RoundedCornerShape(12.dp)
                            ),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.size(
                                    tileWidth,
                                    tileHeight
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (answerText.isEmpty()) {
                                    Text(
                                        text = "?",
                                        color = AdventureDarkPurple,
                                        style = MaterialTheme.typography
                                            .titleLarge
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                } else {
                    PyramidTile(
                        number = number,
                        background = AdventureLavender,
                        foreground = AdventureDarkPurple,
                        width = tileWidth,
                        height = tileHeight
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            pyramid.bottomRow.forEach { number ->
                PyramidTile(
                    number = number,
                    background = AdventureMint,
                    foreground = AdventureGreen,
                    width = tileWidth,
                    height = tileHeight
                )
            }
        }

        AdventureButton(
            text = "Submit Answer",
            compact = compact,
            enabled = !answerSubmitted &&
                    answerText.toIntOrNull() != null,
            onClick = onAnswerSubmitted
        )

        if (feedback != null) {
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PyramidTile(
    number: Int,
    background: Color,
    foreground: Color,
    width: Dp,
    height: Dp
) {
    Box(
        modifier = Modifier
            .size(width, height)
            .background(
                background,
                RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number.toString(),
            color = foreground,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
