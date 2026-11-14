package com.example.marioneduapp.data.model

// Identifies how a puzzle should be displayed.
enum class PuzzleType {
    CALCULATION,
    PYRAMID,
    IMAGE
}

// Common model for every type of maths puzzle.
data class Puzzle(
    val id: String,
    val level: Int,
    val type: PuzzleType,
    val instruction: String,
    val correctAnswer: Int,

    // Used only for image-based puzzles.
    val imageName: String? = null,

    // Used only for interactive Number Pyramid puzzles.
    val pyramid: NumberPyramid? = null,

    // Reserved for future multiple-choice puzzles.
    val options: List<Int> = emptyList()
)
