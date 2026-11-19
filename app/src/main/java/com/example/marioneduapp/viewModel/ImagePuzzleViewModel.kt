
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
 * All the information the game screen needs.
 *
 * The ViewModel owns this state, so it normally survives
 * Android configuration changes such as screen rotation.
 */
data class ImagePuzzleUiState(
    val selectedLevel: Int? = null,
    val selectedPuzzle: Puzzle? = null,
    val questionNumber: Int = 0,
    val totalQuestions: Int = 0,
    val score: Int = 0,

    // Existing answer information.
    val answerText: String = "",
    val selectedOption: Int? = null,
    val feedback: String? = null,
    val answerSubmitted: Boolean = false,

    // Session information.
    val isComplete: Boolean = false,
    val elapsedSeconds: Long = 0,
    val roundNumber: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    // NEW: whether gameplay is paused.
    val isPaused: Boolean = false,

    // Existing Room saving status.
    val isSavingResult: Boolean = false,
    val resultSaved: Boolean = false,
    val resultSaveError: String? = null
)

/**
 * Main gameplay ViewModel.
 *
 * Responsibilities:
 * - Prepare ten maths questions.
 * - Generate four answer choices for each puzzle.
 * - Manage answer selection and scoring.
 * - Track elapsed gameplay time.
 * - Pause and resume without counting paused time.
 * - Restart or change difficulty.
 * - Save completed results to Room.
 *
 * UI details such as the paused overlay are handled
 * separately by GameScreen.
 */
