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
    val answerText: String = "",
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

    private val _uiState = MutableStateFlow(
        ImagePuzzleUiState()
    )

    val uiState = _uiState.asStateFlow()

    private var startTime = 0L
    private var timerJob: Job? = null
    private var loadingJob: Job? = null

    // Select difficulty and prepare a new session.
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
                val newPuzzles = repository.createSession(level)

                puzzles = newPuzzles

                _uiState.value = ImagePuzzleUiState(
                    selectedLevel = level,
                    selectedPuzzle = puzzles.firstOrNull(),
                    questionNumber = if (puzzles.isEmpty()) 0 else 1,
                    totalQuestions = puzzles.size,
                    isComplete = puzzles.isEmpty(),
                    roundNumber = nextRound
                )

                startTimer()

            } catch (exception: CancellationException) {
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

    // This is the single source of truth for typed answers.
    fun updateAnswer(value: String) {
        val state = _uiState.value

        if (
            state.isLoading ||
            state.isComplete ||
            state.answerSubmitted ||
            state.selectedPuzzle == null
        ) return

        // Accept up to 8 digits, optionally preceded by minus.
        if (
            value.length <= 9 &&
            value.matches(Regex("""-?\d*"""))
        ) {
            _uiState.value = state.copy(
                answerText = value
            )
        }
    }

    // Submit the answer currently stored in the ViewModel.
    fun submitCurrentAnswer() {
        val answer = _uiState.value.answerText.toIntOrNull()
            ?: return

        submitAnswer(answer)
    }

    // Check the answer and award at most one point.
    fun submitAnswer(answer: Int) {
        val state = _uiState.value
        val puzzle = state.selectedPuzzle ?: return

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

    // Advance to the next question.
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
                elapsedSeconds = finalSeconds,
                answerText = ""
            )

        } else {
            _uiState.value = state.copy(
                selectedPuzzle = puzzles[nextIndex],
                questionNumber = nextIndex + 1,
                answerText = "",
                feedback = null,
                answerSubmitted = false
            )
        }
    }

    fun restartRound() {
        _uiState.value.selectedLevel?.let { level ->
            startLevel(level)
        }
    }

    fun changeLevel() {
        loadingJob?.cancel()
        timerJob?.cancel()

        puzzles = emptyList()

        _uiState.value = ImagePuzzleUiState(
            roundNumber = _uiState.value.roundNumber + 1
        )
    }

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
