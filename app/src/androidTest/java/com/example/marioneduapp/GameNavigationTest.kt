
package com.example.marioneduapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement

import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameNavigationTest {

    // Launch the real app for each navigation test.
    @get:Rule
    val composeRule =
        createAndroidComposeRule<MainActivity>()

    // Enter a nickname and open the Home screen.
    private fun enterHome() {

        // Find the nickname field and enter a test player.
        composeRule.onNode(
            hasSetTextAction()
        ).performTextReplacement("TestExplorer")

        // Continue from Landing to Home.
        composeRule.onNodeWithText(
            "Continue"
        ).performClick()

        // Wait until Home finishes loading.
        composeRule.waitUntil(timeoutMillis = 10000) {
            composeRule.onAllNodesWithText(
                "Choose your challenge"
            ).fetchSemanticsNodes().isNotEmpty()
        }
    }

    // Choose a difficulty directly from Home.
    private fun chooseLevel(level: String) {

        // Locate the difficulty card.
        composeRule.onNodeWithText(
            level,
            substring = false
        ).performScrollTo()

        // Start the selected level.
        composeRule.onNodeWithText(
            level,
            substring = false
        ).performClick()
    }

    @Test
    fun landingToHome_displaysDifficultyChoices() {

        // Navigate to Home using a valid nickname.
        enterHome()

        // Check that Home has loaded.
        composeRule.onNodeWithText(
            "Choose your challenge"
        ).assertIsDisplayed()

        // Verify all three difficulty choices.
        composeRule.onNodeWithText(
            "Easy"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Medium"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Hard"
        ).assertIsDisplayed()

        // Verify the correct player is displayed.
        composeRule.onNodeWithText(
            "Hello, TestExplorer!"
        ).assertIsDisplayed()
    }

    @Test
    fun bottomNavigation_opensScoresAndSettings() {

        // Begin on the Home screen.
        enterHome()

        // Navigate to Scores.
        composeRule.onNodeWithText(
            "Scores"
        ).performClick()

        // The Home tab should remain available.
        composeRule.onNodeWithText(
            "Home"
        ).assertIsDisplayed()

        // Navigate to Settings.
        composeRule.onNodeWithText(
            "Settings"
        ).performClick()

        // Check that a Settings control is visible.
        composeRule.onNodeWithText(
            "Dark mode"
        ).assertIsDisplayed()

        // Return to Home using the bottom navigation.
        composeRule.onNodeWithText(
            "Home"
        ).performClick()

        composeRule.onNodeWithText(
            "Choose your challenge"
        ).assertIsDisplayed()
    }

    @Test
    fun choosingEasy_opensGameInsteadOfLevelPicker() {

        // Start from Landing and open Home.
        enterHome()

        // Start Easy with one tap.
        chooseLevel("Easy")

        // Wait until Home is no longer displayed.
        composeRule.waitUntil(timeoutMillis = 10000) {
            composeRule.onAllNodesWithText(
                "Choose your challenge"
            ).fetchSemanticsNodes().isEmpty()
        }

        // Confirm navigation away from Home.
        composeRule.onNodeWithText(
            "Choose your challenge"
        ).assertDoesNotExist()
    }

    @Test
    fun pausedGame_canExitBackToHome() {

        // Enter Home using the test nickname.
        enterHome()

        // Start an Easy game.
        chooseLevel("Easy")

        // Wait for puzzle loading to finish.
        composeRule.waitUntil(timeoutMillis = 30000) {
            composeRule.onAllNodesWithText(
                "Ⅱ Pause"
            ).fetchSemanticsNodes().isNotEmpty()
        }

        // Pause the current game.
        composeRule.onNodeWithText(
            "Ⅱ Pause"
        ).performClick()

        // Verify that the pause menu appears.
        composeRule.onNodeWithText(
            "Game Paused"
        ).assertIsDisplayed()

        // Select the option to leave the game.
        composeRule.onNodeWithText(
            "Exit to Home"
        ).performClick()

        // Confirm the exit action.
        composeRule.onNodeWithText(
            "Exit this game?"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Exit"
        ).performClick()

        // Wait until Home is displayed again.
        composeRule.waitUntil(timeoutMillis = 10000) {
            composeRule.onAllNodesWithText(
                "Choose your challenge"
            ).fetchSemanticsNodes().isNotEmpty()
        }

        // Verify that the player returned to Home.
        composeRule.onNodeWithText(
            "Choose your challenge"
        ).assertIsDisplayed()

        // Confirm another difficulty is available.
        composeRule.onNodeWithText(
            "Medium"
        ).assertIsDisplayed()
    }
}
