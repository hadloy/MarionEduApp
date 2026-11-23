
package com.example.marioneduapp

import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.model.PuzzleType
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository
import com.example.marioneduapp.viewModel.ImagePuzzleViewModel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

import org.mockito.Mockito

import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ImagePuzzleViewModelTest {

    private lateinit var sessionRepository: PuzzleSessionRepository
    private lateinit var resultRepository: GameResultRepository
    private lateinit var viewModel: ImagePuzzleViewModel

    // Execute launched ViewModel work immediately in tests.
    private val dispatcher = UnconfinedTestDispatcher()

    // Prepare ten predictable questions without the Web API.
    private val testPuzzles = (1..10).map { number ->
        Puzzle(
            id = "test_$number",
            level = 1,
            type = PuzzleType.CALCULATION,
            instruction = "Solve question $number",
            correctAnswer = number + 10
        )
    }

    @Before
    fun setUp() {
        // Replace the Android Main dispatcher.
        Dispatchers.setMain(dispatcher)

        // Mock both external dependencies.
        sessionRepository = Mockito.mock(
            PuzzleSessionRepository::class.java
        )

        resultRepository = Mockito.mock(
            GameResultRepository::class.java
        )

        // Supply exactly ten questions to the ViewModel.
        runBlocking {
            Mockito.`when`(
                sessionRepository.createSession(1)
            ).thenReturn(testPuzzles)
        }

        // Test the real ViewModel with mocked repositories.
        viewModel = ImagePuzzleViewModel(
            repository = sessionRepository,
            gameResultRepository = resultRepository,
            username = "TestExplorer"
        )
    }

    @After
    fun tearDown() {
        // Stop the timer and release test dispatcher state.
        viewModel.exitGame()
        Dispatchers.resetMain()
    }

    // Start a round and confirm questions finished loading.
    private fun startEasyRound() {
        viewModel.startLevel(1)

        val state = viewModel.uiState.value

        assertFalse(
            "The question loading job should have finished.",
            state.isLoading
        )

        assertNull(
            "The round should not contain a loading error.",
            state.errorMessage
        )

        assertNotNull(
            "The first question must be available.",
            state.selectedPuzzle
        )
    }

    // Submit the correct answer for the current question.
    private fun answerCurrentQuestionCorrectly() {
        val puzzle = viewModel.uiState.value.selectedPuzzle

        assertNotNull(
            "A question must exist before answering.",
            puzzle
        )

        val correctAnswer = puzzle!!.correctAnswer

        viewModel.selectOption(correctAnswer)
        viewModel.submitSelectedOption()
    }

    @Test
    fun startLevel_loadsTenQuestions() {
        // Start an Easy round.
        startEasyRound()

        val state = viewModel.uiState.value

        assertEquals(1, state.selectedLevel)
        assertEquals(1, state.questionNumber)
        assertEquals(10, state.totalQuestions)
        assertEquals(0, state.score)

        assertFalse(state.isComplete)
        assertFalse(state.isPaused)
    }

    @Test
    fun startLevel_createsFourUniqueAnswerOptions() {
        startEasyRound()

        val puzzle = viewModel.uiState.value.selectedPuzzle!!

        // Check option count and uniqueness.
        assertEquals(4, puzzle.options.size)
        assertEquals(4, puzzle.options.toSet().size)

        // The correct answer must appear exactly once.
        assertEquals(
            1,
            puzzle.options.count {
                it == puzzle.correctAnswer
            }
        )
    }

    @Test
    fun correctAnswer_addsOnePointOnly() {
        startEasyRound()

        // Submit the correct choice.
        answerCurrentQuestionCorrectly()

        assertEquals(
            "A correct answer must award one point.",
            1,
            viewModel.uiState.value.score
        )

        assertTrue(viewModel.uiState.value.answerSubmitted)

        // Repeated submission must not award extra points.
        viewModel.submitSelectedOption()

        assertEquals(
            "Submitting twice must not increase the score.",
            1,
            viewModel.uiState.value.score
        )
    }

    @Test
    fun incorrectAnswer_doesNotIncreaseScore() {
        startEasyRound()

        val puzzle = viewModel.uiState.value.selectedPuzzle!!

        // Select one of the generated wrong options.
        val incorrectAnswer = puzzle.options.first {
            it != puzzle.correctAnswer
        }

        viewModel.selectOption(incorrectAnswer)
        viewModel.submitSelectedOption()

        assertEquals(0, viewModel.uiState.value.score)
        assertTrue(viewModel.uiState.value.answerSubmitted)
        assertNotNull(viewModel.uiState.value.feedback)
    }

    @Test
    fun nextPuzzle_advancesAndClearsAnswer() {
        startEasyRound()

        // Complete the first question.
        answerCurrentQuestionCorrectly()
        viewModel.nextPuzzle()

        val state = viewModel.uiState.value

        // Question two begins with no selected answer.
        assertEquals(2, state.questionNumber)
        assertNull(state.selectedOption)
        assertNull(state.feedback)
        assertFalse(state.answerSubmitted)

        // The earned point must be retained.
        assertEquals(1, state.score)
    }

    @Test
    fun pauseGame_blocksAnswerSubmission() {
        startEasyRound()

        val puzzle = viewModel.uiState.value.selectedPuzzle!!

        // Select an answer before pausing.
        viewModel.selectOption(puzzle.correctAnswer)

        viewModel.pauseGame()

        assertTrue(viewModel.uiState.value.isPaused)

        // No submission is allowed while paused.
        viewModel.submitSelectedOption()

        assertEquals(0, viewModel.uiState.value.score)
        assertFalse(viewModel.uiState.value.answerSubmitted)

        // Resuming preserves the question.
        viewModel.resumeGame()

        assertFalse(viewModel.uiState.value.isPaused)
        assertEquals(1, viewModel.uiState.value.questionNumber)
    }

    @Test
    fun restartRound_resetsScoreAndQuestion() {
        startEasyRound()

        // Earn a point before restarting.
        answerCurrentQuestionCorrectly()

        assertEquals(1, viewModel.uiState.value.score)

        val previousRound = viewModel.uiState.value.roundNumber

        // Start a new round at the same difficulty.
        viewModel.restartRound()

        val state = viewModel.uiState.value

        assertEquals(1, state.selectedLevel)
        assertEquals(1, state.questionNumber)
        assertEquals(10, state.totalQuestions)
        assertEquals(0, state.score)

        assertEquals(
            previousRound + 1,
            state.roundNumber
        )

        assertFalse(state.isPaused)
        assertFalse(state.answerSubmitted)
    }

    @Test
    fun completingTenQuestions_savesOneResult() {
        startEasyRound()

        // Complete every question correctly.
        repeat(10) {
            answerCurrentQuestionCorrectly()
            viewModel.nextPuzzle()
        }

        val state = viewModel.uiState.value

        // Check the final result.
        assertTrue(
            "The tenth answer must complete the round.",
            state.isComplete
        )

        assertEquals(10, state.score)
        assertEquals(10, state.totalQuestions)
        assertEquals(10, state.questionNumber)
        assertNull(state.selectedPuzzle)

        // Verify the exact save call without Mockito matchers.
        runBlocking {
            Mockito.verify(
                resultRepository,
                Mockito.times(1)
            ).saveResult(
                username = "TestExplorer",
                level = 1,
                score = 10,
                durationSeconds = state.elapsedSeconds
            )
        }

        // The mocked repository completed without an error.
        assertTrue(state.resultSaved)
        assertFalse(state.isSavingResult)
        assertNull(state.resultSaveError)
    }
}
