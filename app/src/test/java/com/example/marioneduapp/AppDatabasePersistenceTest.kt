
package com.example.marioneduapp

import android.content.Context

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4

import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.database.AppDao
import com.example.marioneduapp.database.User

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabasePersistenceTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase

    // Use a separate database file for persistence testing.
    private val testDatabaseName = "maths_persistence_test.db"

    // Open a file-backed Room database.
    private fun openDatabase(): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            testDatabaseName
        ).build()
    }

    @Before
    fun setUp() {

        // Get the Android application context.
        context = ApplicationProvider.getApplicationContext()

        // Remove any previous test data.
        context.deleteDatabase(testDatabaseName)

        // Create a new persistent test database.
        database = openDatabase()
    }

    @After
    fun tearDown() {

        // Close the database after each test.
        database.close()

        // Remove the temporary database file.
        context.deleteDatabase(testDatabaseName)
    }

    @Test
    fun savedScore_survivesDatabaseReopening() = runBlocking {

        // Save a completed game.
        val dao: AppDao = database.appDao()

        dao.insert(
            User(
                username = "PersistenceTester",
                level = "2",
                score = 9,
                duration = 145,
                date = 1000L
            )
        )

        // Verify the score exists before closing.
        val beforeClosing = dao.getAllUsers().first()

        assertEquals(1, beforeClosing.size)
        assertEquals(9, beforeClosing[0].score)

        // Simulate closing the database.
        database.close()

        // Reopen the same database file.
        database = openDatabase()

        // Retrieve scores from the reopened database.
        val savedScores = database
            .appDao()
            .getAllUsers()
            .first()

        // Verify that all saved details survived.
        assertEquals(1, savedScores.size)
        assertEquals(
            "PersistenceTester",
            savedScores[0].username
        )
        assertEquals("2", savedScores[0].level)
        assertEquals(9, savedScores[0].score)
        assertEquals(145, savedScores[0].duration)
        assertEquals(1000L, savedScores[0].date)
    }

    @Test
    fun multipleScores_surviveDatabaseReopening() = runBlocking {

        // Save results for two players.
        val dao = database.appDao()

        dao.insert(
            User(
                username = "Alice",
                level = "1",
                score = 10,
                duration = 85,
                date = 1000L
            )
        )

        dao.insert(
            User(
                username = "Bob",
                level = "3",
                score = 7,
                duration = 180,
                date = 2000L
            )
        )

        // Close and reopen the database.
        database.close()
        database = openDatabase()

        // Both records should still exist.
        val results = database
            .appDao()
            .getAllUsers()
            .first()

        assertEquals(2, results.size)

        assertTrue(
            results.any {
                it.username == "Alice" &&
                        it.level == "1" &&
                        it.score == 10
            }
        )

        assertTrue(
            results.any {
                it.username == "Bob" &&
                        it.level == "3" &&
                        it.score == 7
            }
        )
    }

    @Test
    fun deletedScores_remainDeletedAfterReopening() = runBlocking {

        // Save a result to the database.
        val dao = database.appDao()

        dao.insert(
            User(
                username = "DeleteTester",
                level = "1",
                score = 5
            )
        )

        // Confirm that the record exists.
        assertEquals(
            1,
            dao.getAllUsers().first().size
        )

        // Delete the saved result.
        dao.deleteAll()

        // Close and reopen the database.
        database.close()
        database = openDatabase()

        // Deleted results must not reappear.
        val results = database
            .appDao()
            .getAllUsers()
            .first()

        assertTrue(results.isEmpty())
    }
}
