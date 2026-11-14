package com.example.marioneduapp.viewModel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.repository.PuzzleSessionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Information displayed by GameScreen.
data class ImagePuzzleUiState(
    val selectedPuzzle: Puzzle? = null,
    val questionNumber: Int = 0,
    val totalQuestions: Int = 0,
    val score: Int = 0,
    val feedback: String? = null,
    val answerSubmitted: Boolean = false,
    val isComplete: Boolean = false,
    val elapsedSeconds: Long = 0,
    val roundNumber: Int = 0
)

class ImagePuzzleViewModel(
    private val repository: PuzzleSessionRepository
) : ViewModel() {

    // Generate one mixed session for Level 1.
    private var puzzles = repository.createSession(level = 1)

    private val _uiState = MutableStateFlow(
        createInitialState()
    )

    val uiState = _uiState.asStateFlow()

    // Record when the current round starts.
    private var startTime = SystemClock.elapsedRealtime()

    private var timerJob: Job? = null

    init {
        startTimer()
    }

    private fun createInitialState(
        roundNumber: Int = 0
    ): ImagePuzzleUiState {
        return ImagePuzzleUiState(
            selectedPuzzle = puzzles.firstOrNull(),
            questionNumber = if (puzzles.isEmpty()) 0 else 1,
            totalQuestions = puzzles.size,
            isComplete = puzzles.isEmpty(),
            roundNumber = roundNumber
        )
    }

    private fun startTimer() {

        timerJob?.cancel()
        startTime = SystemClock.elapsedRealtime()

        if (_uiState.value.isComplete) return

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

    // Evaluate a child's first submitted answer.
    fun submitAnswer(answer: Int) {
        val state = _uiState.value
        val puzzle = state.selectedPuzzle ?: return

        // Each question can earn at most one point.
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

    // Continue to the next puzzle or finish.
    fun nextPuzzle() {
        val state = _uiState.value

        if (!state.answerSubmitted || state.isComplete) return

        // Question numbers start at 1, list indexes at 0.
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

    // Generate another shuffled session.
    fun restartRound() {

        puzzles = repository.createSession(level = 1)

        _uiState.value = createInitialState(
            roundNumber = _uiState.value.roundNumber + 1
        )

        startTimer()
    }
}
