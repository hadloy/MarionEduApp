package com.example.marioneduapp.data.model

// Common question model for all four maths operations.
// This is used by our game, not directly by Retrofit.
data class MathsQuestion(

    // Unique identifier of the question
    val id: String,

    // Type of operation: addition, subtraction, etc.
    val operation: String,

    // First number in the calculation
    val firstNumber: Int,

    // Second number in the calculation
    val secondNumber: Int,

    // Correct numerical answer
    val correctAnswer: Int,

    // Optional remainder, mainly used for division
    val remainder: Int = 0
)
