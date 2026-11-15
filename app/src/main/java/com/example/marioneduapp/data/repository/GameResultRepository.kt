package com.example.marioneduapp.data.repository

import com.example.marioneduapp.database.AppDao
import com.example.marioneduapp.database.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository responsible for saved game results.
 *
 * This class separates database operations from the
 * gameplay UI and the game ViewModel.
 *
 * We reuse the existing User entity and AppDao.
 * No new Room database or entity is necessary.
 */
class GameResultRepository(
    private val dao: AppDao
) {

    /**
     * Save one completed game session.
     *
     * This suspend function must be called from a
     * coroutine, not directly from a Composable.
     *
     * @param username The player's nickname.
     * @param level The difficulty level (1, 2 or 3).
     * @param score The number of correct answers.
     * @param durationSeconds Total time in seconds.
     */
    suspend fun saveResult(
        username: String,
        level: Int,
        score: Int,
        durationSeconds: Long
    ) {

        // Reject invalid or incomplete game results.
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

        // The existing Room entity stores duration as Int.
        // Avoid overflowing Int if the timer runs too long.
        val safeDuration = durationSeconds
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()

        // Build a record using the existing six-field entity.
        val completedGame = User(
            username = username.trim(),
            level = level.toString(),
            score = score,
            duration = safeDuration,
            date = System.currentTimeMillis()
        )

        // Room inserts the record on its database executor.
        // The ID is generated automatically.
        dao.insert(completedGame)
    }

    /**
     * Observe all saved results.
     *
     * Room returns a Flow, allowing the Score History
     * screen to update when new results are inserted.
     */
    fun getResults(): Flow<List<User>> {
        return dao.getAllUsers()
    }

    /**
     * Delete all saved game results.
     *
     * We will connect this to a confirmation dialog later.
     * Appearance and audio preferences are unaffected.
     */
    suspend fun deleteAllResults() {
        dao.deleteAll()
    }
}
