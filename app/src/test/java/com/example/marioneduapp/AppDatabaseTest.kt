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
class AppDatabaseTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: AppDao

    @Before
    fun setUp() {
        // Create an isolated database for each test.
        val context = ApplicationProvider
            .getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java,
        ).build()

        dao = database.appDao()
    }

    @After
    fun tearDown() {
        // Close the test database after each test.
        database.close()
    }

    @Test
    fun insertScore_savesCorrectDetails() = runBlocking {
        // Save a completed Easy round.
        dao.insert(
            User(
                username = "Explorer",
                level = "1",
                score = 8,
                duration = 95,
                date = 1000L
            )
        )

        // Check all saved fields.
        val results = dao.getAllUsers().first()

        assertEquals(1, results.size)
        assertEquals("Explorer", results[0].username)
        assertEquals("1", results[0].level)
        assertEquals(8, results[0].score)
        assertEquals(95, results[0].duration)
        assertEquals(1000L, results[0].date)
    }

    @Test
    fun insertMultipleScores_retainsAllResults() = runBlocking {
        // Save three different difficulty levels.
        dao.insert(
            User(
                username = "Explorer",
                level = "1",
                score = 9
            )
        )

        dao.insert(
            User(
                username = "Explorer",
                level = "2",
                score = 7
            )
        )

        dao.insert(
            User(
                username = "Explorer",
                level = "3",
                score = 6
            )
        )

        // Every completed round should remain available.
        val results = dao.getAllUsers().first()

        assertEquals(3, results.size)
        assertEquals(
            setOf("1", "2", "3"),
            results.asSequence().map { it.level }.toSet()
        )
    }

    @Test
    fun insertDifferentPlayers_keepsResultsSeparate() = runBlocking {
        // Two nicknames can save scores independently.
        dao.insert(
            User(
                username = "Alice",
                level = "1",
                score = 10
            )
        )

        dao.insert(
            User(
                username = "Bob",
                level = "1",
                score = 5
            )
        )

        val results = dao.getAllUsers().first()

        val alice = results.filter {
            it.username == "Alice"
        }

        val bob = results.filter {
            it.username == "Bob"
        }

        assertEquals(1, alice.size)
        assertEquals(1, bob.size)

        assertEquals(10, alice.first().score)
        assertEquals(5, bob.first().score)
    }

    @Test
    fun getAllUsers_returnsNewestResultFirst() = runBlocking {
        // Insert two records in sequence.
        dao.insert(
            User(
                username = "First",
                level = "1",
                score = 4
            )
        )

        dao.insert(
            User(
                username = "Second",
                level = "2",
                score = 9
            )
        )

        // DAO ordering uses the generated database ID.
        val results = dao.getAllUsers().first()

        assertEquals(2, results.size)
        assertEquals("Second", results[0].username)
        assertEquals("First", results[1].username)
    }

    @Test
    fun zeroScore_isSavedCorrectly() = runBlocking {
        // A zero score is still a valid completed round.
        dao.insert(
            User(
                username = "Beginner",
                level = "1",
                score = 0,
                duration = 120
            )
        )

        val results = dao.getAllUsers().first()

        assertEquals(1, results.size)
        assertEquals(0, results.first().score)
        assertEquals(120, results.first().duration)
    }

    @Test
    fun deleteAll_removesEverySavedScore() = runBlocking {
        // Add two records before deleting.
        dao.insert(
            User(
                username = "Alice",
                level = "1",
                score = 8
            )
        )

        dao.insert(
            User(
                username = "Bob",
                level = "3",
                score = 9
            )
        )

        assertEquals(
            2,
            dao.getAllUsers().first().size
        )

        // Delete all saved scores.
        dao.deleteAll()

        // The database should contain no results.
        val results = dao.getAllUsers().first()

        assertTrue(results.isEmpty())
    }

    @Test
    fun database_startsEmptyForEachTest() = runBlocking {
        // Every test uses a fresh in-memory database.
        val results = dao.getAllUsers().first()

        assertTrue(results.isEmpty())
    }
}
