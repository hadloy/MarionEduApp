
package com.example.marioneduapp.di

import android.content.Context

import androidx.room.Room

import com.example.marioneduapp.background.ScoreSyncScheduler
import com.example.marioneduapp.data.cloud.FirebaseScoreDataSource
import com.example.marioneduapp.data.remote.RetrofitClient
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.data.repository.NumberPyramidGenerator
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository
import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.viewModel.ImagePuzzleViewModel
import com.example.marioneduapp.viewModel.ResetScoresViewModel

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Central dependency definitions for Maths Adventure.
 */
val appModule = module {

    // Reuse the existing Retrofit maths API service.
    single {
        RetrofitClient.apiService
    }

    // Provide one shared Room database.
    single {
        Room.databaseBuilder(
            get<Context>().applicationContext,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    // Provide the database DAO.
    single {
        get<AppDatabase>().appDao()
    }

    // Provide Firebase Authentication.
    single {
        FirebaseAuth.getInstance()
    }

    // Provide Cloud Firestore.
    single {
        FirebaseFirestore.getInstance()
    }

    // Provide the Firebase score data source.
    single {
        FirebaseScoreDataSource(
            auth = get(),
            firestore = get()
        )
    }

    // Schedule background score synchronisation.
    single {
        ScoreSyncScheduler(
            context = get()
        )
    }

    // Save scores locally and schedule cloud synchronisation.
    single {
        GameResultRepository(
            dao = get(),
            syncScheduler = get()
        )
    }

    // Provide locally stored image puzzles.
    single {
        PuzzleAssetRepository(
            context = get()
        )
    }

    // Provide the number pyramid generator.
    single {
        NumberPyramidGenerator()
    }

    // Provide the Retrofit maths repository.
    single {
        MathsRepository(
            apiService = get()
        )
    }

    // Combine all question generators.
    single {
        PuzzleSessionRepository(
            imageRepository = get(),
            pyramidGenerator = get(),
            mathsRepository = get()
        )
    }

    // Create gameplay ViewModels using the active nickname.
    viewModel { parameters ->
        ImagePuzzleViewModel(
            repository = get(),
            gameResultRepository = get(),
            username = parameters.get<String>()
        )
    }

    // Create the ViewModel used to reset scores.
    viewModel {
        ResetScoresViewModel(
            repository = get()
        )
    }
}
