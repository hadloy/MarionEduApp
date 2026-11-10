
package com.example.marioneduapp.data.model

// Represents a maths problem returned by MyMathKid.
// Different operations provide different JSON fields.
data class ApiMathsProblem(

    // Fields shared by all operations
    val id: String,
    val type: String,
    val difficulty: Int,

    // Addition
    val addend1: Int? = null,
    val addend2: Int? = null,
    val sum: Int? = null,

    // Subtraction
    val minuend: Int? = null,
    val subtrahend: Int? = null,
    val difference: Int? = null,

    // Multiplication
    val factor1: Int? = null,
    val factor2: Int? = null,
    val product: Int? = null,

    // Division
    val dividend: Int? = null,
    val divisor: Int? = null,
    val quotient: Int? = null,
    val remainder: Int? = null
)
