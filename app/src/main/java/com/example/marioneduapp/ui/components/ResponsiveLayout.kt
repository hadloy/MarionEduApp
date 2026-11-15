package com.example.marioneduapp.ui.components

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

// Returns true when the device is in landscape mode.
@Composable
fun isLandscape(): Boolean {
    val configuration = LocalConfiguration.current

    return configuration.orientation ==
            Configuration.ORIENTATION_LANDSCAPE
}
