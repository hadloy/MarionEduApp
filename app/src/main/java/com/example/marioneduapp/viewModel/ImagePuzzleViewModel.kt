
package com.example.marioneduapp.viewModel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Represents everything the Game screen needs to display.
 *
 * Compose observes this state and redraws whenever it changes.
 */
data class ImagePuzzleUiState(
    val selectedLevel: Int? = null,
    val selectedPuzzle: Puzzle? = null,
    val questionNumber: Int = 0,
    val totalQuestions: Int = 0,
    val score: Int = 0,

    // Shared input state: preserved across normal screen rotation.
    val answerText: String = "",

    val feedback: String? = null,
    val answerSubmitted: Boolean = false,
    val isComplete: Boolean = false,
    val elapsedSeconds: Long = 0,
    val roundNumber: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    // New Room saving indicators for the Results screen.
    val isSavingResult: Boolean = false,
    val resultSaved: Boolean = false,
    val resultSaveError: String? = null
)

/**
 * Manages gameplay and saves completed sessions.
 *
 * This ViewModel survives normal Activity recreation, such as
 * rotating between portrait and landscape.
 */
class ImagePuzzleViewModel(
    private val repository: PuzzleSessionRepository,
    private val gameResultRepository: GameResultRepository,
    private val username: String
) : ViewModel() {

    // The current round's questions.
    private var puzzles: List<Puzzle> = emptyList()

    // Internal mutable state; only the ViewModel modifies it.
    private val _uiState = MutableStateFlow(ImagePuzzleUiState())

    // Read-only state observed by Compose.
    val uiState = _uiState.asStateFlow()

    // Timer bookkeeping.
    private var startTime = 0L
    private var timerJob: Job? = null
    private var loadingJob: Job? = null

    /**
     * Tracks which round has already triggered a database save.
     *
     * This prevents duplicate inserts during recomposition,
     * repeated taps on "See Results", and normal rotation.
     */
    private var saveRequestedForRound: Int? = null

    /**
     * Start a fresh session at the selected difficulty.
     */
    fun startLevel(level: Int) {

        if (level !in 1..3) return

        // Stop work belonging to the previous session.
        timerJob?.cancel()
        loadingJob?.cancel()

        val nextRound = _uiState.value.roundNumber + 1

        puzzles = emptyList()

        // Reset the session UI, including the answer and save status.
        _uiState.value = ImagePuzzleUiState(
            selectedLevel = level,
            roundNumber = nextRound,
            isLoading = true
        )

        loadingJob = viewModelScope.launch {
            try {

                // Generate/load the questions for this round.
                val newPuzzles = repository.createSession(level)

                puzzles = newPuzzles

                // Display the first question only after loading.
                _uiState.value = ImagePuzzleUiState(
                    selectedLevel = level,
                    selectedPuzzle = newPuzzles.firstOrNull(),
                    questionNumber = if (newPuzzles.isEmpty()) 0 else 1,
                    totalQuestions = newPuzzles.size,
                    roundNumber = nextRound,
                    isLoading = false,
                    isComplete = newPuzzles.isEmpty()
                )

                // Start counting only when a real session is ready.
                startTimer()

            } catch (exception: CancellationException) {
                // Coroutine cancellation must not be treated as an error.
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

    /**
     * Update the typed answer.
     *
     * All three puzzle cards use this shared value.
     * Neither portrait nor landscape creates its own answer.
     */
    fun updateAnswer(value: String) {

        val state = _uiState.value

        // Answers can only be edited during an active question.
        if (
            state.isLoading ||
            state.isComplete ||
            state.answerSubmitted ||
            state.selectedPuzzle == null
        ) return

        // Allow an optional negative sign and up to eight digits.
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
     * Convert the input text to a number before validation.
     */
    fun submitCurrentAnswer() {

        val answer = _uiState.value.answerText.toIntOrNull()
            ?: return

        submitAnswer(answer)
    }

    /**
     * Validate the answer and award at most one point.
     */
    fun submitAnswer(answer: Int) {

        val state = _uiState.value
        val puzzle = state.selectedPuzzle ?: return

        // Prevent multiple submissions for the same question.
        if (
            state.isLoading ||
            state.answerSubmitted ||
            state.isComplete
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

    /**
     * Move to the next question or finish the round.
     */
    fun nextPuzzle() {

        val state = _uiState.value

        // Only advance after the current answer has been submitted.
        if (
            !state.answerSubmitted ||
            state.isComplete ||
            state.isLoading
        ) return

        // questionNumber is 1-based; list indexes are 0-based.
        val nextIndex = state.questionNumber

        if (nextIndex >= puzzles.size) {

            // All questions are completed.
            val finalSeconds = (
                    SystemClock.elapsedRealtime() - startTime
                    ) / 1000

            timerJob?.cancel()

            // Publish the final score and stop showing the puzzle.
            _uiState.value = state.copy(
                selectedPuzzle = null,
                isComplete = true,
                elapsedSeconds = finalSeconds,
                answerText = ""
            )

            // Save from the ViewModel, not from the Composable.
            saveCompletedRound()

        } else {

            // Show the next question with a clear input field.
            _uiState.value = state.copy(
                selectedPuzzle = puzzles[nextIndex],
                questionNumber = nextIndex + 1,
                answerText = "",
                feedback = null,
                answerSubmitted = false
            )
        }
    }

    /**
     * Save the finished game in Room.
     *
     * This method is called only when a real round ends.
     * The save guard prevents duplicate requests for that round.
     */
    private fun saveCompletedRound() {

        val state = _uiState.value

        // Never save unfinished or empty sessions.
        if (
            !state.isComplete ||
            state.totalQuestions == 0 ||
            state.selectedLevel == null ||
            username.isBlank()
        ) return

        // Do not insert the same round again.
        if (saveRequestedForRound == state.roundNumber) return

        // Mark the round BEFORE starting the coroutine.
        saveRequestedForRound = state.roundNumber

        // Capture the completed result so later UI changes
        // cannot alter the record being inserted.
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

                // Insert one record through our Room repository.
                gameResultRepository.saveResult(
                    username = username,
                    level = levelToSave,
                    score = scoreToSave,
                    durationSeconds = durationToSave
                )

                // Only update the displayed status if the player
                // is still viewing the same completed round.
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

                // Report an insert failure rather than showing
                // a misleading "saved" message.
                if (_uiState.value.roundNumber == roundToSave) {
                    _uiState.value = _uiState.value.copy(
                        isSavingResult = false,
                        resultSaved = false,
                        resultSaveError = "Could not save this result."
                    )
                }
            }
        }
    }

    /**
     * Replay the same difficulty with a new question session.
     */
    fun restartRound() {

        _uiState.value.selectedLevel?.let { level ->
            startLevel(level)
        }
    }

    /**
     * Return to difficulty selection.
     */
    fun changeLevel() {

        loadingJob?.cancel()
        timerJob?.cancel()

        puzzles = emptyList()

        _uiState.value = ImagePuzzleUiState(
            roundNumber = _uiState.value.roundNumber + 1
        )
    }

    /**
     * Start the elapsed-time counter.
     *
     * SystemClock.elapsedRealtime() provides a monotonic clock
     * that does not change when the device's wall time changes.
     */
    private fun startTimer() {

        timerJob?.cancel()

        if (_uiState.value.isComplete) return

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
