
package com.example.marioneduapp

import com.example.marioneduapp.data.model.MathsQuestion
import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.model.PuzzleType
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.data.repository.NumberPyramidGenerator
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository

import kotlinx.coroutines.runBlocking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

import org.mockito.Mockito

class PuzzleSessionRepositoryTest {

    private lateinit var imageRepository: PuzzleAssetRepository
    private lateinit var mathsRepository: MathsRepository
    private lateinit var sessionRepository: PuzzleSessionRepository

    // The four required calculation operations.
    private val operations = listOf(
        "addition",
        "subtraction",
        "multiplication",
        "division"
    )

    // Match the current production difficulty ranges.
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

    @Before
    fun setUp() = runBlocking {

        // Mock image assets and the external maths API.
        imageRepository = Mockito.mock(
            PuzzleAssetRepository::class.java
        )

        mathsRepository = Mockito.mock(
            MathsRepository::class.java
        )

        for (level in 1..3) {

            // Supply three sample image puzzles per difficulty.
            val imagePuzzles = (1..3).map { number ->
                Puzzle(
                    id = "image_${level}_$number",
                    level = level,
                    type = PuzzleType.IMAGE,
                    instruction = "Find the missing number",
                    correctAnswer = level * 10 + number,
                    imageName = "$level/test_$number.png"
                )
            }

            Mockito.`when`(
                imageRepository.getPuzzlesForLevel(level)
            ).thenReturn(imagePuzzles)

            // Return empty API results to exercise local fallback.
            for (operation in operations) {

                val apiLevel = when {
                    operation == "division" -> when (level) {
                        1 -> 2
                        2 -> 4
                        else -> 6
                    }

                    else -> when (level) {
                        1 -> 3
                        2 -> 8
                        else -> 15
                    }
                }

                Mockito.`when`(
                    mathsRepository.getMathsProblems(
                        operation = operation,
                        level = apiLevel,
                        count = 5
                    )
                ).thenReturn(emptyList<MathsQuestion>())
            }
        }

        // Test the real session and pyramid generators.
        sessionRepository = PuzzleSessionRepository(
            imageRepository = imageRepository,
            pyramidGenerator = NumberPyramidGenerator(),
            mathsRepository = mathsRepository
        )
    }

    @Test
    fun everyLevel_containsTenQuestions() = runBlocking {

        // Every game must contain exactly ten questions.
        for (level in 1..3) {

            val session = sessionRepository.createSession(level)

            assertEquals(
                "Incorrect question count for level $level",
                10,
                session.size
            )

            // Every question must belong to the chosen level.
            assertTrue(
                session.all { it.level == level }
            )
        }
    }

    @Test
    fun everyLevel_containsCorrectPuzzleTypes() = runBlocking {

        // Check three images, three pyramids and four calculations.
        for (level in 1..3) {

            val session = sessionRepository.createSession(level)

            assertEquals(
                3,
                session.count { it.type == PuzzleType.IMAGE }
            )

            assertEquals(
                3,
                session.count { it.type == PuzzleType.PYRAMID }
            )

            assertEquals(
                4,
                session.count { it.type == PuzzleType.CALCULATION }
            )
        }
    }

    @Test
    fun everySession_containsAllFourOperations() = runBlocking {

        // Each operation must appear once per session.
        for (level in 1..3) {

            val session = sessionRepository.createSession(level)

            val actualOperations = session
                .mapNotNull { it.calculation?.operation }

            assertEquals(
                operations.toSet(),
                actualOperations.toSet()
            )

            assertEquals(
                4,
                actualOperations.size
            )
        }
    }

