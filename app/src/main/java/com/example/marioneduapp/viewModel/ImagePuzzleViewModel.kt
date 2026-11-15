package com.example.marioneduapp.viewModel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.repository.PuzzleSessionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ImagePuzzleUiState(
    val selectedLevel: Int? = null,
    val selectedPuzzle: Puzzle? = null,
    val questionNumber: Int = 0,
    val totalQuestions: Int = 0,
    val score: Int = 0,
    val feedback: String? = null,
    val answerSubmitted: Boolean = false,
    val isComplete: Boolean = false,
    val elapsedSeconds: Long = 0,
    val roundNumber: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ImagePuzzleViewModel(
    private val repository: PuzzleSessionRepository
) : ViewModel() {

    private var puzzles: List<Puzzle> = emptyList()

    // Initially, no difficulty level is selected.
    private val _uiState = MutableStateFlow(
        ImagePuzzleUiState()
    )

    val uiState = _uiState.asStateFlow()

    private var startTime = 0L
    private var timerJob: Job? = null
    private var loadingJob: Job? = null

    // Called when the player selects Easy, Medium or Hard.
    fun startLevel(level: Int) {

        if (level !in 1..3) return

        timerJob?.cancel()
        loadingJob?.cancel()

        val nextRound = _uiState.value.roundNumber + 1

        puzzles = emptyList()

        _uiState.value = ImagePuzzleUiState(
            selectedLevel = level,
            roundNumber = nextRound,
            isLoading = true
        )

        loadingJob = viewModelScope.launch {

            try {
                // Load puzzles matching the selected level.
                val newPuzzles = repository.createSession(level)

                puzzles = newPuzzles

                _uiState.value = ImagePuzzleUiState(
                    selectedLevel = level,
                    selectedPuzzle = puzzles.firstOrNull(),
                    questionNumber = if (puzzles.isEmpty()) 0 else 1,
                    totalQuestions = puzzles.size,
                    isComplete = puzzles.isEmpty(),
                    isLoading = false,
                    roundNumber = nextRound
                )

                startTimer()

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {
                _uiState.value = ImagePuzzleUiState(
                    selectedLevel = level,
                    isLoading = false,
                    roundNumber = nextRound,
                    errorMessage = "Unable to start the game."
                )
            }
        }
    }

    // Start timing after all questions are ready.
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

    // Check the first answer and award at most one point.
    fun submitAnswer(answer: Int) {

        val state = _uiState.value
        val puzzle = state.selectedPuzzle ?: return

        if (
            state.isLoading ||
            state.answerSubmitted ||
            state.isComplete
        ) return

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

    // Move forward or finish the selected level.
    fun nextPuzzle() {

        val state = _uiState.value

        if (
            !state.answerSubmitted ||
            state.isComplete ||
            state.isLoading
        ) return

        val nextIndex = state.questionNumber

        if (nextIndex >= puzzles.size) {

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

    // Replay the current difficulty from Question 1.
    fun restartRound() {
        _uiState.value.selectedLevel?.let { level ->
            startLevel(level)
        }
    }

    // Return to difficulty selection.
    fun changeLevel() {

        loadingJob?.cancel()
        timerJob?.cancel()

        puzzles = emptyList()

        _uiState.value = ImagePuzzleUiState(
            roundNumber = _uiState.value.roundNumber + 1
        )
    }
}
