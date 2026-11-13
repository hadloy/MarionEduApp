package com.example.marioneduapp.data.model

// Identifies how a puzzle is displayed in the game
enum class PuzzleType {
    CALCULATION,
    PYRAMID,
    IMAGE
}

// Common model used for every puzzle in Maths Adventure
data class Puzzle(
    val id: String,
    val level: Int,
    val type: PuzzleType,
    val instruction: String,
    val correctAnswer: Int,

    // Image name is provided only for image-based puzzles
    val imageName: String? = null,

    // Optional answer choices for multiple-choice questions
    val options: List<Int> = emptyList()
)
