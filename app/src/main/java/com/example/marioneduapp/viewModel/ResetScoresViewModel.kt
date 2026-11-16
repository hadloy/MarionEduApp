package com.example.marioneduapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope

import com.example.marioneduapp.data.repository.GameResultRepository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state for deleting saved scores.
 *
 * The Settings screen observes this state to show:
 * - Whether deletion is in progress.
 * - Whether deletion succeeded.
 * - Whether an error occurred.
 */
data class ResetScoresUiState(
    val isDeleting: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

/**
 * Handles deletion of saved game results.
 *
 * The ViewModel uses GameResultRepository rather than
 * accessing Room directly from the Settings screen.
 *
 * Appearance and audio preferences are not modified.
 */
class ResetScoresViewModel(
    private val repository: GameResultRepository
) : ViewModel() {

    // Private state can only be changed by this ViewModel.
    private val _uiState = MutableStateFlow(
        ResetScoresUiState()
    )

    // Public read-only state for Jetpack Compose.
    val uiState = _uiState.asStateFlow()

    /**
     * Delete every saved score after user confirmation.
     *
     * Settings must show a confirmation dialog BEFORE
     * calling this function.
     */
    fun deleteAllScores() {

        // Avoid starting two deletions simultaneously.
        if (_uiState.value.isDeleting) return

        _uiState.value = ResetScoresUiState(
            isDeleting = true
        )

        // Room suspend functions are called from a coroutine.
        viewModelScope.launch {

            try {

                // Delete saved records using our Repository.
                repository.deleteAllResults()

                // Display confirmation only after deletion succeeds.
                _uiState.value = ResetScoresUiState(
                    message = "Saved scores deleted."
                )

            } catch (exception: CancellationException) {

                // Preserve normal coroutine cancellation.
                throw exception

            } catch (exception: Exception) {

                // Keep errors visible instead of claiming success.
                _uiState.value = ResetScoresUiState(
                    error = "Unable to delete saved scores."
                )
            }
        }
    }
}

/**
 * Creates ResetScoresViewModel with its repository.
 *
 * This follows the same constructor dependency injection
 * pattern used by the other Maths Adventure ViewModels.
 */
class ResetScoresViewModelFactory(
    private val repository: GameResultRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                ResetScoresViewModel::class.java
            )
        ) {
            return ResetScoresViewModel(
                repository = repository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel: ${modelClass.name}"
        )
    }
}
