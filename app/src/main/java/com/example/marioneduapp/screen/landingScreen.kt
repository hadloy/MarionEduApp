
package com.example.marioneduapp.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import com.example.marioneduapp.R
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.isLandscape

@Composable
fun LandingScreen(
    onStartAdventure: (String) -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {

    // Preserve username during device rotation.
    var username by rememberSaveable {
        mutableStateOf("")
    }

    // Preserve username validation during rotation.
    var showError by rememberSaveable {
        mutableStateOf(false)
    }

    val landscape = isLandscape()

    // Use the current app theme rather than the device setting.
    val isDarkMode =
        MaterialTheme.colorScheme.background.luminance() < 0.5f

    // Select the matching existing background image.
    val backgroundResource = if (isDarkMode) {
        R.drawable.bg_general_dark
    } else {
        R.drawable.bg_general_light
    }

    // Validate the nickname before opening Home.
    val startAdventure: () -> Unit = {
        val cleanName = username.trim()

        if (cleanName.isEmpty()) {
            showError = true
        } else {
            showError = false
            onStartAdventure(cleanName)
        }
    }

    // Clear validation feedback after editing the nickname.
    val updateUsername: (String) -> Unit = { value ->
        username = value
        showError = false
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {

        // Fill the screen with the current theme background.
        Image(
            painter = painterResource(
                id = backgroundResource
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (landscape) {

            // Use a fixed-height row that fits the available screen.
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Keep the logo visible on the left.
                Box(
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    AdventureLogo(compact = true)
                }

                // Scroll ONLY the form on the right.
                Column(
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {

                    LandingFormCard(
                        username = username,
                        onUsernameChange = updateUsername,
                        showError = showError,
                        compact = true,
                        onStart = startAdventure,
                        onSettings = onSettings
                    )

                    // Extra space ensures the final button is reachable.
                    Box(
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }

        } else {

            // Scroll the entire Landing content in portrait.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = 20.dp,
                        vertical = 24.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                AdventureLogo(compact = false)

                LandingFormCard(
                    username = username,
                    onUsernameChange = updateUsername,
                    showError = showError,
                    compact = false,
                    onStart = startAdventure,
                    onSettings = onSettings
                )
            }
        }
    }
}

// Display the existing logo as a supported drawable.
@Composable
private fun AdventureLogo(
    compact: Boolean
) {

    Image(
        painter = painterResource(
            id = R.drawable.maths_adventure_logo
        ),
        contentDescription = "Maths Adventure logo",
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(
            if (compact) 90.dp else 160.dp
        )
    )
}

// Display a readable welcome card over the illustrated background.
@Composable
private fun LandingFormCard(
    username: String,
    onUsernameChange: (String) -> Unit,
    showError: Boolean,
    compact: Boolean,
    onStart: () -> Unit,
    onSettings: () -> Unit
) {

    val keyboardController = LocalSoftwareKeyboardController.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp),
        shape = RoundedCornerShape(
            if (compact) 18.dp else 24.dp
        ),
        color = MaterialTheme.colorScheme.surface.copy(
            alpha = 0.96f
        ),
        shadowElevation = 6.dp
    ) {

        Column(
            modifier = Modifier.padding(
                horizontal = if (compact) 12.dp else 22.dp,
                vertical = if (compact) 10.dp else 22.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                if (compact) 6.dp else 14.dp
            )
        ) {

            Text(
                text = "Ready for your next adventure?",
                style = if (compact) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.titleLarge
                },
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Solve maths puzzles, explore three levels and collect points!",
                style = if (compact) {
                    MaterialTheme.typography.bodySmall
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Text(
                text = "What's your name?",
                style = if (compact) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.titleMedium
                },
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            OutlinedTextField(
                value = username,
                onValueChange = { value ->

                    // Limit usernames to 20 characters on one line.
                    if (value.length <= 20 && '\n' !in value) {
                        onUsernameChange(value)
                    }
                },
                label = {
                    Text("Your name or nickname")
                },
                singleLine = true,
                isError = showError,
                textStyle = MaterialTheme.typography.bodyLarge,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        keyboardController?.hide()
                        onStart()
                    }
                ),
                supportingText = {
                    Text(
                        if (showError) {
                            "Please enter your name to continue."
                        } else {
                            "You can use a nickname."
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            AdventureButton(
                text = "Continue",
                compact = compact,
                onClick = {
                    keyboardController?.hide()
                    onStart()
                }
            )

            AdventureButton(
                text = "Settings",
                compact = compact,
                secondary = true,
                onClick = onSettings
            )
        }
    }
}
