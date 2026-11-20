package com.example.marioneduapp.background

import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.marioneduapp.database.AppDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

class WeeklyProgressWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        val enabled = ProgressStorage.optedInPlayers(applicationContext)
        if (enabled.isEmpty()) return Result.success()

        val database = Room.databaseBuilder(
            applicationContext, AppDatabase::class.java, "app_db"
        ).build()
        return try {
            val results = database.appDao().getAllUsers().first()
            val now = System.currentTimeMillis()
            enabled.forEach { key ->
                if (ProgressStorage.isEnabled(applicationContext, key)) {
                    ProgressStorage.writeSummary(applicationContext, key, results, now)
                }
            }
            Log.d("MathsProgressWorker", "Updated optional summaries for ${enabled.size} players")
            Result.success()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Log.e("MathsProgressWorker", "Summary refresh failed", error)
            Result.retry()
        } finally {
            database.close()
        }
    }
}
