package com.example.marioneduapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.marioneduapp.data.repository.PuzzleAssetRepository

class ImagePuzzleViewModelFactory(
    private val repository: PuzzleAssetRepository,
    private val initialImagePath: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                ImagePuzzleViewModel::class.java
            )
        ) {
            return ImagePuzzleViewModel(
                repository = repository,
                initialImagePath = initialImagePath
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}
