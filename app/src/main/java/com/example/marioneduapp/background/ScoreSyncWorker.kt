
package com.example.marioneduapp.background

import android.content.Context
import android.util.Log

import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

import com.example.marioneduapp.data.cloud.FirebaseScoreDataSource
import com.example.marioneduapp.database.AppDatabase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

import org.koin.core.context.GlobalContext

/**
 * Background worker for uploading Room results to Firestore.
 *
 * WorkManager runs this when network access is available.
 */
class ScoreSyncWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {

        return try {

            // Obtain shared dependencies from Koin.
            val koin = GlobalContext.get()

            val database = koin.get<AppDatabase>()

            val firebaseDataSource =
                koin.get<FirebaseScoreDataSource>()

            // Read the current local database state.
            val localScores = database
                .appDao()
                .getAllUsers()
                .first()

            // Synchronise the current scores with Firestore.
            firebaseDataSource.syncScores(localScores)

            Log.d(
                "ScoreSyncWorker",
                "Synchronised ${localScores.size} scores"
            )

            Result.success()

        } catch (exception: CancellationException) {

            // Respect cancellation of background work.
            throw exception

        } catch (exception: Exception) {

            // Let WorkManager retry temporary failures.
            Log.e(
                "ScoreSyncWorker",
                "Firebase synchronisation failed",
                exception
            )

            Result.retry()
        }
    }
}
