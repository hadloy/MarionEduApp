package com.example.marioneduapp.data.repository

import com.example.marioneduapp.data.model.MathsQuestion
import com.example.marioneduapp.data.remote.MathsApiService

// Retrieves maths problems and converts them into a common format
class MathsRepository(
    private val apiService: MathsApiService
) {

    // Requests questions for the selected operation and level
    suspend fun getMathsProblems(
        operation: String,
        level: Int,
        count: Int = 5
    ): List<MathsQuestion> {

        // Retrieve the API response using Retrofit
        val response = apiService.getMathsProblems(
            operation = operation,
            level = level,
            count = count
        )

        // Convert every API problem into our game question model
        return response.problems.map { problem ->

            when (response.op) {

                "addition" -> MathsQuestion(
                    id = problem.id,
                    operation = "addition",
                    firstNumber = requireNotNull(problem.addend1),
                    secondNumber = requireNotNull(problem.addend2),
                    correctAnswer = requireNotNull(problem.sum)
                )

                "subtraction" -> MathsQuestion(
                    id = problem.id,
                    operation = "subtraction",
                    firstNumber = requireNotNull(problem.minuend),
                    secondNumber = requireNotNull(problem.subtrahend),
                    correctAnswer = requireNotNull(problem.difference)
                )

                "multiplication" -> MathsQuestion(
                    id = problem.id,
                    operation = "multiplication",
                    firstNumber = requireNotNull(problem.factor1),
                    secondNumber = requireNotNull(problem.factor2),
                    correctAnswer = requireNotNull(problem.product)
                )

                "division" -> MathsQuestion(
                    id = problem.id,
                    operation = "division",
                    firstNumber = requireNotNull(problem.dividend),
                    secondNumber = requireNotNull(problem.divisor),
                    correctAnswer = requireNotNull(problem.quotient),
                    remainder = requireNotNull(problem.remainder)
                )

                else -> error("Unsupported operation: ${response.op}")
            }
        }
    }
}
