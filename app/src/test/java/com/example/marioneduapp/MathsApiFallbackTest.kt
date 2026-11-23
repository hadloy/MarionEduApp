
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

import org.mockito.Mockito

import java.io.IOException

class MathsApiFallbackTest {

    private lateinit var imageRepository: PuzzleAssetRepository
    private lateinit var mathsRepository: MathsRepository
    private lateinit var sessionRepository: PuzzleSessionRepository

    // Test Medium difficulty.
    private val level = 2
    private val apiLevel = 8

    // Define the four arithmetic operations.
    private val operations = listOf(
        "addition",
        "subtraction",
        "multiplication",
        "division"
    )

    @Before
    fun setUp() = runBlocking {

        // Mock the image repository.
        imageRepository = Mockito.mock(
            PuzzleAssetRepository::class.java
        )

        // Mock the API repository without making network requests.
        mathsRepository = Mockito.mock(
            MathsRepository::class.java
        )

        // Supply three image puzzles for a complete game.
        val imagePuzzles = (1..3).map { number ->
            Puzzle(
                id = "image_$number",
                level = level,
                type = PuzzleType.IMAGE,
                instruction = "Find the missing number",
                correctAnswer = number,
                imageName = "test_$number.png"
            )
        }

        Mockito.`when`(
            imageRepository.getPuzzlesForLevel(level)
        ).thenReturn(imagePuzzles)

        // Default to empty API responses for all operations.
        for (operation in operations) {

            val requestedLevel =
                if (operation == "division") 4 else apiLevel

            Mockito.`when`(
                mathsRepository.getMathsProblems(
                    operation = operation,
                    level = requestedLevel,
                    count = 5
                )
            ).thenReturn(emptyList<MathsQuestion>())
        }

        // Use the real game session and pyramid generators.
        sessionRepository = PuzzleSessionRepository(
            imageRepository = imageRepository,
            pyramidGenerator = NumberPyramidGenerator(),
            mathsRepository = mathsRepository
        )
    }

    @Test
    fun validApiQuestion_isAccepted() = runBlocking {

        // Create a mathematically correct Medium question.
        val validQuestion = MathsQuestion(
            id = "api_valid_addition",
            operation = "addition",
            firstNumber = 14,
            secondNumber = 16,
            correctAnswer = 30
        )

        // Simulate a successful API response.
        Mockito.`when`(
            mathsRepository.getMathsProblems(
                operation = "addition",
                level = apiLevel,
                count = 5
            )
        ).thenReturn(listOf(validQuestion))

        // Generate a complete game session.
        val session = sessionRepository.createSession(level)

        // Find the addition question.
        val addition = session.first {
            it.calculation?.operation == "addition"
        }

        // The original API question should be used.
        assertEquals(
            "api_valid_addition",
            addition.calculation?.id
        )

        assertEquals(30, addition.correctAnswer)
        assertEquals(10, session.size)
    }

    @Test
    fun invalidApiQuestion_usesLocalFallback() = runBlocking {

        // Simulate an API question with an incorrect answer.
        val invalidQuestion = MathsQuestion(
            id = "api_invalid_addition",
            operation = "addition",
            firstNumber = 14,
            secondNumber = 16,
            correctAnswer = 999
        )

        // Return only the invalid question.
        Mockito.`when`(
            mathsRepository.getMathsProblems(
                operation = "addition",
                level = apiLevel,
                count = 5
            )
        ).thenReturn(listOf(invalidQuestion))

        // Generate the game session.
        val session = sessionRepository.createSession(level)

        // Retrieve the generated addition question.
        val addition = session.first {
            it.calculation?.operation == "addition"
        }

        val question = requireNotNull(addition.calculation)

        // A fallback question must replace the invalid API data.
        assertTrue(
            "Expected a locally generated replacement.",
            question.id.startsWith("fallback_add_")
        )

        // The replacement must be mathematically correct.
        assertEquals(
            question.firstNumber + question.secondNumber,
            question.correctAnswer
        )

        // Confirm the new Medium operands follow current ranges.
        assertTrue(question.firstNumber in 12..30)
        assertTrue(question.secondNumber in 12..30)

        assertEquals(10, session.size)
    }

    @Test
    fun networkFailure_stillGeneratesCompleteSession() = runBlocking {

        // Simulate the API being unavailable for every operation.
        for (operation in operations) {

            val requestedLevel =
                if (operation == "division") 4 else apiLevel

            Mockito.`when`(
                mathsRepository.getMathsProblems(
                    operation = operation,
                    level = requestedLevel,
                    count = 5
                )
            ).thenThrow(RuntimeException("Network unavailable"))
        }

        // The game must work even though API calls fail.
        val session = sessionRepository.createSession(level)

        // The user must still receive ten questions.
        assertEquals(10, session.size)

        // The game must include all four calculations.
        val calculations = session.mapNotNull {
            it.calculation
        }

        assertEquals(4, calculations.size)

        assertEquals(
            operations.toSet(),
            calculations.map { it.operation }.toSet()
        )

        // Every calculation must come from local fallback.
        assertTrue(
            calculations.all {
                it.id.startsWith("fallback_")
            }
        )

        // The game must retain all required puzzle types.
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
