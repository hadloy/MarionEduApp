package com.example.marioneduapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size

import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Reusable top navigation bar for Maths Adventure.
 *
 * Use this component on:
 * - Level Selection
 * - Score History
 * - Settings
 *
 * Benefits:
 * - A consistent Back button.
 * - Correct vertical alignment with the title.
 * - Large touch area for accessibility.
 * - Automatic light and dark theme colours.
 *
 * This component does NOT perform navigation itself.
 * The parent screen supplies the onBack callback.
 */
@Composable
fun AdventureTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.surface
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            /**
             * Back button.
             *
             * IconButton provides a large touch target.
             * This is easier to press than a simple
             * text arrow.
             */
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp)
            ) {

                /**
                 * Draw the arrow ourselves.
                 *
                 * No Material Icons dependency is needed.
                 * Canvas uses the current theme's
                 * primary colour.
                 */
                Canvas(
                    modifier = Modifier.size(24.dp)
                ) {

                    val arrowColor = colors.primary

                    // Horizontal line of the arrow.
                    drawLine(
                        color = arrowColor,
                        start = Offset(
                            x = size.width * 0.18f,
                            y = size.height * 0.5f
                        ),
                        end = Offset(
                            x = size.width * 0.85f,
                            y = size.height * 0.5f
                        ),
                        strokeWidth = 2.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Upper diagonal.
                    drawLine(
                        color = arrowColor,
                        start = Offset(
                            x = size.width * 0.18f,
                            y = size.height * 0.5f
                        ),
                        end = Offset(
                            x = size.width * 0.48f,
                            y = size.height * 0.2f
                        ),
                        strokeWidth = 2.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Lower diagonal.
                    drawLine(
                        color = arrowColor,
                        start = Offset(
                            x = size.width * 0.18f,
                            y = size.height * 0.5f
                        ),
                        end = Offset(
                            x = size.width * 0.48f,
                            y = size.height * 0.8f
                        ),
                        strokeWidth = 2.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            /**
             * Screen title.
             *
             * The title and icon are inside the same
             * Row with CenterVertically alignment.
             *
             * This fixes the alignment issue visible
             * in the earlier screenshots.
             */
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                maxLines = 1
            )
        }
    }
}
