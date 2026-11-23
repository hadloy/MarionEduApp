
package com.example.marioneduapp

import android.content.pm.ActivityInfo

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement

import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameRotationTest {

    // Launch the actual application for each test.
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    // Check whether text is present on the current screen.
    private fun hasScreenText(label: String): Boolean {
        return composeRule.onAllNodesWithText(
            label
        ).fetchSemanticsNodes().isNotEmpty()
    }

    // Start a new Easy game through normal navigation.
    private fun startEasyGame() {

        // Start the application in portrait orientation.
        composeRule.runOnUiThread {
            composeRule.activity.requestedOrientation =
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        // Enter a valid nickname on the Landing screen.
        composeRule.onNode(
            hasSetTextAction()
        ).performTextReplacement("RotationTester")

        // Navigate from Landing to Home.
        composeRule.onNodeWithText(
            "Continue"
        ).performClick()

        // Wait until Home is displayed.
        composeRule.waitUntil(timeoutMillis = 10000) {
            hasScreenText("Choose your challenge")
        }

        // Select Easy difficulty.
        composeRule.onNodeWithText(
            "Easy"
        ).performClick()

        // Wait for the first question to appear.
        composeRule.waitUntil(timeoutMillis = 30000) {
            hasScreenText("Question 1/10") &&
                    hasScreenText("Score 0/10")
        }
    }

    // Change device orientation using the activity.
    private fun rotateTo(orientation: Int) {

        // Request a configuration change on the UI thread.
        composeRule.runOnUiThread {
            composeRule.activity.requestedOrientation = orientation
        }
    }

    @Test
    fun rotatingGame_preservesQuestionAndScore() {

        // Start a fresh Easy round.
        startEasyGame()

        // Confirm initial question and score.
        composeRule.onNodeWithText(
            "Question 1/10"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Score 0/10"
        ).assertIsDisplayed()

        // Rotate from portrait to landscape.
        rotateTo(
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        )

        // Wait for the landscape interface.
        composeRule.waitUntil(timeoutMillis = 15000) {
            hasScreenText("Q 1/10") &&
                    hasScreenText("Score 0")
        }

        // Verify that rotation preserved the game state.
        composeRule.onNodeWithText(
            "Q 1/10"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Score 0"
        ).assertIsDisplayed()

        // Return to portrait orientation.
        rotateTo(
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        )

        // Wait for the portrait interface again.
        composeRule.waitUntil(timeoutMillis = 15000) {
            hasScreenText("Question 1/10") &&
                    hasScreenText("Score 0/10")
        }

        // Question and score should remain unchanged.
        composeRule.onNodeWithText(
            "Question 1/10"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Score 0/10"
        ).assertIsDisplayed()
    }

    @Test
    fun rotatingPausedGame_preservesPauseState() {

        // Start the first Easy question.
        startEasyGame()

        // Pause the game before answering.
        composeRule.onNodeWithText(
            "Ⅱ Pause"
        ).performClick()

        // Verify the pause overlay is displayed.
        composeRule.onNodeWithText(
            "Game Paused"
        ).assertIsDisplayed()

        // Rotate while the game is paused.
        rotateTo(
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        )

        // Wait for the pause overlay after rotation.
        composeRule.waitUntil(timeoutMillis = 15000) {
            hasScreenText("Game Paused")
        }

        // Confirm the game remained paused.
        composeRule.onNodeWithText(
            "Game Paused"
        ).assertIsDisplayed()

        // Resume the existing round.
        composeRule.onNodeWithText(
            "Resume Game"
        ).performClick()

        // Verify the same question and score remain.
        composeRule.waitUntil(timeoutMillis = 10000) {
            hasScreenText("Q 1/10") &&
                    hasScreenText("Score 0")
        }

        composeRule.onNodeWithText(
            "Q 1/10"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Score 0"
        ).assertIsDisplayed()
    }
}
