package com.example.marioneduapp.viewModel

import androidx.lifecycle.ViewModel
import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// All information needed by the image puzzle screen.
data class ImagePuzzleUiState(
    val selectedPuzzle: Puzzle? = null,
    val feedback: String? = null
)

class ImagePuzzleViewModel(
    private val repository: PuzzleAssetRepository,
    initialImagePath: String
) : ViewModel() {

    // Load the available image puzzles for Level 1.
    private val puzzles = repository.getPuzzlesForLevel(1)

    // Choose the initial puzzle.
    private val initialPuzzle = puzzles.firstOrNull {
        it.imageName == initialImagePath
    } ?: puzzles.firstOrNull()

    // Mutable state is private to the ViewModel.
    private val _uiState = MutableStateFlow(
        ImagePuzzleUiState(selectedPuzzle = initialPuzzle)
    )

    // The screen can observe this state but cannot modify it.
    val uiState = _uiState.asStateFlow()

    // Check the answer submitted by the child.
    fun submitAnswer(answer: Int) {

        val puzzle = _uiState.value.selectedPuzzle ?: return

        val message = if (answer == puzzle.correctAnswer) {
            "Correct! Well done."
        } else {
            "Not quite. Try again."
        }

        _uiState.value = _uiState.value.copy(
            feedback = message
        )
    }

    // Select a different image puzzle and clear feedback.
    fun nextPuzzle() {

        val currentPuzzle = _uiState.value.selectedPuzzle

        val otherPuzzles = puzzles.filter {
            it.id != currentPuzzle?.id
        }

        val next = otherPuzzles.randomOrNull()
            ?: puzzles.randomOrNull()

        _uiState.value = ImagePuzzleUiState(
            selectedPuzzle = next,
            feedback = null
        )
    }
}
