package com.example.marioneduapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Shared button used throughout Maths Adventure.
 *
 * All buttons use MaterialTheme colours so they adapt
 * automatically when the player changes between themes.
 */
@Composable
fun AdventureButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
    secondary: Boolean = false
) {

    // Get the colours belonging to the selected theme.
    val colors = MaterialTheme.colorScheme

    // Consistent shape and height for every screen.
    val buttonShape = RoundedCornerShape(14.dp)

    val buttonModifier = modifier
        .widthIn(max = 500.dp)
        .fillMaxWidth()
        .height(if (compact) 44.dp else 48.dp)

    // Keep disabled controls readable in both themes.
    val disabledBackground = colors.surfaceVariant
    val disabledForeground = colors.onSurfaceVariant

    if (secondary) {

        // Secondary action: outlined rather than filled.
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = buttonModifier,
            shape = buttonShape,
            border = BorderStroke(
                width = 1.5.dp,
                color = if (enabled) {
                    colors.primary
                } else {
                    colors.onSurfaceVariant
                }
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = colors.primary,
                disabledContentColor = disabledForeground
            )
        ) {

            Text(
                text = text,
                fontWeight = FontWeight.SemiBold
            )
        }

    } else {

        // Primary action: filled with the theme's primary colour.
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = buttonModifier,
            shape = buttonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary,

                // Disabled colours must remain readable.
                disabledContainerColor = disabledBackground,
                disabledContentColor = disabledForeground
            )
        ) {

            Text(
                text = text,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
