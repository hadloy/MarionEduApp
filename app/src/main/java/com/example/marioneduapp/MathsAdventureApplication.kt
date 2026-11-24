
package com.example.marioneduapp

import android.app.Application

import com.example.marioneduapp.di.appModule

import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

// Initialise dependency injection when the app starts.
class MathsAdventureApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Start Koin once for the whole application.
        startKoin {

            // Provide Android's application context.
            androidContext(this@MathsAdventureApplication)

            // Register the app's dependencies.
            modules(appModule)
        }
    }
}
