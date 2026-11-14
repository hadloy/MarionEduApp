package com.example.marioneduapp.data.repository

import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.model.PuzzleType

// Combines different puzzle types into one game session.
class PuzzleSessionRepository(
    private val imageRepository: PuzzleAssetRepository,
    private val pyramidGenerator: NumberPyramidGenerator
) {

    // Create a new six-question session.
    fun createSession(level: Int): List<Puzzle> {

        // Only allow our three difficulty levels.
        require(level in 1..3) {
            "Level must be 1, 2 or 3"
        }

        // STEP 1: Load three local image puzzles.
        val imagePuzzles = imageRepository
            .getPuzzlesForLevel(level)
            .shuffled()
            .take(3)

        // STEP 2: Generate three interactive pyramids.
        val pyramidPuzzles = (1..3).map { number ->

            // Generate new random pyramid numbers.
            val pyramid = pyramidGenerator.generate(level)

            // Convert the pyramid into our common Puzzle model.
            Puzzle(
                id = "pyramid_${level}_$number",
                level = level,
                type = PuzzleType.PYRAMID,
                instruction = "Find the missing number",
                correctAnswer = pyramid.correctAnswer,
                pyramid = pyramid
            )
        }

        // STEP 3: Combine both types.
        val allPuzzles = imagePuzzles + pyramidPuzzles

        // STEP 4: Randomise the question order.
        return allPuzzles.shuffled()
    }
}
