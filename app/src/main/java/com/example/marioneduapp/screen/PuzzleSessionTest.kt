package com.example.marioneduapp.screen

import android.content.Context
import android.util.Log
import com.example.marioneduapp.data.repository.NumberPyramidGenerator
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository

// Temporary test to verify our mixed puzzle session.
fun testPuzzleSession(context: Context) {

    // Create the repositories.
    val sessionRepository = PuzzleSessionRepository(
        imageRepository = PuzzleAssetRepository(
            context.applicationContext
        ),
        pyramidGenerator = NumberPyramidGenerator()
    )

    // Generate six puzzles for Level 1.
    val puzzles = sessionRepository.createSession(level = 1)

    // Print each puzzle to Logcat.
    puzzles.forEachIndexed { index, puzzle ->
        Log.d(
            "SessionTest",
            "Question ${index + 1}: " +
                    "Type=${puzzle.type}, " +
                    "Answer=${puzzle.correctAnswer}"
        )
    }

    // Verify the number of questions.
    Log.d(
        "SessionTest",
        "Total questions: ${puzzles.size}"
    )
}
