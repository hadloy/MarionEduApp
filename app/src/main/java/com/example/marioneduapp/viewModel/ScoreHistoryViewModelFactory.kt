package com.example.marioneduapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.marioneduapp.data.repository.GameResultRepository

/**
 * Creates ScoreHistoryViewModel using constructor
 * dependency injection.
 *
 * The repository is provided from outside the ViewModel
 * so our database access stays separate from the UI.
 */
class ScoreHistoryViewModelFactory(
    private val repository: GameResultRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        // Only create a ScoreHistoryViewModel.
        if (
            modelClass.isAssignableFrom(
                ScoreHistoryViewModel::class.java
            )
        ) {
            return ScoreHistoryViewModel(
                repository = repository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
