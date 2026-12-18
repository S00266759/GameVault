package com.example.gamevault

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gamevault.data.Game
import com.example.gamevault.data.GameDao
import com.example.gamevault.data.GameDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {

    private lateinit var database: GameDatabase
    private lateinit var dao: GameDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry
            .getInstrumentation().targetContext

        // Temporary database to protect the user's saved games.
        database = Room.inMemoryDatabaseBuilder(
            context,
            GameDatabase::class.java
        ).build()

        dao = database.gameDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun gameCrudWorks() = runBlocking {

        // CREATE
        val id = dao.insertGame(
            Game(
                title = "Test Game",
                platform = "PC",
                genre = "Action",
                status = "Backlog"
            )
        ).toInt()

        // READ
        val savedGame = requireNotNull(
            dao.getGameById(id).first()
        )

        assertEquals("Test Game", savedGame.title)
        assertEquals(1, dao.getAllGames().first().size)

        // UPDATE
        val updatedGame = savedGame.copy(
            status = "Completed",
            progress = 100
        )

        dao.updateGame(updatedGame)

        val result = requireNotNull(
            dao.getGameById(id).first()
        )

        assertEquals("Completed", result.status)
        assertEquals(100, result.progress)

        // DELETE
        dao.deleteGame(result)

        assertNull(dao.getGameById(id).first())
        assertTrue(dao.getAllGames().first().isEmpty())
    }

    @Test
    fun backlogCountIsCorrect() = runBlocking {

        dao.insertGame(
            Game(title = "Game One", status = "Backlog")
        )

        dao.insertGame(
            Game(title = "Game Two", status = "Completed")
        )

        assertEquals(1, dao.getBacklogCount())
    }
}