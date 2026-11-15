
package com.example.marioneduapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository

/**
 * Creates the ViewModel used by Maths Adventure gameplay.
 *
 * Dependency injection:
 * - PuzzleSessionRepository creates game questions.
 * - GameResultRepository stores completed games in Room.
 * - username identifies the player for saved results.
 */
class ImagePuzzleViewModelFactory(
    private val repository: PuzzleSessionRepository,
    private val gameResultRepository: GameResultRepository,
    private val username: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        // Ensure this factory is being used for the correct ViewModel.
        if (modelClass.isAssignableFrom(ImagePuzzleViewModel::class.java)) {

            return ImagePuzzleViewModel(
                repository = repository,
                gameResultRepository = gameResultRepository,
                username = username
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
