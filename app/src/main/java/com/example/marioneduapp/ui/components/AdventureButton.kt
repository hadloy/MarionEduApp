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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.marioneduapp.ui.theme.AdventureDisabledText
import com.example.marioneduapp.ui.theme.AdventureLightLavender

// Reusable button for the entire Maths Adventure app.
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

    val buttonModifier = modifier
        .widthIn(max = 500.dp)
        .fillMaxWidth()
        .height(if (compact) 44.dp else 48.dp)

    val buttonShape = RoundedCornerShape(14.dp)

    if (secondary) {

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
                    AdventureDisabledText
                }
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = colors.primary,
                disabledContentColor = AdventureDisabledText
            )
        ) {
            Text(
                text = text,
                fontWeight = FontWeight.SemiBold
            )
        }

    } else {

        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = buttonModifier,
            shape = buttonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                disabledContainerColor = AdventureLightLavender,
                disabledContentColor = AdventureDisabledText
            )
        ) {
            Text(
                text = text,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
