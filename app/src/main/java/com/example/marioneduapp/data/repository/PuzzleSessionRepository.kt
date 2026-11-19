
package com.example.marioneduapp.data.repository

import com.example.marioneduapp.data.model.MathsQuestion
import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.model.PuzzleType
import kotlinx.coroutines.CancellationException

class PuzzleSessionRepository(
    private val imageRepository: PuzzleAssetRepository,
    private val pyramidGenerator: NumberPyramidGenerator,
    private val mathsRepository: MathsRepository
) {

    suspend fun createSession(level: Int): List<Puzzle> {

        require(level in 1..3) {
            "Level must be 1, 2 or 3"
        }

        // Load three image puzzles from the selected level.
        val imagePuzzles = imageRepository
            .getPuzzlesForLevel(level)
            .shuffled()
            .take(3)

        // Generate three level-specific number pyramids.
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

        val operations = listOf(
            "addition",
            "subtraction",
            "multiplication",
            "division"
        )

        // Generate one question for each operation.
        val calculationPuzzles = operations.mapIndexed {
                index, operation ->

            val question = getLevelQuestion(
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

        // Shuffle all ten questions for the round.
        return (
                imagePuzzles +
                        pyramidPuzzles +
                        calculationPuzzles
                ).shuffled()
    }

    private suspend fun getLevelQuestion(
        operation: String,
        level: Int
    ): MathsQuestion {

        // Request different API difficulty levels.
        val apiLevel = when (operation) {
            "addition", "subtraction" -> when (level) {
                1 -> 3
                2 -> 8
                else -> 15
            }

            "multiplication" -> when (level) {
                1 -> 3
                2 -> 8
                else -> 15
            }

            "division" -> when (level) {
                1 -> 2
                2 -> 4
                else -> 6
            }

            else -> error("Unsupported operation")
        }

        val apiQuestion = try {

            mathsRepository.getMathsProblems(
                operation = operation,
                level = apiLevel,
                count = 5
            ).firstOrNull { question ->

                isSuitableForLevel(
                    question = question,
                    operation = operation,
                    level = level
                )
            }

        } catch (exception: CancellationException) {
            throw exception

        } catch (exception: Exception) {
            null
        }

        // Use a local question if the API result is unsuitable.
        return apiQuestion ?: createFallbackQuestion(
            operation = operation,
            level = level
        )
    }

    private fun isSuitableForLevel(
        question: MathsQuestion,
        operation: String,
        level: Int
    ): Boolean {

        val a = question.firstNumber
        val b = question.secondNumber

        // Number ranges define the mathematical difficulty.
        val basicRange = when (level) {
            1 -> 1..10
            2 -> 5..20
            else -> 20..60
        }

        val factorRange = when (level) {
            1 -> 1..5
            2 -> 3..10
            else -> 6..15
        }

        val divisionRange = when (level) {
            1 -> 1..5
            2 -> 2..10
            else -> 6..15
        }

        return when (operation) {

            "addition" -> {
                a in basicRange &&
                        b in basicRange &&
                        question.correctAnswer == a + b
            }

            "subtraction" -> {
                b in basicRange &&
                        question.correctAnswer in basicRange &&
                        a == b + question.correctAnswer
            }

            "multiplication" -> {
                a in factorRange &&
                        b in factorRange &&
                        question.correctAnswer == a * b
            }

            "division" -> {
                b in divisionRange &&
                        question.correctAnswer in divisionRange &&
                        question.remainder == 0 &&
                        a == b * question.correctAnswer
            }

            else -> false
        }
    }

    private fun createFallbackQuestion(
        operation: String,
        level: Int
    ): MathsQuestion {

        val basicRange = when (level) {
            1 -> 1..10
            2 -> 5..20
            else -> 20..60
        }

        val factorRange = when (level) {
            1 -> 1..5
            2 -> 3..10
            else -> 6..15
        }

        val divisionRange = when (level) {
            1 -> 1..5
            2 -> 2..10
            else -> 6..15
        }

        return when (operation) {

            "addition" -> {
                val a = basicRange.random()
                val b = basicRange.random()

                MathsQuestion(
                    id = "fallback_add",
                    operation = operation,
                    firstNumber = a,
                    secondNumber = b,
                    correctAnswer = a + b
                )
            }

            "subtraction" -> {
                val answer = basicRange.random()
                val b = basicRange.random()

                MathsQuestion(
                    id = "fallback_sub",
                    operation = operation,
                    firstNumber = answer + b,
                    secondNumber = b,
                    correctAnswer = answer
                )
            }

            "multiplication" -> {
                val a = factorRange.random()
                val b = factorRange.random()

                MathsQuestion(
                    id = "fallback_mul",
                    operation = operation,
                    firstNumber = a,
                    secondNumber = b,
                    correctAnswer = a * b
                )
            }

            "division" -> {
                val answer = divisionRange.random()
                val divisor = divisionRange.random()

                MathsQuestion(
                    id = "fallback_div",
                    operation = operation,
                    firstNumber = answer * divisor,
                    secondNumber = divisor,
                    correctAnswer = answer,
                    remainder = 0
                )
            }

            else -> error("Unsupported operation")
        }
    }
}
