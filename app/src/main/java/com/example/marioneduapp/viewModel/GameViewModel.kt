package com.example.marioneduapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marioneduapp.data.repository.MathsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.marioneduapp.data.model.MathsQuestion

// Manages the questions and loading state for the Game screen
class GameViewModel(
    private val repository: MathsRepository
) : ViewModel() {

    // Internal list of questions retrieved from the API

    // Stores maths questions in the common game format
    private val _questions =
        MutableStateFlow<List<MathsQuestion>>(emptyList())

    // Exposes the questions as read-only state
    val questions: StateFlow<List<MathsQuestion>> = _questions

    // Indicates whether the API request is in progress
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // Stores an error message when the request fails
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

// Loads questions for the selected operation and difficulty
    fun loadQuestions(
        operation: String = "addition",
        level: Int = 8
    ) {

        // Avoid starting another request while one is running
        if (_isLoading.value) return

        // Launch a coroutine tied to the ViewModel lifecycle
        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            // Remove any previous questions
            _questions.value = emptyList()

            try {

// Retrieve questions already converted by the Repository
                val mathsQuestions = repository.getMathsProblems(
                    operation = operation,
                    level = level,
                    count = 5
                )

// Store the converted questions in StateFlow
                _questions.value = mathsQuestions


            } catch (e: CancellationException) {
                // Preserve coroutine cancellation
                throw e

            } catch (e: Exception) {
                // Save an error message for the UI
                _errorMessage.value =
                    e.message ?: "Unable to load maths questions"

            } finally {
                // The request is no longer loading
                _isLoading.value = false
            }
        }
    }
}
