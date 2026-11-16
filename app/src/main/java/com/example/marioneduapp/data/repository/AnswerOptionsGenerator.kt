package com.example.marioneduapp.data.repository

import kotlin.math.abs
import kotlin.random.Random

/**
 * Generates four multiple-choice answers for a maths puzzle.
 *
 * The four answers contain:
 * - Exactly one correct answer.
 * - Three different incorrect answers.
 * - No duplicated numbers.
 *
 * This class works with all three puzzle types:
 * IMAGE, PYRAMID and CALCULATION.
 *
 * It does not depend on Android or Jetpack Compose,
 * making it easy to unit test.
 */
class AnswerOptionsGenerator(
    private val random: Random = Random.Default
) {

    /**
     * Generate four shuffled answer choices.
     *
     * @param correctAnswer The actual solution.
     * @param level Difficulty: 1 Easy, 2 Medium, 3 Hard.
     *
     * @return A shuffled list containing four unique Ints.
     */
    fun generate(
        correctAnswer: Int,
        level: Int
    ): List<Int> {

        // Protect the generator from invalid difficulty values.
        require(level in 1..3) {
            "Level must be between 1 and 3."
        }

        /**
         * A LinkedHashSet prevents duplicate options.
         *
         * Start with the correct answer so it is guaranteed
         * to be included exactly once.
         */
        val options = linkedSetOf(correctAnswer)

        /**
         * Choose distances appropriate for the level.
         *
         * Easy: wrong answers tend to be very close.
         * Medium: a mixture of nearby values.
         * Hard: slightly wider possible differences.
         *
         * We still use nearby numbers for every level,
         * so the correct answer is not immediately obvious.
         */
        val offsets = when (level) {
            1 -> listOf(1, 2, 3, 4, 5)
            2 -> listOf(1, 2, 3, 5, 10)
            else -> listOf(1, 2, 5, 10, 20)
        }

        /**
         * Generate candidates on both sides of the answer.
         *
         * For example, with correctAnswer = 62:
         * Possible incorrect answers include 61, 63,
         * 60, 64, 57 and 67.
         *
         * Shuffle them to avoid a predictable pattern.
         */
        val candidates = offsets.flatMap { distance ->
            listOf(
                correctAnswer.toLong() - distance,
                correctAnswer.toLong() + distance
            )
        }.shuffled(random)

        for (candidate in candidates) {

            // Keep values inside Kotlin Int boundaries.
            if (
                candidate >= Int.MIN_VALUE.toLong() &&
                candidate <= Int.MAX_VALUE.toLong()
            ) {
                options.add(candidate.toInt())
            }

            // Stop once we have one correct and three wrong.
            if (options.size == 4) break
        }

        /**
         * Safety fallback.
         *
         * Normally the candidates above provide enough
         * answers. This loop handles unusual edge cases.
         */
        var extraDistance = 21L

        while (options.size < 4) {

            val candidate = correctAnswer.toLong() +
                    extraDistance

            if (candidate <= Int.MAX_VALUE.toLong()) {
                options.add(candidate.toInt())
            } else {

                val lowerCandidate =
                    correctAnswer.toLong() - extraDistance

                if (
                    lowerCandidate >= Int.MIN_VALUE.toLong()
                ) {
                    options.add(lowerCandidate.toInt())
                }
            }

            extraDistance++
        }

        /**
         * Randomise the final order.
         *
         * The correct answer must not always appear in
         * the same button position.
         */
        return options.toList().shuffled(random)
    }
}
