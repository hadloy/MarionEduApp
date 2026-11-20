
package com.example.marioneduapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.material3.MaterialTheme

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

import com.example.marioneduapp.R

@Composable
fun AdventureBackground(
    level: Int? = null,
    modifier: Modifier = Modifier
) {
    // Detect whether the app is using dark mode.
    val darkTheme =
        MaterialTheme.colorScheme.background.luminance() < 0.5f

    // Select the background for the current difficulty.
    val backgroundImage: Int = when (level) {
        1 -> {
            if (darkTheme) {
                R.drawable.bg_easy_dark
            } else {
                R.drawable.bg_easy_light
            }
        }

        2 -> {
            if (darkTheme) {
                R.drawable.bg_medium_dark
            } else {
                R.drawable.bg_medium_light
            }
        }

        3 -> {
            if (darkTheme) {
                R.drawable.bg_hard_dark
            } else {
                R.drawable.bg_hard_light
            }
        }

        else -> {
            if (darkTheme) {
                R.drawable.bg_general_dark
            } else {
                R.drawable.bg_general_light
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Draw the illustration behind the screen content.
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Add a transparent overlay to improve readability.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (darkTheme) {
                        Color(0xFF171329).copy(alpha = 0.48f)
                    } else {
                        Color.White.copy(alpha = 0.40f)
                    }
                )
        )
    }
}
