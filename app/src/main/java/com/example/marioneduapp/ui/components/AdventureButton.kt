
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Shared buttons for Maths Adventure.
@Composable
fun AdventureButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
    secondary: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)

    val buttonModifier = modifier
        .widthIn(max = 500.dp)
        .fillMaxWidth()
        .defaultMinSize(
            minHeight = if (compact) 48.dp else 54.dp
        )

    val fontSize = if (compact) 16.sp else 17.sp

    // Opaque surfaces keep text readable over artwork.
    val secondaryBackground = colors.surface
    val secondaryText = colors.onSurface
    val disabledBackground = colors.surfaceVariant
    val disabledText = colors.onSurfaceVariant

    if (secondary) {

        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = buttonModifier,
            shape = shape,
            border = BorderStroke(
                width = 1.5.dp,
                color = if (enabled) {
                    colors.primary
                } else {
                    disabledText
                }
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = secondaryBackground,
                contentColor = secondaryText,
                disabledContainerColor = disabledBackground,
                disabledContentColor = disabledText
            ),
            contentPadding = ButtonDefaults.ContentPadding
        ) {
            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold
            )
        }

    } else {

        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = buttonModifier,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                disabledContainerColor = disabledBackground,
                disabledContentColor = disabledText
            ),
            contentPadding = ButtonDefaults.ContentPadding
        ) {
            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
