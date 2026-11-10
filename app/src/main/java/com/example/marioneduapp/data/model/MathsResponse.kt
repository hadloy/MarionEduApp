package com.example.marioneduapp.data.model

// Represents the overall response returned by MyMathKid
data class MathsResponse(
    val op: String,
    val level: Int,
    val requestedCount: Int,
    val count: Int,
    val seed: Int,

    // Contains problems from any supported operation
    val problems: List<ApiMathsProblem>
)