class ImagePuzzleViewModel(
    private val repository: PuzzleSessionRepository,
    private val gameResultRepository: GameResultRepository,
    private val username: String
) : ViewModel() {

    private val answerOptionsGenerator = AnswerOptionsGenerator()

    // The current round's prepared questions.
    private var puzzles: List<Puzzle> = emptyList()

    private val _uiState = MutableStateFlow(
        ImagePuzzleUiState()
    )

    val uiState = _uiState.asStateFlow()

    // Jobs for loading questions and updating the timer.
    private var loadingJob: Job? = null
    private var timerJob: Job? = null

    /**
     * NEW TIMER DESIGN
     *
     * accumulatedElapsedMillis:
     * Total active gameplay time from previous running periods.
     *
     * lastResumeRealtime:
     * The device elapsed-realtime timestamp when the
     * current running period began.
     *
     * Paused time is excluded because we stop counting
     * when pauseGame() is called.
     */
    private var accumulatedElapsedMillis = 0L
    private var lastResumeRealtime = 0L

    // Prevent requesting more than one Room save per round.
    private var saveRequestedForRound: Int? = null

    // ==================================================
    // START A NEW LEVEL
    // ==================================================

    /**
     * Start a new ten-question round.
     *
     * This resets:
     * - Question progress
     * - Score
     * - Selected answer
     * - Paused state
     * - Timer
     */
    fun startLevel(level: Int) {

        if (level !in 1..3) return

        // Stop work from an earlier session.
        loadingJob?.cancel()
        timerJob?.cancel()

        resetTimer()

        puzzles = emptyList()

        val nextRound = _uiState.value.roundNumber + 1

        _uiState.value = ImagePuzzleUiState(
            selectedLevel = level,
            roundNumber = nextRound,
            isLoading = true
        )

        loadingJob = viewModelScope.launch {

            try {

                // Generate the existing mix of puzzle types.
                val generatedPuzzles = repository.createSession(level)

                // Attach four unique multiple-choice answers.
                val preparedPuzzles = generatedPuzzles.map { puzzle ->

                    puzzle.copy(
                        options = answerOptionsGenerator.generate(
                            correctAnswer = puzzle.correctAnswer,
                            level = level
                        )
                    )
                }

                puzzles = preparedPuzzles

                _uiState.value = ImagePuzzleUiState(
                    selectedLevel = level,
                    selectedPuzzle = preparedPuzzles.firstOrNull(),
                    questionNumber =
                        if (preparedPuzzles.isEmpty()) 0 else 1,
                    totalQuestions = preparedPuzzles.size,
                    roundNumber = nextRound,
                    isLoading = false,
                    isComplete = preparedPuzzles.isEmpty(),
                    isPaused = false
                )

                if (preparedPuzzles.isNotEmpty()) {
                    startTimer()
                }

            } catch (exception: CancellationException) {

                // Expected if the player changes levels.
                throw exception

            } catch (exception: Exception) {

                _uiState.value = ImagePuzzleUiState(
                    selectedLevel = level,
                    roundNumber = nextRound,
                    errorMessage = "Unable to start the game."
                )
            }
        }
    }

    // ==================================================
    // PAUSE AND RESUME
    // ==================================================

    /**
     * Pause the running game.
     *
     * We record the precise elapsed milliseconds
     * before cancelling the timer-update coroutine.
     *
     * The current puzzle, selected answer and score
     * are deliberately NOT changed.
     */
    fun pauseGame() {

        val state = _uiState.value

        // Only active, loaded games can be paused.
        if (
            state.selectedLevel == null ||
            state.selectedPuzzle == null ||
            state.isLoading ||
            state.isComplete ||
            state.isPaused
        ) return

        // Capture the current running period.
        accumulatedElapsedMillis +=
            SystemClock.elapsedRealtime() - lastResumeRealtime

        // Stop updating the timer.
        timerJob?.cancel()
        timerJob = null

        // Keep the exact elapsed duration.
        _uiState.value = state.copy(
            isPaused = true,
            elapsedSeconds = accumulatedElapsedMillis / 1000
        )
    }

    /**
     * Resume a paused round.
     *
     * Do not reset accumulatedElapsedMillis.
     *
     * Start a new running period from the current
     * elapsed-realtime timestamp instead.
     *
     * The amount of time spent paused is ignored.
     */
    fun resumeGame() {

        val state = _uiState.value

        if (
            !state.isPaused ||
            state.isComplete ||
            state.selectedPuzzle == null
        ) return

        _uiState.value = state.copy(
            isPaused = false
        )

        startTimer()
    }

    /**
     * Return the current accumulated active time.
     *
     * While paused, the stored value does not change.
     * While playing, it includes the current period.
     */
    private fun currentElapsedMillis(): Long {

        val state = _uiState.value

        if (
            state.isPaused ||
            lastResumeRealtime == 0L
        ) {
            return accumulatedElapsedMillis
        }

        return accumulatedElapsedMillis +
                (
                        SystemClock.elapsedRealtime() -
                                lastResumeRealtime
                        )
    }

    // ==================================================
    // TIMER MANAGEMENT
    // ==================================================

    /**
     * Start or resume the game timer.
     *
     * SystemClock.elapsedRealtime() is appropriate
     * for measuring elapsed time because it is not
     * affected by changes to the device wall clock.
     *
     * The displayed timer is derived from the
     * accumulated active time rather than the
     * original round start time.
     */
    private fun startTimer() {

        timerJob?.cancel()

        if (
            _uiState.value.isPaused ||
            _uiState.value.isComplete ||
            _uiState.value.selectedPuzzle == null
        ) return

        lastResumeRealtime = SystemClock.elapsedRealtime()

        timerJob = viewModelScope.launch {

            while (true) {

                // Update only when gameplay is active.
                if (_uiState.value.isPaused) break

                _uiState.value = _uiState.value.copy(
                    elapsedSeconds = currentElapsedMillis() / 1000
                )

                delay(250)
            }
        }
    }

    /**
     * Reset elapsed-time tracking.
     *
     * Called only for a completely new round
     * or when leaving the difficulty.
     */
    private fun resetTimer() {

        timerJob?.cancel()
        timerJob = null

        accumulatedElapsedMillis = 0L
        lastResumeRealtime = 0L
    }

    /**
     * Stop the timer at the exact completion time.
     *
     * This excludes every previous paused interval.
     */
    private fun finishTimer(): Long {

        val finalMillis = currentElapsedMillis()

        timerJob?.cancel()
        timerJob = null

        accumulatedElapsedMillis = finalMillis
        lastResumeRealtime = 0L

        return finalMillis / 1000
    }

    // ==================================================
    // MULTIPLE-CHOICE ANSWERS
    // ==================================================

    /**
     * Select one of the four available answers.
     *
     * This does not award points yet.
     */
    fun selectOption(option: Int) {

        val state = _uiState.value
        val puzzle = state.selectedPuzzle ?: return

        if (
            state.isPaused ||
            state.isLoading ||
            state.isComplete ||
            state.answerSubmitted
        ) return

        // Only accept a provided answer choice.
        if (option !in puzzle.options) return

        _uiState.value = state.copy(
            selectedOption = option
        )
    }

    /**
     * Submit the selected multiple-choice answer.
     */
    fun submitSelectedOption() {

        val state = _uiState.value

        if (state.isPaused) return

        val selected = state.selectedOption ?: return

        submitAnswer(selected)
    }

    // ==================================================
    // LEGACY TYPED-ANSWER SUPPORT
    // ==================================================

    /**
     * Retained temporarily for compatibility.
     *
     * The new game screen uses multiple choice,
     * but existing typed-answer functions remain
     * until the final cleanup milestone.
     */
    fun updateAnswer(value: String) {

        val state = _uiState.value

        if (
            state.isPaused ||
            state.isLoading ||
            state.isComplete ||
            state.answerSubmitted ||
            state.selectedPuzzle == null
        ) return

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
     * Submit the previously used numeric input.
     */
    fun submitCurrentAnswer() {

        if (_uiState.value.isPaused) return

        val answer = _uiState.value.answerText
            .toIntOrNull()
            ?: return

        submitAnswer(answer)
    }

    // ==================================================
    // ANSWER VALIDATION
    // ==================================================

    /**
     * Verify an answer and award at most one point.
     *
     * No answer can be submitted while paused.
     */
    fun submitAnswer(answer: Int) {

        val state = _uiState.value
        val puzzle = state.selectedPuzzle ?: return

        if (
            state.isPaused ||
            state.isLoading ||
            state.isComplete ||
            state.answerSubmitted
        ) return

        val correct = answer == puzzle.correctAnswer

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
    // NEXT QUESTION OR FINISH GAME
    // ==================================================

    /**
     * Move to the next puzzle after a submission.
     *
     * The selected option and feedback are cleared
     * for every new question.
     */
    fun nextPuzzle() {

        val state = _uiState.value

        if (
            state.isPaused ||
            !state.answerSubmitted ||
            state.isComplete ||
            state.isLoading
        ) return

        val nextIndex = state.questionNumber

        if (nextIndex >= puzzles.size) {

            // The final question has been completed.
            val duration = finishTimer()

            _uiState.value = state.copy(
                selectedPuzzle = null,
                isComplete = true,
                isPaused = false,
                elapsedSeconds = duration,
                answerText = "",
                selectedOption = null
            )

            saveCompletedRound()

        } else {

            // Continue with the next question.
            _uiState.value = state.copy(
                selectedPuzzle = puzzles[nextIndex],
                questionNumber = nextIndex + 1,
                answerText = "",
                selectedOption = null,
                feedback = null,
                answerSubmitted = false
            )
        }
    }

    // ==================================================
    // RESTART, CHANGE LEVEL AND EXIT
    // ==================================================

    /**
     * Restart the current difficulty from question one.
     *
     * The old round is discarded.
     * A new round starts with score and timer at zero.
     *
     * The UI will request confirmation before calling
     * this method from the pause menu.
     */
    fun restartRound() {

        _uiState.value.selectedLevel?.let { level ->
            startLevel(level)
        }
    }

    /**
     * Return to Level Selection.
     *
     * This discards an unfinished round without
     * inserting a score into Room.
     */
    fun changeLevel() {

        loadingJob?.cancel()

        resetTimer()
        puzzles = emptyList()

        _uiState.value = ImagePuzzleUiState(
            roundNumber = _uiState.value.roundNumber + 1
        )
    }

    /**
     * Explicitly discard a running round before exiting.
     *
     * The next UI step will call this after the player
     * confirms Exit in the pause menu.
     */
    fun exitGame() {
        changeLevel()
    }

    // ==================================================
    // ROOM RESULT SAVING
    // ==================================================

    /**
     * Save a completed round once.
     *
     * Paused and abandoned rounds are not saved.
     *
     * This preserves the existing Room schema.
     */
    private fun saveCompletedRound() {

        val state = _uiState.value

        if (
            !state.isComplete ||
            state.totalQuestions == 0 ||
            state.selectedLevel == null ||
            username.isBlank()
        ) return

        if (saveRequestedForRound == state.roundNumber) {
            return
        }

        // Mark before launching to avoid duplicate requests.
        saveRequestedForRound = state.roundNumber

        val roundToSave = state.roundNumber
        val levelToSave = state.selectedLevel
        val scoreToSave = state.score
        val durationToSave = state.elapsedSeconds

        _uiState.value = state.copy(
            isSavingResult = true,
            resultSaved = false,
            resultSaveError = null
        )

        viewModelScope.launch {

            try {

                gameResultRepository.saveResult(
                    username = username,
                    level = levelToSave,
                    score = scoreToSave,
                    durationSeconds = durationToSave
                )

                // Avoid applying an old save confirmation
                // to a newer round.
                if (_uiState.value.roundNumber == roundToSave) {
                    _uiState.value = _uiState.value.copy(
                        isSavingResult = false,
                        resultSaved = true,
                        resultSaveError = null
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: Exception) {

                if (_uiState.value.roundNumber == roundToSave) {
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
}
