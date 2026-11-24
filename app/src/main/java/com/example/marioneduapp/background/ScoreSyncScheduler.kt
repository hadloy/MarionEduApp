
package com.example.marioneduapp.background

import android.content.Context

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

import java.util.concurrent.TimeUnit

/**
 * Schedules score synchronisation without blocking gameplay.
 */
class ScoreSyncScheduler(
    context: Context
) {

    private val appContext = context.applicationContext

    fun enqueue() {

        // Only execute when network access is available.
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request =
            OneTimeWorkRequestBuilder<ScoreSyncWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .build()

        // Replace older pending work with the latest local state.
        WorkManager.getInstance(appContext)
            .enqueueUniqueWork(
                "maths_score_cloud_sync",
                ExistingWorkPolicy.REPLACE,
                request
            )
    }
}
