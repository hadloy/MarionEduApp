package com.example.marioneduapp.ui.components

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.marioneduapp.ui.theme.AdventureDarkPurple
import com.example.marioneduapp.ui.theme.AdventureGreen
import com.example.marioneduapp.ui.theme.AdventureLavender
import com.example.marioneduapp.ui.theme.AdventureMint
import com.example.marioneduapp.ui.theme.AdventureYellow

@Composable
fun LevelSelectionContent(
    username: String,
    landscape: Boolean,
    onLevelSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (landscape) 12.dp else 18.dp
        )
    ) {

        Text(
            text = "Welcome, $username!",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = "Choose Your Adventure",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Pick a level to begin!",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        if (landscape) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LevelCard(
                    title = "Easy",
                    subtitle = "Start exploring",
                    symbol = "+",
                    background = AdventureMint,
                    foreground = AdventureGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { onLevelSelected(1) }
                )

                LevelCard(
                    title = "Medium",
                    subtitle = "Keep growing",
                    symbol = "×",
                    background = AdventureLavender,
                    foreground = AdventureDarkPurple,
                    modifier = Modifier.weight(1f),
                    onClick = { onLevelSelected(2) }
                )

                LevelCard(
                    title = "Hard",
                    subtitle = "Challenge yourself",
                    symbol = "÷",
                    background = AdventureYellow,
                    foreground = AdventureDarkPurple,
                    modifier = Modifier.weight(1f),
                    onClick = { onLevelSelected(3) }
                )
            }
        } else {
            LevelCard(
                title = "Easy",
                subtitle = "Start exploring",
                symbol = "+",
                background = AdventureMint,
                foreground = AdventureGreen,
                onClick = { onLevelSelected(1) }
            )

            LevelCard(
                title = "Medium",
                subtitle = "Keep growing",
                symbol = "×",
                background = AdventureLavender,
                foreground = AdventureDarkPurple,
                onClick = { onLevelSelected(2) }
            )

            LevelCard(
                title = "Hard",
                subtitle = "Challenge yourself",
                symbol = "÷",
                background = AdventureYellow,
                foreground = AdventureDarkPurple,
                onClick = { onLevelSelected(3) }
            )
        }
    }
}

@Composable
private fun LevelCard(
    title: String,
    subtitle: String,
    symbol: String,
    background: Color,
    foreground: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = background
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = foreground
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = foreground
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = foreground
                )
            }
        }
    }
}
