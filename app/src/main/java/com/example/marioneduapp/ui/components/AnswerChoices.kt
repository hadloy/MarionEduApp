
package com.example.marioneduapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AnswerChoices(
    options: List<Int>,
    selectedOption: Int?,
    onOptionSelected: (Int) -> Unit,
    answerSubmitted: Boolean,
    correctAnswer: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    if (options.size != 4) {
        Text(
            text = "Answer choices unavailable.",
            color = MaterialTheme.colorScheme.error
        )
        return
    }

    val shortLandscape = compact && isLandscape()
    val spacing = if (shortLandscape) 4.dp else 10.dp

    // Use equal-sized choices in two rows.
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        for (rowIndex in 0..1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                for (columnIndex in 0..1) {
                    val option = options[rowIndex * 2 + columnIndex]

                    AnswerChoiceTile(
                        answer = option,
                        selected = selectedOption == option,
                        answerSubmitted = answerSubmitted,
                        isCorrect = option == correctAnswer,
                        shortLandscape = shortLandscape,
                        compact = compact,
                        onClick = { onOptionSelected(option) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnswerChoiceTile(
    answer: Int,
    selected: Boolean,
    answerSubmitted: Boolean,
    isCorrect: Boolean,
    shortLandscape: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    // Reveal correctness only after submission.
    val background = when {
        answerSubmitted && isCorrect -> colors.secondaryContainer
        answerSubmitted && selected -> colors.errorContainer
        selected -> colors.primaryContainer
        else -> colors.surfaceVariant
    }

    val foreground = when {
        answerSubmitted && isCorrect -> colors.onSecondaryContainer
        answerSubmitted && selected -> colors.onErrorContainer
        selected -> colors.onPrimaryContainer
        else -> colors.onSurface
    }

    val borderColor = when {
        answerSubmitted && isCorrect -> colors.secondary
        answerSubmitted && selected -> colors.error
        selected -> colors.primary
        else -> colors.outlineVariant
    }

    Card(
        modifier = modifier
            .heightIn(
                min = when {
                    shortLandscape -> 44.dp
                    compact -> 52.dp
                    else -> 76.dp
                }
            )
            .clickable(
                enabled = !answerSubmitted,
                onClick = onClick
            ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = borderColor
        ),
        colors = CardDefaults.cardColors(
            containerColor = background,
            contentColor = foreground
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 6.dp,
                    vertical = when {
                        shortLandscape -> 8.dp
                        compact -> 12.dp
                        else -> 20.dp
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = answer.toString(),
                fontSize = when {
                    shortLandscape -> 18.sp
                    compact -> 21.sp
                    else -> 28.sp
                },
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = foreground,
                maxLines = 1
            )
        }
    }
}
