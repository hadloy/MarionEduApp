package com.example.marioneduapp.data.repository

import com.example.marioneduapp.data.model.NumberPyramid

class NumberPyramidGenerator {

    // Generate a new pyramid for the selected difficulty.
    fun generate(level: Int): NumberPyramid {

        // Increase the number range with difficulty.
        val numberRange = when (level) {
            1 -> 1..9
            2 -> 5..20
            3 -> 10..50
            else -> 1..9
        }

        // Create three random numbers.
        val a = numberRange.random()
        val b = numberRange.random()
        val c = numberRange.random()

        // Calculate the middle and top rows.
        val leftMiddle = a + b
        val rightMiddle = b + c
        val top = leftMiddle + rightMiddle

        // Choose a missing block in the middle row.
        val missingIndex = (0..1).random()

        val correctAnswer = if (missingIndex == 0) {
            leftMiddle
        } else {
            rightMiddle
        }

        return NumberPyramid(
            bottomRow = listOf(a, b, c),
            middleRow = listOf(leftMiddle, rightMiddle),
            topNumber = top,
            missingIndex = missingIndex,
            correctAnswer = correctAnswer
        )
    }
}
