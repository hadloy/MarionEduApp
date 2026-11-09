package com.example.marioneduapp.data.model

data class MathsResponse(
    val op: String,
    val level: Int,
    val requestedCount: Int,
    val count: Int,
    val seed: Int,
    val problems: List<AdditionProblem>
)
