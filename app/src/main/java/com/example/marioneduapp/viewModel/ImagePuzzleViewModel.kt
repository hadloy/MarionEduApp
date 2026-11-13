package com.example.marioneduapp.viewModel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ImagePuzzleUiState(
    val selectedPuzzle: Puzzle? = null,
    val questionNumber: Int = 0,
    val totalQuestions: Int = 0,
    val score: Int = 0,
    val feedback: String? = null,
    val answerSubmitted: Boolean = false,
    val isComplete: Boolean = false,

    // Time spent playing, in seconds.
    val elapsedSeconds: Long = 0
)

class ImagePuzzleViewModel(
    private val repository: PuzzleAssetRepository,
    initialImagePath: String
) : ViewModel() {

    // Prepare the three image puzzles for Level 1.
    private var puzzles = repository
        .getPuzzlesForLevel(1)
        .shuffled()

    init {
        val initialIndex = puzzles.indexOfFirst {
            it.imageName == initialImagePath
        }

        if (initialIndex > 0) {
            puzzles = listOf(puzzles[initialIndex]) +
                    puzzles.filterIndexed { index, _ ->
                        index != initialIndex
                    }
        }
    }

    private val _uiState = MutableStateFlow(
        createInitialState()
    )

    val uiState = _uiState.asStateFlow()

    // Monotonic timestamp when the round starts.
    private var startTime = SystemClock.elapsedRealtime()

    // Keeps track of the active timer coroutine.
    private var timerJob: Job? = null

    init {
        startTimer()
    }

    private fun createInitialState(): ImagePuzzleUiState {
        return ImagePuzzleUiState(
            selectedPuzzle = puzzles.firstOrNull(),
            questionNumber = if (puzzles.isEmpty()) 0 else 1,
            totalQuestions = puzzles.size,
            isComplete = puzzles.isEmpty()
        )
    }

    // Start or restart the elapsed-time timer.
    private fun startTimer() {

        // Prevent multiple timers running together.
        timerJob?.cancel()

        // Record the current monotonic time.
        startTime = SystemClock.elapsedRealtime()

        // No timer needed if there are no puzzles.
        if (_uiState.value.isComplete) return

        timerJob = viewModelScope.launch {

            while (true) {

                // Calculate actual elapsed time.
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

    // Validate the child's first submitted answer.
    fun submitAnswer(answer: Int) {

        val state = _uiState.value
        val puzzle = state.selectedPuzzle ?: return

        if (state.answerSubmitted || state.isComplete) return

        val isCorrect = answer == puzzle.correctAnswer

        _uiState.value = state.copy(
            score = state.score + if (isCorrect) 1 else 0,
            feedback = if (isCorrect) {
                "Correct! +1 point"
            } else {
                "Not quite. The answer was ${puzzle.correctAnswer}."
            },
            answerSubmitted = true
        )
    }

    // Advance to the next question or finish the round.
    fun nextPuzzle() {

        val state = _uiState.value

        if (!state.answerSubmitted || state.isComplete) return

        val nextIndex = state.questionNumber

        if (nextIndex >= puzzles.size) {

            // Capture the exact duration before stopping.
            val finalSeconds = (
                    SystemClock.elapsedRealtime() - startTime
                    ) / 1000

            timerJob?.cancel()

            _uiState.value = state.copy(
                selectedPuzzle = null,
                isComplete = true,
                elapsedSeconds = finalSeconds
            )

        } else {

            _uiState.value = state.copy(
                selectedPuzzle = puzzles[nextIndex],
                questionNumber = nextIndex + 1,
                feedback = null,
                answerSubmitted = false
            )
        }
    }

    // Begin a new round, resetting score and timer.
    fun restartRound() {

        puzzles = repository
            .getPuzzlesForLevel(1)
            .shuffled()

        _uiState.value = createInitialState()

        startTimer()
    }
}
