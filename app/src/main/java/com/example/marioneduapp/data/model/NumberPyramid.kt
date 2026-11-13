package com.example.marioneduapp.data.model

// Stores the numbers needed to build a pyramid puzzle.
data class NumberPyramid(
    val bottomRow: List<Int>,
    val middleRow: List<Int>,
    val topNumber: Int,
    val missingIndex: Int,
    val correctAnswer: Int
)
