package com.example.marioneduapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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

/**
 * Reusable four-answer selection grid.
 *
 * This component is used for all puzzle types:
 * - Image puzzles
 * - Number pyramids
 * - Calculation questions
 *
 * It does not know which answer is correct until
 * the player submits an answer.
 *
 * All selection state is owned by ImagePuzzleViewModel.
 */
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

    /**
     * We expect exactly four options.
     *
     * This check helps identify a programming error
     * during development rather than rendering an
     * incomplete set of buttons.
     */
    if (options.size != 4) {
        Text(
            text = "Answer choices unavailable.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        return
    }

    /**
     * Display two rows containing two answers each.
     *
     * Row weights give each answer equal width.
     * The compact version uses shorter tiles.
     */
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 6.dp else 12.dp
        )
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                if (compact) 6.dp else 12.dp
            )
        ) {

            AnswerChoiceTile(
                answer = options[0],
                selected = selectedOption == options[0],
                answerSubmitted = answerSubmitted,
                isCorrect = options[0] == correctAnswer,
                compact = compact,
                modifier = Modifier.weight(1f),
                onClick = {
                    onOptionSelected(options[0])
                }
            )

            AnswerChoiceTile(
                answer = options[1],
                selected = selectedOption == options[1],
                answerSubmitted = answerSubmitted,
                isCorrect = options[1] == correctAnswer,
                compact = compact,
                modifier = Modifier.weight(1f),
                onClick = {
                    onOptionSelected(options[1])
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                if (compact) 6.dp else 12.dp
            )
        ) {

            AnswerChoiceTile(
                answer = options[2],
                selected = selectedOption == options[2],
                answerSubmitted = answerSubmitted,
                isCorrect = options[2] == correctAnswer,
                compact = compact,
                modifier = Modifier.weight(1f),
                onClick = {
                    onOptionSelected(options[2])
                }
            )

            AnswerChoiceTile(
                answer = options[3],
                selected = selectedOption == options[3],
                answerSubmitted = answerSubmitted,
                isCorrect = options[3] == correctAnswer,
                compact = compact,
                modifier = Modifier.weight(1f),
                onClick = {
                    onOptionSelected(options[3])
                }
            )
        }
    }
}

/**
 * One selectable answer tile.
 *
 * Before submission:
 * - Unselected options use the surface colour.
 * - The selected option has a purple border.
 *
 * After submission:
 * - The correct answer is highlighted.
 * - An incorrect selected answer is also highlighted
 *   to show what the player chose.
 * - All options become non-interactive.
 */
@Composable
private fun AnswerChoiceTile(
    answer: Int,
    selected: Boolean,
    answerSubmitted: Boolean,
    isCorrect: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    // Read the active theme colours.
    val colors = MaterialTheme.colorScheme

    /**
     * Select the background according to answer state.
     *
     * Green identifies the correct answer only
     * AFTER the player has submitted.
     *
     * This avoids revealing the solution beforehand.
     */
    val backgroundColor = when {
        answerSubmitted && isCorrect ->
            colors.secondaryContainer

        answerSubmitted && selected && !isCorrect ->
            colors.errorContainer

        selected ->
            colors.primaryContainer

        else ->
            colors.surfaceVariant
    }

    val foregroundColor = when {
        answerSubmitted && isCorrect ->
            colors.onSecondaryContainer

        answerSubmitted && selected && !isCorrect ->
            colors.onErrorContainer

        selected ->
            colors.onPrimaryContainer

        else ->
            colors.onSurface
    }

    // Highlight the current selection with a stronger border.
    val borderColor = when {
        answerSubmitted && isCorrect -> colors.secondary
        answerSubmitted && selected && !isCorrect -> colors.error
        selected -> colors.primary
        else -> colors.outlineVariant
    }

    Card(
        modifier = modifier
            .heightIn(
                min = if (compact) 52.dp else 76.dp
            )
            .clickable(
                enabled = !answerSubmitted,
                onClick = onClick
            ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = borderColor
        ),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor,
            contentColor = foregroundColor
        )
    ) {

        /**
         * Centre the answer in the complete card.
         *
         * Use sufficient padding so large numbers
         * don't touch the border.
         */
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 8.dp,
                    vertical = if (compact) 12.dp else 20.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = answer.toString(),
                fontSize = if (compact) 21.sp else 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = foregroundColor,
                maxLines = 1
            )
        }
    }
}
