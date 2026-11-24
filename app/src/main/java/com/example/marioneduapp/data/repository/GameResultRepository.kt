
package com.example.marioneduapp.data.repository

import com.example.marioneduapp.background.ScoreSyncScheduler
import com.example.marioneduapp.database.AppDao
import com.example.marioneduapp.database.User

import kotlinx.coroutines.flow.Flow

/**
 * Repository coordinating local game-result storage.
 *
 * Room remains the source of truth.
 * WorkManager handles cloud synchronisation separately.
 */
class GameResultRepository(
    private val dao: AppDao,
    private val syncScheduler: ScoreSyncScheduler? = null
) {

    // Save a completed game to Room before scheduling cloud sync.
    suspend fun saveResult(
        username: String,
        level: Int,
        score: Int,
        durationSeconds: Long
    ) {

        // Validate all fields before saving.
        require(username.isNotBlank()) {
            "Username cannot be empty."
        }

        require(level in 1..3) {
            "Difficulty level must be between 1 and 3."
        }

        require(score in 0..10) {
            "Score must be between 0 and 10."
        }

        require(durationSeconds >= 0) {
            "Duration cannot be negative."
        }

        // Keep duration within the existing Int field range.
        val safeDuration = durationSeconds
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()

        val completedGame = User(
            username = username.trim(),
            level = level.toString(),
            score = score,
            duration = safeDuration,
            date = System.currentTimeMillis()
        )

        // Save locally first, even when offline.
        dao.insert(completedGame)

        // Schedule background upload without waiting for Firebase.
        syncScheduler?.enqueue()
    }

    // Observe locally saved scores.
    fun getResults(): Flow<List<User>> {
        return dao.getAllUsers()
    }

    // Delete local results and synchronise the deletion.
    suspend fun deleteAllResults() {

        // Clear the Room database.
        dao.deleteAll()

        // Remove corresponding cloud records when connected.
        syncScheduler?.enqueue()
    }
}
