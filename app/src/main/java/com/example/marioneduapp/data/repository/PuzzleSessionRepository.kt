package com.example.marioneduapp.data.repository

import com.example.marioneduapp.data.model.MathsQuestion
import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.model.PuzzleType

class PuzzleSessionRepository(
    private val imageRepository: PuzzleAssetRepository,
    private val pyramidGenerator: NumberPyramidGenerator,
    private val mathsRepository: MathsRepository
) {

    // Retrofit requests require a suspend function.
    suspend fun createSession(level: Int): List<Puzzle> {

        require(level in 1..3) {
            "Level must be 1, 2 or 3"
        }

        // 1. Load the three image puzzles.
        val imagePuzzles = imageRepository
            .getPuzzlesForLevel(level)
            .shuffled()
            .take(3)

        // 2. Generate three interactive pyramids.
        val pyramidPuzzles = (1..3).map { number ->

            val pyramid = pyramidGenerator.generate(level)

            Puzzle(
                id = "pyramid_${level}_$number",
                level = level,
                type = PuzzleType.PYRAMID,
                instruction = "Find the missing number",
                correctAnswer = pyramid.correctAnswer,
                pyramid = pyramid
            )
        }

        // 3. Generate four calculation puzzles.
        val operations = listOf(
            "addition",
            "subtraction",
            "multiplication",
            "division"
        )

        val calculationPuzzles = operations.mapIndexed {
                index, operation ->

            // These API levels match our earlier tests.
            val apiLevel = when (operation) {
                "addition" -> 8
                "subtraction" -> 8
                "multiplication" -> 15
                "division" -> 4
                else -> 8
            }

            // Request several division problems so we can
            // find one without a remainder.
            val requestedCount = if (
                operation == "division"
            ) 10 else 1

            // If the API fails, generate locally instead.
            val apiQuestion = try {

                mathsRepository.getMathsProblems(
                    operation = operation,
                    level = apiLevel,
                    count = requestedCount
                ).firstOrNull { question ->

                    operation != "division" ||
                            question.remainder == 0
                }

            } catch (exception: Exception) {

                // Propagate cancellation instead of
                // treating it like an API failure.
                if (exception is
                            kotlinx.coroutines.CancellationException
                ) {
                    throw exception
                }

                null
            }

            val question = apiQuestion
                ?: createFallbackQuestion(
                    operation = operation,
                    level = level
                )

            Puzzle(
                id = "calculation_${level}_$index",
                level = level,
                type = PuzzleType.CALCULATION,
                instruction = "Solve the calculation",
                correctAnswer = question.correctAnswer,
                calculation = question
            )
        }

        // 4. Combine and shuffle all ten questions.
        return (
                imagePuzzles +
                        pyramidPuzzles +
                        calculationPuzzles
                ).shuffled()
    }

    // Offline fallback if the API cannot provide a question.
    private fun createFallbackQuestion(
        operation: String,
        level: Int
    ): MathsQuestion {

        val range = when (level) {
            1 -> 1..10
            2 -> 5..20
            3 -> 10..50
            else -> 1..10
        }

        val a = range.random()
        val b = range.random()

        return when (operation) {

            "addition" -> MathsQuestion(
                id = "fallback_add",
                operation = operation,
                firstNumber = a,
                secondNumber = b,
                correctAnswer = a + b
            )

            "subtraction" -> MathsQuestion(
                id = "fallback_sub",
                operation = operation,
                firstNumber = a + b,
                secondNumber = b,
                correctAnswer = a
            )

            "multiplication" -> MathsQuestion(
                id = "fallback_mul",
                operation = operation,
                firstNumber = a,
                secondNumber = b,
                correctAnswer = a * b
            )

            "division" -> MathsQuestion(
                id = "fallback_div",
                operation = operation,
                firstNumber = a * b,
                secondNumber = b,
                correctAnswer = a,
                remainder = 0
            )

            else -> error("Unsupported operation")
        }
    }
}
