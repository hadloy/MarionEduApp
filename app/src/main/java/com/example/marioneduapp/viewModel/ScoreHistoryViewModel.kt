package com.example.marioneduapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.database.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel for the Score History screen.
 *
 * Responsibilities:
 * - Observe completed game records from Room.
 * - Expose them to Jetpack Compose.
 *
 * Room automatically emits updated data when a record
 * is inserted or deleted.
 *
 * The ViewModel does not need to manually refresh results.
 */
class ScoreHistoryViewModel(
    private val repository: GameResultRepository
) : ViewModel() {

    /**
     * Convert Room's Flow into a StateFlow.
     *
     * StateFlow gives the UI the latest available list
     * and keeps it observable during recomposition.
     *
     * WhileSubscribed prevents unnecessary collection
     * when the screen is not being observed.
     */
    val results: StateFlow<List<User>> =
        repository.getResults()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )
}
