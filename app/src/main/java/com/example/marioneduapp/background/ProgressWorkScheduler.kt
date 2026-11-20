package com.example.marioneduapp.background

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ProgressWorkScheduler {
    private const val DAILY = "maths_optional_daily_progress"
    private const val NOW = "maths_optional_refresh_progress"

    // Schedule only after a player explicitly opts in.
    fun updateSchedule(context: Context) {
        val manager = WorkManager.getInstance(context)
        if (ProgressStorage.optedInPlayers(context).isEmpty()) {
            manager.cancelUniqueWork(DAILY)
            manager.cancelUniqueWork(NOW)
        } else {
            manager.enqueueUniquePeriodicWork(
                DAILY,
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<WeeklyProgressWorker>(
                    24, TimeUnit.HOURS
                ).build()
            )
        }
    }

    // Refresh immediately without waiting for Android's periodic window.
    fun refresh(context: Context) {
        if (ProgressStorage.optedInPlayers(context).isEmpty()) return
        WorkManager.getInstance(context).enqueueUniqueWork(
            NOW,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<WeeklyProgressWorker>().build()
        )
    }
}
