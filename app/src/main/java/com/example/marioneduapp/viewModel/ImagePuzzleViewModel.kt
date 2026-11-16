package com.example.marioneduapp.viewModel

import android.os.SystemClock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.repository.AnswerOptionsGenerator
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Everything the Game screen needs to display.
 *
 * The ViewModel owns the state, and Jetpack Compose
 * observes it through StateFlow.
 *
 * NEW FOR MULTIPLE CHOICE:
 * selectedOption stores the answer chosen by the player.
 *
 * We temporarily keep answerText because the existing
 * puzzle cards still use typed answers.
 */
data class ImagePuzzleUiState(
    val selectedLevel: Int? = null,
    val selectedPuzzle: Puzzle? = null,
    val questionNumber: Int = 0,
    val totalQuestions: Int = 0,
    val score: Int = 0,

    // Existing typed-answer state.
    val answerText: String = "",

    // NEW: selected multiple-choice answer.
    val selectedOption: Int? = null,

    val feedback: String? = null,
    val answerSubmitted: Boolean = false,
    val isComplete: Boolean = false,
    val elapsedSeconds: Long = 0,
    val roundNumber: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    // Existing Room result-saving state.
    val isSavingResult: Boolean = false,
    val resultSaved: Boolean = false,
    val resultSaveError: String? = null
)

/**
 * Main ViewModel for Maths Adventure gameplay.
 *
 * Responsibilities:
 * - Generate and manage game sessions.
 * - Store the selected difficulty and question.
 * - Provide four answer choices per puzzle.
 * - Track the selected answer.
 * - Validate answers and calculate scores.
 * - Manage the elapsed-time counter.
 * - Save completed results using Room.
 *
 * The ViewModel survives normal screen rotation.
 */
