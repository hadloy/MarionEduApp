
package com.example.marioneduapp.data.repository

import com.example.marioneduapp.data.model.MathsResponse
import com.example.marioneduapp.data.remote.MathsApiService

// Repository responsible for retrieving maths questions
// from the external MyMathKid API.
class MathsRepository(
    private val apiService: MathsApiService
) {

    // Requests maths problems using the API service.
    suspend fun getMathsProblems(
        operation: String,
        level: Int,
        count: Int = 5
    ): MathsResponse {

        // Passes the parameters to Retrofit and returns the result.
        return apiService.getMathsProblems(
            operation = operation,
            level = level,
            count = count
        )
    }
}
