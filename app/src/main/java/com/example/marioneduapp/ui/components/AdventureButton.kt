package com.example.marioneduapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Purple = Color(0xFF6255D8)
private val Lavender = Color(0xFFEAE5FC)
private val MutedPurple = Color(0xFF9A93C3)

// One consistent style for gameplay, landing and results buttons.
@Composable
fun AdventureButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
    secondary: Boolean = false
) {
    val buttonModifier = modifier
        .widthIn(max = 500.dp)
        .fillMaxWidth()
        .height(if (compact) 44.dp else 48.dp)

    val shape = RoundedCornerShape(14.dp)

    if (secondary) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = buttonModifier,
            shape = shape,
            border = BorderStroke(
                1.5.dp,
                if (enabled) Purple else MutedPurple
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Purple,
                disabledContentColor = MutedPurple
            )
        ) {
            Text(text, fontWeight = FontWeight.SemiBold)
        }
    } else {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = buttonModifier,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Purple,
                contentColor = Color.White,
                disabledContainerColor = Lavender,
                disabledContentColor = MutedPurple
            )
        ) {
            Text(text, fontWeight = FontWeight.SemiBold)
        }
    }
}