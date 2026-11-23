
package com.example.marioneduapp

import androidx.compose.material3.MaterialTheme

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.junit4.createComposeRule

import androidx.test.ext.junit.runners.AndroidJUnit4

import com.example.marioneduapp.screen.LandingScreen

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LandingScreenTest {

    // Create a real Compose UI testing environment.
    @get:Rule
    val composeRule = createComposeRule()

    // Match the labels in the actual Landing screen.
    private val continueText = "Continue"
    private val nicknameLabel = "Your name or nickname"
    private val validationText =
        "Please enter your name to continue."

    // Display Landing and capture its navigation callbacks.
    private fun launchLanding(
        onStart: (String) -> Unit = {},
        onSettings: () -> Unit = {}
    ) {
        composeRule.setContent {
            MaterialTheme {
                LandingScreen(
                    onStartAdventure = onStart,
                    onSettings = onSettings
                )
            }
        }

        // Wait until Compose has finished rendering.
        composeRule.waitForIdle()
    }

    // Click the real Continue button.
    private fun clickContinue() {
        composeRule.onNodeWithText(
            continueText,
            useUnmergedTree = true
        ).performScrollTo()

        composeRule.onNodeWithText(
            continueText
        ).performClick()
    }

    @Test
    fun emptyNickname_showsValidationError() {
        var started = false

        // Start with an empty name.
        launchLanding(
            onStart = {
                started = true
            }
        )

        // Attempt to continue without entering text.
        clickContinue()

        // The app should display the validation message.
        composeRule.onNodeWithText(
            validationText
        ).assertIsDisplayed()

        // Invalid input must never start the adventure.
        composeRule.runOnIdle {
            assertFalse(started)
        }
    }

    @Test
    fun validNickname_startsAdventure() {
        var receivedNickname = ""

        // Capture the name passed to Home navigation.
        launchLanding(
            onStart = { nickname ->
                receivedNickname = nickname
            }
        )

        // Replace the input with a valid nickname.
        composeRule.onNodeWithText(
            nicknameLabel
        ).performTextReplacement("Explorer")

        // Continue to the next screen.
        clickContinue()

        // Confirm the callback received the correct name.
        composeRule.runOnIdle {
            assertEquals(
                "Explorer",
                receivedNickname
            )
        }
    }

    @Test
    fun spacesOnlyNickname_isRejected() {
        var started = false

        launchLanding(
            onStart = {
                started = true
            }
        )

        // Enter only spaces.
        composeRule.onNodeWithText(
            nicknameLabel
        ).performTextReplacement("   ")

        // Whitespace should fail the same validation.
        clickContinue()

        composeRule.runOnIdle {
            assertFalse(started)
        }

        // Show an explanation to the player.
        composeRule.onNodeWithText(
            validationText
        ).assertIsDisplayed()
    }

    @Test
    fun settingsButton_opensSettings() {
        var settingsRequested = false

        launchLanding(
            onSettings = {
                settingsRequested = true
            }
        )

        // Select Settings without entering a nickname.
        composeRule.onNodeWithText(
            "Settings"
        ).performClick()

        // Verify the Settings navigation callback.
        composeRule.runOnIdle {
            assertTrue(settingsRequested)
        }
    }
}
