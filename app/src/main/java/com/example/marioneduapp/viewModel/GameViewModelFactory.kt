package com.example.marioneduapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.marioneduapp.data.repository.MathsRepository

// Factory responsible for creating the GameViewModel
// with its required MathsRepository dependency.
class GameViewModelFactory(
    private val repository: MathsRepository
) : ViewModelProvider.Factory {

    // Creates the requested ViewModel instance
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        // Check that the requested class is GameViewModel
        require(modelClass.isAssignableFrom(GameViewModel::class.java)) {
            "Unknown ViewModel class"
        }

        // Supply the Repository to the GameViewModel constructor
        @Suppress("UNCHECKED_CAST")
        return GameViewModel(repository) as T
    }
}
