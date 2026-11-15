package com.example.marioneduapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

/**
 * Shared Maths Adventure button.
 *
 * All screens use this component so buttons have:
 * - Consistent colours
 * - Readable text
 * - Comfortable touch targets
 * - Support for light and dark themes
 *
 * compact = true is used for landscape layouts.
 * secondary = true creates an outlined button.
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

    // Read the currently selected Material 3 colours.
    val colors = MaterialTheme.colorScheme

    // Rounded corners match the Maths Adventure design.
    val buttonShape = RoundedCornerShape(14.dp)

    /**
     * Standard buttons are 54dp high.
     *
     * Compact buttons are at least 48dp high.
     * This keeps them accessible in landscape.
     *
     * defaultMinSize allows the button to grow when
     * larger text or accessibility settings require it.
     */
    val buttonModifier = modifier
        .widthIn(max = 500.dp)
        .fillMaxWidth()
        .defaultMinSize(
            minHeight = if (compact) 48.dp else 54.dp
        )

    /**
     * Text sizes:
     *
     * Portrait: 17sp
     * Landscape compact: 16sp
     */
    val buttonFontSize = if (compact) 16.sp else 17.sp

    // Keep disabled buttons readable in both themes.
    val disabledBackground = colors.surfaceVariant
    val disabledForeground = colors.onSurfaceVariant

    if (secondary) {

        /**
         * SECONDARY BUTTON
         *
         * Examples:
         * - Settings
         * - Back
         * - Choose Another Level
         */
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
            ),

            contentPadding = ButtonDefaults.ContentPadding
        ) {

            Text(
                text = text,
                fontSize = buttonFontSize,
                fontWeight = FontWeight.SemiBold
            )
        }

    } else {

        /**
         * PRIMARY BUTTON
         *
         * Examples:
         * - Start Adventure
         * - Submit Answer
         * - Next Question
         * - Play Again
         */
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = buttonModifier,
            shape = buttonShape,

            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary,

                // Improve contrast when the button is disabled.
                disabledContainerColor = disabledBackground,
                disabledContentColor = disabledForeground
            ),

            contentPadding = ButtonDefaults.ContentPadding
        ) {

            Text(
                text = text,
                fontSize = buttonFontSize,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
