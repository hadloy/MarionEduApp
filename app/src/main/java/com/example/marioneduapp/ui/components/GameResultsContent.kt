package com.example.marioneduapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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

@Composable
fun GameResultsContent(
    username: String,
    levelName: String,
    score: Int,
    totalQuestions: Int,
    formattedTime: String,
    landscape: Boolean,
    onPlayAgain: () -> Unit,
    onChangeLevel: () -> Unit,
    onScoreHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (landscape) 8.dp else 16.dp
        )
    ) {
        Text(
            text = "Adventure Complete!",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Well done, $username! Level $levelName completed.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ResultCard(
                label = "Your score",
                value = "$score/$totalQuestions",
                modifier = Modifier.weight(1f)
            )

            ResultCard(
                label = "Time",
                value = formattedTime,
                modifier = Modifier.weight(1f)
            )
        }

        if (landscape) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdventureButton(
                    text = "Play Again",
                    compact = true,
                    modifier = Modifier.weight(1f),
                    onClick = onPlayAgain
                )

                AdventureButton(
                    text = "Change Level",
                    compact = true,
                    secondary = true,
                    modifier = Modifier.weight(1f),
                    onClick = onChangeLevel
                )

                AdventureButton(
                    text = "Score History",
                    compact = true,
                    secondary = true,
                    modifier = Modifier.weight(1f),
                    onClick = onScoreHistory
                )
            }
        } else {
            AdventureButton(
                text = "Play Again",
                onClick = onPlayAgain
            )

            AdventureButton(
                text = "Choose Another Level",
                secondary = true,
                onClick = onChangeLevel
            )

            AdventureButton(
                text = "Score History",
                secondary = true,
                onClick = onScoreHistory
            )
        }
    }
}

@Composable
private fun ResultCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center
            )
        }
    }
}