class ImagePuzzleViewModel(
    private val repository: PuzzleSessionRepository,
    private val gameResultRepository: GameResultRepository,
    private val username: String
) : ViewModel() {

    /**
     * Generate four multiple-choice options.
     *
     * This is the class created in Stage 1.
     */
    private val answerOptionsGenerator = AnswerOptionsGenerator()

    // Questions belonging to the current round.
    private var puzzles: List<Puzzle> = emptyList()

    // Private mutable state.
    private val _uiState = MutableStateFlow(
        ImagePuzzleUiState()
    )

    // Public read-only state observed by Compose.
    val uiState = _uiState.asStateFlow()

    // Timer and loading coroutine references.
    private var startTime = 0L
    private var timerJob: Job? = null
    private var loadingJob: Job? = null

    /**
     * Prevent requesting a Room insert more than once
     * for the same completed round.
     */
    private var saveRequestedForRound: Int? = null

    /**
     * Start a new game at a particular difficulty.
     *
     * Each new session receives:
     * - Fresh questions.
     * - Four options for each question.
     * - Score of zero.
     * - No selected answer.
     * - A fresh timer.
     */
    fun startLevel(level: Int) {

        // Only three difficulty levels are supported.
        if (level !in 1..3) return

        // Stop work belonging to the previous session.
        timerJob?.cancel()
        loadingJob?.cancel()

        // Increment the round identifier.
        val nextRound = _uiState.value.roundNumber + 1

        // Clear previous questions.
        puzzles = emptyList()

        // Display loading state.
        _uiState.value = ImagePuzzleUiState(
            selectedLevel = level,
            roundNumber = nextRound,
            isLoading = true
        )

        loadingJob = viewModelScope.launch {

            try {

                // Generate the original 10-question session.
                val generatedPuzzles = repository.createSession(
                    level
                )

                /**
                 * NEW: Attach four answer choices to each puzzle.
                 *
                 * Puzzle is a data class, so copy() lets us
                 * preserve the original puzzle while adding
                 * its four shuffled options.
                 *
                 * This works with IMAGE, PYRAMID and
                 * CALCULATION puzzles.
                 */
                val puzzlesWithOptions = generatedPuzzles.map {
                        puzzle ->

                    puzzle.copy(
                        options = answerOptionsGenerator.generate(
                            correctAnswer = puzzle.correctAnswer,
                            level = level
                        )
                    )
                }

                // Keep the prepared questions for this round.
                puzzles = puzzlesWithOptions

                // Display the first question.
                _uiState.value = ImagePuzzleUiState(
                    selectedLevel = level,
                    selectedPuzzle = puzzlesWithOptions.firstOrNull(),
                    questionNumber = if (
                        puzzlesWithOptions.isEmpty()
                    ) {
                        0
                    } else {
                        1
                    },
                    totalQuestions = puzzlesWithOptions.size,
                    roundNumber = nextRound,
                    isLoading = false,
                    isComplete = puzzlesWithOptions.isEmpty(),

                    // No answer is selected initially.
                    selectedOption = null
                )

                // Start the timer only if questions exist.
                if (puzzlesWithOptions.isNotEmpty()) {
                    startTimer()
                }

            } catch (exception: CancellationException) {

                // Cancellation is expected when changing levels.
                throw exception

            } catch (exception: Exception) {

                // Display an error instead of crashing.
                _uiState.value = ImagePuzzleUiState(
                    selectedLevel = level,
                    roundNumber = nextRound,
                    isLoading = false,
                    errorMessage = "Unable to start the game."
                )
            }
        }
    }

    // ==================================================
    // MULTIPLE-CHOICE ANSWER SELECTION
    // ==================================================

    /**
     * NEW: Select one of the four available answers.
     *
     * The chosen value is stored in the ViewModel,
     * not in an individual Compose button.
     *
     * Because the ViewModel survives rotation,
     * the selected choice remains selected.
     */
    fun selectOption(option: Int) {

        val state = _uiState.value

        // Do not allow changes outside active gameplay.
        if (
            state.isLoading ||
            state.isComplete ||
            state.answerSubmitted
        ) return

        val puzzle = state.selectedPuzzle ?: return

        /**
         * Only accept values that belong to the current
         * question's four generated options.
         *
         * This prevents invalid selections.
         */
        if (option !in puzzle.options) return

        // Save the selected choice.
        _uiState.value = state.copy(
            selectedOption = option
        )
    }

    /**
     * NEW: Submit the currently selected choice.
     *
     * If nothing has been selected, do nothing.
     *
     * The existing submitAnswer() function performs
     * validation and scoring for both answer modes.
     */
    fun submitSelectedOption() {

        val selected = _uiState.value.selectedOption
            ?: return

        submitAnswer(selected)
    }

    // ==================================================
    // EXISTING TYPED-ANSWER SUPPORT
    // ==================================================

    /**
     * Update the typed answer.
     *
     * We keep this function temporarily because the
     * existing puzzle cards still call it.
     *
     * During Stage 3, the multiple-choice interface
     * will replace the old answer input controls.
     */
    fun updateAnswer(value: String) {

        val state = _uiState.value

        if (
            state.isLoading ||
            state.isComplete ||
            state.answerSubmitted ||
            state.selectedPuzzle == null
        ) return

        // Allow an optional minus sign and numeric digits.
        if (
            value.length <= 9 &&
            value.matches(Regex("""-?\d*"""))
        ) {
            _uiState.value = state.copy(
                answerText = value
            )
        }
    }

    /**
     * Submit the existing typed answer.
     *
     * This preserves the current working interface
     * until the multiple-choice UI is ready.
     */
    fun submitCurrentAnswer() {

        val answer = _uiState.value.answerText
            .toIntOrNull()
            ?: return

        submitAnswer(answer)
    }

    // ==================================================
    // ANSWER VALIDATION AND SCORING
    // ==================================================

    /**
     * Validate a submitted answer.
     *
     * Both typed input and multiple-choice selections
     * use this same function.
     *
     * A correct answer awards one point.
     * The same question cannot be scored twice.
     */
    fun submitAnswer(answer: Int) {

        val state = _uiState.value
        val puzzle = state.selectedPuzzle ?: return

        // Prevent repeated submissions.
        if (
            state.isLoading ||
            state.answerSubmitted ||
            state.isComplete
        ) return

        val correct = answer == puzzle.correctAnswer

        // Update the player's score and feedback.
        _uiState.value = state.copy(
            score = state.score + if (correct) 1 else 0,

            feedback = if (correct) {
                "Correct! +1 point"
            } else {
                "Not quite. The answer was ${puzzle.correctAnswer}."
            },

            answerSubmitted = true
        )
    }

    // ==================================================
    // QUESTION PROGRESSION
    // ==================================================

    /**
     * Move to the next question.
     *
     * Called after the player submits an answer.
     *
     * If the player has finished the final question,
     * the round ends and the result is saved to Room.
     */
    fun nextPuzzle() {

        val state = _uiState.value

        // Do not advance before an answer is submitted.
        if (
            !state.answerSubmitted ||
            state.isComplete ||
            state.isLoading
        ) return

        /**
         * questionNumber is 1-based:
         * Question 1 has index 0.
         *
         * Therefore, questionNumber is already the
         * index of the next question.
         */
        val nextIndex = state.questionNumber

        if (nextIndex >= puzzles.size) {

            // ==========================================
            // FINISH THE ROUND
            // ==========================================

            val finalSeconds = (
                    SystemClock.elapsedRealtime() - startTime
                    ) / 1000

            // Stop the timer.
            timerJob?.cancel()

            // Display the final result.
            _uiState.value = state.copy(
                selectedPuzzle = null,
                isComplete = true,
                elapsedSeconds = finalSeconds,

                // Clear input and selection.
                answerText = "",
                selectedOption = null
            )

            // Save the completed score.
            saveCompletedRound()

        } else {

            // ==========================================
            // NEXT QUESTION
            // ==========================================

            _uiState.value = state.copy(
                selectedPuzzle = puzzles[nextIndex],
                questionNumber = nextIndex + 1,

                // Clear both answer modes.
                answerText = "",
                selectedOption = null,

                // Reset feedback and submission state.
                feedback = null,
                answerSubmitted = false
            )
        }
    }

    /**
     * Play another round of the current difficulty.
     */
    fun restartRound() {

        _uiState.value.selectedLevel?.let { level ->
            startLevel(level)
        }
    }

    /**
     * Return to difficulty selection.
     *
     * Cancel active work and clear the current game.
     */
    fun changeLevel() {

        loadingJob?.cancel()
        timerJob?.cancel()

        puzzles = emptyList()

        _uiState.value = ImagePuzzleUiState(
            roundNumber = _uiState.value.roundNumber + 1
        )
    }

    // ==================================================
    // ROOM RESULT PERSISTENCE
    // ==================================================

    /**
     * Save a completed game to Room.
     *
     * The save begins from the ViewModel,
     * not from a Composable.
     *
     * This prevents recomposition and normal rotation
     * from triggering duplicate inserts.
     */
    private fun saveCompletedRound() {

        val state = _uiState.value

        // Reject invalid or unfinished sessions.
        if (
            !state.isComplete ||
            state.totalQuestions == 0 ||
            state.selectedLevel == null ||
            username.isBlank()
        ) return

        // Prevent requesting the same save twice.
        if (saveRequestedForRound == state.roundNumber) {
            return
        }

        // Mark this round before starting the coroutine.
        saveRequestedForRound = state.roundNumber

        // Capture the final values.
        val roundToSave = state.roundNumber
        val levelToSave = state.selectedLevel
        val scoreToSave = state.score
        val durationToSave = state.elapsedSeconds

        // Show the saving status.
        _uiState.value = state.copy(
            isSavingResult = true,
            resultSaved = false,
            resultSaveError = null
        )

        viewModelScope.launch {

            try {

                // Save the result through the repository.
                gameResultRepository.saveResult(
                    username = username,
                    level = levelToSave,
                    score = scoreToSave,
                    durationSeconds = durationToSave
                )

                // Only update the same completed round.
                if (
                    _uiState.value.roundNumber == roundToSave
                ) {
                    _uiState.value = _uiState.value.copy(
                        isSavingResult = false,
                        resultSaved = true,
                        resultSaveError = null
                    )
                }

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {

                // Report a save failure.
                if (
                    _uiState.value.roundNumber == roundToSave
                ) {
                    _uiState.value = _uiState.value.copy(
                        isSavingResult = false,
                        resultSaved = false,
                        resultSaveError =
                            "Could not save this result."
                    )
                }
            }
        }
    }

    // ==================================================
    // GAME TIMER
    // ==================================================

    /**
     * Start the elapsed-time counter.
     *
     * SystemClock.elapsedRealtime() measures elapsed
     * device time independently of the wall clock.
     *
     * The timer continues across normal rotation.
     *
     * Pause/Resume will be implemented in a later stage.
     */
    private fun startTimer() {

        timerJob?.cancel()

        if (_uiState.value.isComplete) return

        // Record when this game session began.
        startTime = SystemClock.elapsedRealtime()

        timerJob = viewModelScope.launch {

            while (true) {

                val seconds = (
                        SystemClock.elapsedRealtime() - startTime
                        ) / 1000

                _uiState.value = _uiState.value.copy(
                    elapsedSeconds = seconds
                )

                delay(250)
            }
        }
    }
}
