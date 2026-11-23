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

    // Define consistent difficulty ranges for every calculation.
    private fun basicRange(level: Int): IntRange = when (level) {
        1 -> 1..10
        2 -> 12..30
        3 -> 30..80
        else -> error("Invalid level")
    }

    private fun factorRange(level: Int): IntRange = when (level) {
        1 -> 2..5
        2 -> 5..10
        3 -> 8..15
        else -> error("Invalid level")
    }

    private fun divisionRange(level: Int): IntRange = when (level) {
        1 -> 2..5
        2 -> 4..10
        3 -> 7..15
        else -> error("Invalid level")
    }

    suspend fun createSession(level: Int): List<Puzzle> {

        // Accept only the three supported difficulties.
        require(level in 1..3) {
            "Level must be 1, 2 or 3"
        }

        // Select three image questions for this difficulty.
        val imagePuzzles = imageRepository
            .getPuzzlesForLevel(level)
            .shuffled()
            .take(3)

        // Do not start an incomplete ten-question round.
        require(imagePuzzles.size == 3) {
            "Level $level needs three image puzzles"
        }

        // Generate different number pyramids where possible.
        val pyramidPuzzles = mutableListOf<Puzzle>()
        val usedPyramids = mutableSetOf<String>()

        repeat(3) { index ->
            var pyramid = pyramidGenerator.generate(level)
            var attempts = 0

            // Avoid repeating the same pyramid in one round.
            while (
                "${pyramid.bottomRow}:${pyramid.missingIndex}" in
                usedPyramids &&
                attempts < 20
            ) {
                pyramid = pyramidGenerator.generate(level)
                attempts++
            }


            val signature =
                "${pyramid.bottomRow}:${pyramid.missingIndex}"

            usedPyramids.add(signature)

            pyramidPuzzles.add(
                Puzzle(
                    id = "pyramid_${level}_${index + 1}",
                    level = level,
                    type = PuzzleType.PYRAMID,
                    instruction = "Find the missing number",
                    correctAnswer = pyramid.correctAnswer,
                    pyramid = pyramid
                )
            )
        }

        // Include one calculation for each operation.
        val operations = listOf(
            "addition",
            "subtraction",
            "multiplication",
            "division"
        )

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

        // Randomise all ten questions before gameplay starts.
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

        // Retain the API's existing difficulty parameters.
        val apiLevel = when (operation) {
            "addition", "subtraction", "multiplication" -> {
                when (level) {
                    1 -> 3
                    2 -> 8
                    else -> 15
                }
            }

            "division" -> {
                when (level) {
                    1 -> 2
                    2 -> 4
                    else -> 6
                }
            }

            else -> error("Unsupported operation")
        }

        val apiQuestion = try {

            // Shuffle API results before choosing a suitable one.
            mathsRepository.getMathsProblems(
                operation = operation,
                level = apiLevel,
                count = 5
            )
                .shuffled()
                .firstOrNull { question ->
                    isSuitableForLevel(
                        question = question,
                        operation = operation,
                        level = level
                    )
                }

        } catch (exception: CancellationException) {
            // Preserve cancellation of the active coroutine.
            throw exception

        } catch (exception: Exception) {
            // Use local questions if the network is unavailable.
            null
        }

        // Apply identical difficulty requirements to local fallback.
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
        val answer = question.correctAnswer

        val basic = basicRange(level)
        val factors = factorRange(level)
        val division = divisionRange(level)

        // Reject mathematically invalid or overly easy questions.
        return when (operation) {

            "addition" ->
                a in basic &&
                        b in basic &&
                        answer == a + b

            "subtraction" ->
                b in basic &&
                        answer in basic &&
                        a == b + answer

            "multiplication" ->
                a in factors &&
                        b in factors &&
                        answer == a * b

            "division" ->
                b in division &&
                        answer in division &&
                        question.remainder == 0 &&
                        a == b * answer

            else -> false
        }
    }

    private fun createFallbackQuestion(
        operation: String,
        level: Int
    ): MathsQuestion {

        val basic = basicRange(level)
        val factors = factorRange(level)
        val division = divisionRange(level)

        // Generate a new valid question without using the internet.
        return when (operation) {

            "addition" -> {
                val a = basic.random()
                val b = basic.random()

                MathsQuestion(
                    id = "fallback_add_${a}_$b",
                    operation = operation,
                    firstNumber = a,
                    secondNumber = b,
                    correctAnswer = a + b
                )
            }

            "subtraction" -> {
                val answer = basic.random()
                val b = basic.random()

                MathsQuestion(
                    id = "fallback_sub_${answer}_$b",
                    operation = operation,
                    firstNumber = answer + b,
                    secondNumber = b,
                    correctAnswer = answer
                )
            }

            "multiplication" -> {
                val a = factors.random()
                val b = factors.random()

                MathsQuestion(
                    id = "fallback_mul_${a}_$b",
                    operation = operation,
                    firstNumber = a,
                    secondNumber = b,
                    correctAnswer = a * b
                )
            }

            "division" -> {
                val answer = division.random()
                val divisor = division.random()

                MathsQuestion(
                    id = "fallback_div_${answer}_$divisor",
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
