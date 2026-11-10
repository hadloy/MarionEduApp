package com.example.marioneduapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marioneduapp.data.model.AdditionProblem
import com.example.marioneduapp.data.repository.MathsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Manages the questions and loading state for the Game screen
class GameViewModel(
    private val repository: MathsRepository
) : ViewModel() {

    // Internal list of questions retrieved from the API
    private val _questions =
        MutableStateFlow<List<AdditionProblem>>(emptyList())

    // Read-only list accessible by the UI
    val questions: StateFlow<List<AdditionProblem>> = _questions

    // Indicates whether the API request is in progress
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // Stores an error message when the request fails
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    // Requests five addition questions from the Repository
    fun loadQuestions(level: Int = 8) {

        // Avoid starting another request while one is running
        if (_isLoading.value) return

        // Launch a coroutine tied to the ViewModel lifecycle
        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            // Remove any previous questions
            _questions.value = emptyList()

            try {
                // Ask the Repository to retrieve maths problems
                val response = repository.getMathsProblems(
                    operation = "addition",
                    level = level,
                    count = 5
                )

                // Store the returned problems in our state
                _questions.value = response.problems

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
