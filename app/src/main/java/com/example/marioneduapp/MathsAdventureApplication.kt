
package com.example.marioneduapp

import android.app.Application

import com.example.marioneduapp.background.ScoreSyncScheduler
import com.example.marioneduapp.di.appModule

import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Application startup and dependency injection.
 */
class MathsAdventureApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Start Koin once for the whole application.
        startKoin {

            androidContext(this@MathsAdventureApplication)

            modules(appModule)
        }

        // Synchronise previous results when the app starts.
        ScoreSyncScheduler(this).enqueue()
    }
}
