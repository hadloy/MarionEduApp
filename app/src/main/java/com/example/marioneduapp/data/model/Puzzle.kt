package com.example.marioneduapp.data.model

// Identifies how a puzzle is displayed.
enum class PuzzleType {
    CALCULATION,
    PYRAMID,
    IMAGE
}

// Common model for every maths puzzle.
data class Puzzle(
    val id: String,
    val level: Int,
    val type: PuzzleType,
    val instruction: String,
    val correctAnswer: Int,

    // PNG image puzzle.
    val imageName: String? = null,

    // Interactive Number Pyramid.
    val pyramid: NumberPyramid? = null,

    // API-generated calculation.
    val calculation: MathsQuestion? = null,

    // Reserved for future multiple-choice questions.
    val options: List<Int> = emptyList()
)