    @Test
    fun generatedQuestions_areMathematicallyCorrect() = runBlocking {

        // Repeat generation to test many random values.
        for (level in 1..3) {
            repeat(20) {

                val session = sessionRepository.createSession(level)

                session.forEach { puzzle ->

                    // Validate calculation answers.
                    puzzle.calculation?.let { question ->

                        val a = question.firstNumber
                        val b = question.secondNumber

                        val expectedAnswer = when (question.operation) {

                            "addition" -> a + b

                            "subtraction" -> a - b

                            "multiplication" -> a * b

                            "division" -> {
                                assertFalse(b == 0)
                                assertEquals(0, a % b)
                                assertEquals(0, question.remainder)
                                a / b
                            }

                            else -> error("Unknown operation")
                        }

                        assertEquals(
                            expectedAnswer,
                            question.correctAnswer
                        )

                        assertEquals(
                            expectedAnswer,
                            puzzle.correctAnswer
                        )
                    }

                    // Validate number pyramid relationships.
                    puzzle.pyramid?.let { pyramid ->

                        val a = pyramid.bottomRow[0]
                        val b = pyramid.bottomRow[1]
                        val c = pyramid.bottomRow[2]

                        assertEquals(
                            a + b,
                            pyramid.middleRow[0]
                        )

                        assertEquals(
                            b + c,
                            pyramid.middleRow[1]
                        )

                        assertEquals(
                            pyramid.middleRow.sum(),
                            pyramid.topNumber
                        )

                        assertEquals(
                            pyramid.middleRow[pyramid.missingIndex],
                            pyramid.correctAnswer
                        )

                        assertEquals(
                            pyramid.correctAnswer,
                            puzzle.correctAnswer
                        )
                    }
                }
            }
        }
    }

    @Test
    fun questionOrder_changesBetweenRounds() = runBlocking {

        // Generate several sessions to verify shuffling.
        val orders = mutableSetOf<List<String>>()

        repeat(15) {

            val session = sessionRepository.createSession(2)

            orders.add(
                session.map { it.id }
            )
        }

        // Different rounds should produce different ordering.
        assertTrue(
            "Question order should vary between rounds.",
            orders.size > 1
        )
    }

    @Test
    fun everyLevel_followsCurrentDifficultyRanges() = runBlocking {

        // Test all three levels against their configured ranges.
        for (level in 1..3) {

            repeat(30) { round ->

                val session = sessionRepository.createSession(level)

                val calculations = session.mapNotNull {
                    it.calculation
                }

                assertEquals(4, calculations.size)

                val basic = basicRange(level)
                val factors = factorRange(level)
                val division = divisionRange(level)

                calculations.forEach { question ->

                    val a = question.firstNumber
                    val b = question.secondNumber
                    val answer = question.correctAnswer

                    // Include generated values in failure messages.
                    val details =
                        "Level $level, round ${round + 1}: " +
                                "${question.operation}, " +
                                "a=$a, b=$b, answer=$answer"

                    when (question.operation) {

                        "addition" -> {

                            assertTrue(
                                "$details: first number outside $basic",
                                a in basic
                            )

                            assertTrue(
                                "$details: second number outside $basic",
                                b in basic
                            )

                            assertEquals(
                                "$details: incorrect addition",
                                a + b,
                                answer
                            )
                        }

                        "subtraction" -> {

                            assertTrue(
                                "$details: subtrahend outside $basic",
                                b in basic
                            )

                            assertTrue(
                                "$details: answer outside $basic",
                                answer in basic
                            )

                            assertEquals(
                                "$details: incorrect subtraction",
                                b + answer,
                                a
                            )
                        }

                        "multiplication" -> {

                            assertTrue(
                                "$details: first factor outside $factors",
                                a in factors
                            )

                            assertTrue(
                                "$details: second factor outside $factors",
                                b in factors
                            )

                            assertEquals(
                                "$details: incorrect multiplication",
                                a * b,
                                answer
                            )
                        }

                        "division" -> {

                            assertTrue(
                                "$details: divisor outside $division",
                                b in division
                            )

                            assertTrue(
                                "$details: quotient outside $division",
                                answer in division
                            )

                            assertEquals(
                                "$details: incorrect division",
                                b * answer,
                                a
                            )

                            assertEquals(
                                "$details: division remainder",
                                0,
                                question.remainder
                            )
                        }

                        else -> error(
                            "Unexpected operation: ${question.operation}"
                        )
                    }
                }
            }
        }
    }
}
