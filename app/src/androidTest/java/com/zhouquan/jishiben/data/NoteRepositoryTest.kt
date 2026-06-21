package com.zhouquan.jishiben.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.zhouquan.jishiben.util.Result
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NoteRepositoryTest {

    private lateinit var database: NoteDatabase
    private lateinit var repository: NoteRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, NoteDatabase::class.java).build()
        repository = NoteRepository(database.noteDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertNote_returnsSuccessWithId() = runTest {
        val note = NoteEntity(
            title = "Test Note",
            content = "Test Content",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        val result = repository.insertNote(note)

        assertTrue(result is Result.Success)
        val id = (result as Result.Success).data
        assertTrue(id > 0)
    }

    @Test
    fun getAllNotes_returnsInsertedNotes() = runTest {
        val note1 = NoteEntity(title = "Note A", content = "Content A")
        val note2 = NoteEntity(title = "Note B", content = "Content B")

        repository.insertNote(note1)
        repository.insertNote(note2)

        val notes = repository.getAllNotes().first()
        assertEquals(2, notes.size)
    }

    @Test
    fun searchNotes_returnsMatchingResults() = runTest {
        repository.insertNote(NoteEntity(title = "Shopping", content = "Buy milk"))
        repository.insertNote(NoteEntity(title = "Workout", content = "Go to gym"))

        val results = repository.searchNotes("Shop").first()
        assertEquals(1, results.size)
        assertEquals("Shopping", results[0].title)
    }

    @Test
    fun updateNote_updatesTitleAndContent() = runTest {
        val id = (repository.insertNote(
            NoteEntity(title = "Original", content = "Original content")
        ) as Result.Success).data

        val updated = NoteEntity(
            id = id,
            title = "Updated",
            content = "Updated content",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        repository.updateNote(updated)

        val retrieved = repository.getNoteById(id).first()
        assertEquals("Updated", retrieved?.title)
        assertEquals("Updated content", retrieved?.content)
    }

    @Test
    fun deleteNote_removesNote() = runTest {
        val id = (repository.insertNote(
            NoteEntity(title = "To Delete", content = "Will be removed")
        ) as Result.Success).data

        val entity = repository.getNoteById(id).first()
        repository.deleteNote(entity!!)

        val after = repository.getNoteById(id).first()
        assertEquals(null, after)
    }

    @Test
    fun getAllNotes_orderedByUpdatedAtDesc() = runTest {
        val oldest = NoteEntity(
            title = "Oldest",
            content = "",
            updatedAt = 1000L,
            createdAt = 1000L
        )
        val newest = NoteEntity(
            title = "Newest",
            content = "",
            updatedAt = 3000L,
            createdAt = 3000L
        )
        val middle = NoteEntity(
            title = "Middle",
            content = "",
            updatedAt = 2000L,
            createdAt = 2000L
        )

        repository.insertNote(oldest)
        repository.insertNote(newest)
        repository.insertNote(middle)

        val notes = repository.getAllNotes().first()
        assertEquals(3, notes.size)
        // 按 updatedAt DESC，最新的在前
        assertEquals("Newest", notes[0].title)
        assertEquals("Middle", notes[1].title)
        assertEquals("Oldest", notes[2].title)
    }
}
