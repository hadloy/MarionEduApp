package com.example.marioneduapp.data.remote

// Import the data class used to store the API response
import com.example.marioneduapp.data.model.MathsResponse

// Retrofit annotations used to define HTTP requests
import retrofit2.http.GET
import retrofit2.http.Query

// Defines the API requests available to our application
interface MathsApiService {

    // Sends a GET request to the MyMathKid API
    @GET("api/v1/generate")
    suspend fun getMathsProblems(

        // Selects the maths operation (addition by default)
        @Query("op") operation: String = "addition",

        // Specifies the difficulty level requested from the API
        @Query("level") level: Int,

        // Specifies how many questions to generate (5 by default)
        @Query("count") count: Int = 5

    ): MathsResponse // Converts the JSON response into a Kotlin object
}
