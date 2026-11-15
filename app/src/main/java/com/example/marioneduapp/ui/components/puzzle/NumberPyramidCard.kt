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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.marioneduapp.ui.theme.AdventurePurple as Purple
import com.example.marioneduapp.ui.theme.AdventureLavender as Lavender
import com.example.marioneduapp.ui.theme.AdventureMint as Mint
import com.example.marioneduapp.ui.theme.AdventureDarkPurple as DarkPurple
import com.example.marioneduapp.ui.theme.AdventureGreen


@Composable
fun NumberPyramidCard(
    pyramid: NumberPyramid,
    feedback: String?,
    answerSubmitted: Boolean,
    onAnswerSubmitted: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    var answerText by rememberSaveable(pyramid) {
        mutableStateOf("")
    }

    val tileWidth = if (compact) 68.dp else 76.dp
    val tileHeight = if (compact) 42.dp else 58.dp
    val gap = if (compact) 4.dp else 6.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        Text(
            "Number Pyramid",
            style = if (compact) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.titleLarge
            },
            fontWeight = FontWeight.Bold
        )

        if (!compact) {
            Text(
                "Each block is the sum of the two below it.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        PyramidTile(
            pyramid.topNumber,
            Purple,
            Color.White,
            tileWidth,
            tileHeight
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            pyramid.middleRow.forEachIndexed { index, number ->
                if (index == pyramid.missingIndex) {
                    BasicTextField(
                        value = answerText,
                        onValueChange = { value ->
                            if (
                                value.length <= 4 &&
                                value.all { it.isDigit() }
                            ) {
                                answerText = value
                            }
                        },
                        enabled = !answerSubmitted,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        textStyle = TextStyle(
                            color = DarkPurple,
                            fontSize = MaterialTheme.typography
                                .titleLarge.fontSize,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier
                            .size(
                                width = tileWidth,
                                height = tileHeight
                            )
                            .background(
                                Mint,
                                RoundedCornerShape(12.dp)
                            )
                            .border(
                                2.dp,
                                Purple,
                                RoundedCornerShape(12.dp)
                            ),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.Center) {
                                if (answerText.isEmpty()) {
                                    Text(
                                        "?",
                                        style = MaterialTheme.typography
                                            .titleLarge,
                                        color = DarkPurple
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                } else {
                    PyramidTile(
                        number,
                        Lavender,
                        DarkPurple,
                        tileWidth,
                        tileHeight
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            pyramid.bottomRow.forEach { number ->
                PyramidTile(
                    number,
                    Mint,
                    AdventureGreen,
                    tileWidth,
                    tileHeight
                )
            }
        }

        AdventureButton(
            text = "Submit Answer",
            compact = compact,
            enabled = !answerSubmitted &&
                    answerText.toIntOrNull() != null,
            onClick = {
                answerText.toIntOrNull()?.let(onAnswerSubmitted)
            }
        )

        if (feedback != null) {
            Text(
                feedback,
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
            .size(
                width = width,
                height = height
            )
            .background(
                background,
                RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            number.toString(),
            color = foreground,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
