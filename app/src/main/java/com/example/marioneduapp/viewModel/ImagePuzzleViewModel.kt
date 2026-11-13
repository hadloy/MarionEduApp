
package com.example.marioneduapp.viewModel

import androidx.lifecycle.ViewModel
import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ImagePuzzleUiState(
    val selectedPuzzle: Puzzle? = null,
    val questionNumber: Int = 0,
    val totalQuestions: Int = 0,
    val score: Int = 0,
    val feedback: String? = null,
    val answerSubmitted: Boolean = false,
    val isComplete: Boolean = false
)

class ImagePuzzleViewModel(
    private val repository: PuzzleAssetRepository,
    initialImagePath: String
) : ViewModel() {

    // Load all three Level 1 puzzles and shuffle their order.
    private var puzzles = repository
        .getPuzzlesForLevel(1)
        .shuffled()

    // Start with the requested image, when available.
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

    private fun createInitialState(): ImagePuzzleUiState {
        return ImagePuzzleUiState(
            selectedPuzzle = puzzles.firstOrNull(),
            questionNumber = if (puzzles.isEmpty()) 0 else 1,
            totalQuestions = puzzles.size,
            isComplete = puzzles.isEmpty()
        )
    }

    // Accept only the first answer for each question.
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

    // Advance after an answer has been submitted.
    fun nextPuzzle() {
        val state = _uiState.value

        if (!state.answerSubmitted || state.isComplete) return

        val nextIndex = state.questionNumber

        if (nextIndex >= puzzles.size) {
            _uiState.value = state.copy(
                selectedPuzzle = null,
                isComplete = true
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

    // Start a fresh round with a new random order.
    fun restartRound() {
        puzzles = repository.getPuzzlesForLevel(1).shuffled()
        _uiState.value = createInitialState()
    }
}
