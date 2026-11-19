
package com.example.marioneduapp

import com.example.marioneduapp.data.repository.AnswerOptionsGenerator
import com.example.marioneduapp.data.repository.NumberPyramidGenerator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

import kotlin.random.Random

class MathsLogicTest {

    private val answerGenerator = AnswerOptionsGenerator(
        Random(42)
    )

    private val pyramidGenerator = NumberPyramidGenerator()

    // Every question must have four answers.
    @Test
    fun answerOptions_containFourChoices() {
        val options = answerGenerator.generate(
            correctAnswer = 12,
            level = 1
        )

        assertEquals(4, options.size)
    }

    // The correct answer must appear exactly once.
    @Test
    fun answerOptions_includeCorrectAnswerOnce() {
        val options = answerGenerator.generate(
            correctAnswer = 25,
            level = 2
        )

        assertEquals(
            1,
            options.count { it == 25 }
        )
    }

    // Duplicate answer buttons must never appear.
    @Test
    fun answerOptions_haveNoDuplicates() {
        for (level in 1..3) {
            for (answer in 0..100) {
                val options = answerGenerator.generate(
                    correctAnswer = answer,
                    level = level
                )

                assertEquals(
                    4,
                    options.distinct().size
                )
            }
        }
    }

    // Incorrect choices should differ from the correct answer.
    @Test
    fun answerOptions_haveThreeIncorrectChoices() {
        val options = answerGenerator.generate(
            correctAnswer = 42,
            level = 3
        )

        assertEquals(
            3,
            options.count { it != 42 }
        )
    }

    // Invalid difficulty values must be rejected.
    @Test(expected = IllegalArgumentException::class)
    fun answerOptions_rejectInvalidLevel() {
        answerGenerator.generate(
            correctAnswer = 10,
            level = 4
        )
    }

    // Zero must work as a valid maths answer.
    @Test
    fun answerOptions_supportZero() {
        val options = answerGenerator.generate(
            correctAnswer = 0,
            level = 1
        )

        assertTrue(options.contains(0))
        assertEquals(4, options.size)
    }

    // The first middle block is the sum of its base blocks.
    @Test
    fun pyramid_leftMiddleIsCorrect() {
        repeat(100) {
            val pyramid = pyramidGenerator.generate(1)

            assertEquals(
                pyramid.bottomRow[0] +
                        pyramid.bottomRow[1],
                pyramid.middleRow[0]
            )
        }
    }

    // The second middle block is the sum of its base blocks.
    @Test
    fun pyramid_rightMiddleIsCorrect() {
        repeat(100) {
            val pyramid = pyramidGenerator.generate(2)

            assertEquals(
                pyramid.bottomRow[1] +
                        pyramid.bottomRow[2],
                pyramid.middleRow[1]
            )
        }
    }

    // The top block must equal both middle blocks added.
    @Test
    fun pyramid_topNumberIsCorrect() {
        repeat(100) {
            val pyramid = pyramidGenerator.generate(3)

            assertEquals(
                pyramid.middleRow.sum(),
                pyramid.topNumber
            )
        }
    }

    // The stored solution must match the missing block.
    @Test
    fun pyramid_missingAnswerIsCorrect() {
        for (level in 1..3) {
            repeat(100) {
                val pyramid = pyramidGenerator.generate(level)

                assertTrue(
                    pyramid.missingIndex in 0..1
                )

                assertEquals(
                    pyramid.middleRow[pyramid.missingIndex],
                    pyramid.correctAnswer
                )
            }
        }
    }

    // Higher difficulties should generate larger base ranges.
    @Test
    fun pyramid_baseNumbersFollowDifficulty() {
        val ranges = mapOf(
            1 to (1..9),
            2 to (5..20),
            3 to (10..50)
        )

        for ((level, range) in ranges) {
            repeat(100) {
                val pyramid = pyramidGenerator.generate(level)

                assertTrue(
                    pyramid.bottomRow.all {
                        it in range
                    }
                )
            }
        }
    }

    // Generated wrong answers should remain valid integers.
    @Test
    fun answerOptions_handleIntegerBoundaries() {
        val largeOptions = answerGenerator.generate(
            correctAnswer = Int.MAX_VALUE,
            level = 3
        )

        val smallOptions = answerGenerator.generate(
            correctAnswer = Int.MIN_VALUE,
            level = 3
        )

        assertEquals(4, largeOptions.distinct().size)
        assertEquals(4, smallOptions.distinct().size)

        assertTrue(largeOptions.contains(Int.MAX_VALUE))
        assertTrue(smallOptions.contains(Int.MIN_VALUE))
    }
}
