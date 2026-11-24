
package com.example.marioneduapp

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.util.Log

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement

import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameRotationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val tag = "GameRotationTest"

    // Check whether screen text is available.
    private fun hasScreenText(text: String): Boolean {
        return composeRule.onAllNodesWithText(
            text = text,
            substring = true,
            useUnmergedTree = true
        ).fetchSemanticsNodes().isNotEmpty()
    }

    // Wait for a visible screen element without fixed delays.
    private fun waitForText(
        text: String,
        timeoutMillis: Long = 15000
    ) {
        composeRule.waitUntil(timeoutMillis) {
            hasScreenText(text)
        }
    }

    // Wait until Android reports the requested orientation.
    private fun rotateTo(
        requestedOrientation: Int,
        expectedOrientation: Int
    ) {
        Log.i(tag, "Requesting orientation: $requestedOrientation")

        composeRule.runOnUiThread {
            composeRule.activity.requestedOrientation =
                requestedOrientation
        }

        composeRule.waitUntil(timeoutMillis = 15000) {
            composeRule.activity.resources
                .configuration.orientation == expectedOrientation
        }

        Log.i(tag, "Orientation change completed")
    }

    // Navigate normally into an Easy game.
    private fun startEasyGame() {

        Log.i(tag, "Starting Easy game")

        rotateTo(
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            Configuration.ORIENTATION_PORTRAIT
        )

        // Wait for Landing to provide the nickname field.
        composeRule.waitUntil(timeoutMillis = 15000) {
            composeRule.onAllNodes(
                hasSetTextAction()
            ).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNode(
            hasSetTextAction()
        ).performTextReplacement("RotationTester")

        // Navigate from Landing to Home.
        composeRule.onNodeWithText(
            "Continue"
        ).performClick()

        waitForText("Choose your challenge")

        // Select Easy difficulty.
        composeRule.onNodeWithText(
            "Easy"
        ).performClick()

        // Wait for the first question and initial score.
        waitForText("Question 1/10", 30000)
        waitForText("Score 0/10")

        Log.i(tag, "Easy game loaded successfully")
    }

    // Check current question number and score.
    private fun assertPortraitGameState() {

        composeRule.onNodeWithText(
            "Question 1/10"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Score 0/10"
        ).assertIsDisplayed()
    }

    // Check landscape-specific HUD labels.
    private fun assertLandscapeGameState() {

        composeRule.onNodeWithText(
            "Q 1/10"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Score 0"
        ).assertIsDisplayed()
    }

    @Test
    fun rotatingGame_preservesQuestionAndScore() {

        startEasyGame()

        // Confirm initial state.
        assertPortraitGameState()

        Log.i(tag, "Rotating active game to landscape")

        rotateTo(
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
            Configuration.ORIENTATION_LANDSCAPE
        )

        // Wait until landscape HUD is ready.
        waitForText("Q 1/10")
        waitForText("Score 0")

        assertLandscapeGameState()

        Log.i(tag, "Rotating active game back to portrait")

        rotateTo(
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            Configuration.ORIENTATION_PORTRAIT
        )

        // Confirm game progress was retained.
        waitForText("Question 1/10")
        waitForText("Score 0/10")

        assertPortraitGameState()

        Log.i(tag, "Active game rotation test passed")
    }

    @Test
    fun rotatingPausedGame_preservesPauseState() {

        startEasyGame()

        // Pause the current game.
        composeRule.onNodeWithText(
            "Ⅱ Pause"
        ).performClick()

        waitForText("Game Paused")

        composeRule.onNodeWithText(
            "Game Paused"
        ).assertIsDisplayed()

        Log.i(tag, "Rotating paused game to landscape")

        rotateTo(
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
            Configuration.ORIENTATION_LANDSCAPE
        )

        // Pause overlay should remain visible.
        waitForText("Game Paused")

        composeRule.onNodeWithText(
            "Game Paused"
        ).assertIsDisplayed()

        // Resume the same game.
        composeRule.onNodeWithText(
            "Resume Game"
        ).performClick()

        // Confirm progress was not reset.
        waitForText("Q 1/10")
        waitForText("Score 0")

        assertLandscapeGameState()

        Log.i(tag, "Paused game rotation test passed")
    }

    @After
    fun restoreOrientation() {

        // Leave the emulator in portrait for other tests.
        composeRule.runOnUiThread {
            composeRule.activity.requestedOrientation =
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }
}
