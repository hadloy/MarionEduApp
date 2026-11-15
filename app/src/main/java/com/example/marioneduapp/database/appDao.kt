
package com.example.marioneduapp.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the existing users table.
 *
 * Room implements this interface automatically.
 */
@Dao
interface AppDao {

    // Insert a game result or test record.
    @Insert
    suspend fun insert(user: User)

    // Return saved records, newest first.
    @Query("SELECT * FROM users ORDER BY id DESC")
    fun getAllUsers(): Flow<List<User>>

    // Delete all saved records.
    @Query("DELETE FROM users")
    suspend fun deleteAll()
}
