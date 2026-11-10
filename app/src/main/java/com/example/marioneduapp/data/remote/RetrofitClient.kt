package com.example.marioneduapp.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Creates and configures the connection to the MyMathKid API
object RetrofitClient {

    // Base URL of the external API
    private const val BASE_URL = "https://www.mymathkid.com/"

    // Creates a Retrofit instance using the base URL
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        // Converts JSON responses into Kotlin data classes
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // Creates the API service using our MathsApiService interface
    val apiService: MathsApiService =
        retrofit.create(MathsApiService::class.java)
}
