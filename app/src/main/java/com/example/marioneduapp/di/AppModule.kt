
package com.example.marioneduapp.di

import android.content.Context

import androidx.room.Room

import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.data.remote.RetrofitClient
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.data.repository.NumberPyramidGenerator
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository
import com.example.marioneduapp.viewModel.ImagePuzzleViewModel
import com.example.marioneduapp.viewModel.ResetScoresViewModel

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

// Centralise dependency creation for Maths Adventure.
val appModule = module {

    // Share one Retrofit API service.
    single {
        RetrofitClient.apiService
    }

    // Share one persistent Room database.
    single {
        Room.databaseBuilder(
            get<Context>().applicationContext,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    // Provide the Room DAO.
    single {
        get<AppDatabase>().appDao()
    }

    // Provide score storage operations.
    single {
        GameResultRepository(
            dao = get()
        )
    }

    // Provide local image puzzles.
    single {
        PuzzleAssetRepository(
            context = get()
        )
    }

    // Provide the number pyramid generator.
    single {
        NumberPyramidGenerator()
    }

    // Provide the maths API repository.
    single {
        MathsRepository(
            apiService = get()
        )
    }

    // Assemble game questions using the existing repositories.
    single {
        PuzzleSessionRepository(
            imageRepository = get(),
            pyramidGenerator = get(),
            mathsRepository = get()
        )
    }

    // Create a gameplay ViewModel for the current username.
    viewModel { parameters ->
        ImagePuzzleViewModel(
            repository = get(),
            gameResultRepository = get(),
            username = parameters.get<String>()
        )
    }

    // Create the score-reset ViewModel with its repository.
    viewModel {
        ResetScoresViewModel(
            repository = get()
        )
    }
}
