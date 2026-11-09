package com.example.marioneduapp.data.model

data class AdditionProblem(
    val id: String,
    val type: String,
    val difficulty: Int,
    val addend1: Int,
    val addend2: Int,
    val sum: Int,
    val requiresRegrouping: Boolean
)
