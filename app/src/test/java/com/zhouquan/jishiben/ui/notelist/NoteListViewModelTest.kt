package com.zhouquan.jishiben.ui.notelist

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.zhouquan.jishiben.data.NoteDao
import com.zhouquan.jishiben.data.NoteEntity
import com.zhouquan.jishiben.data.NoteRepository
import com.zhouquan.jishiben.util.UiState
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

@OptIn(ExperimentalCoroutinesApi::class)
class NoteListViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var noteDao: NoteDao
    private lateinit var repository: NoteRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        noteDao = mock(NoteDao::class.java)
        repository = NoteRepository(noteDao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `filteredNotes emits Success with notes when database has entries`() = runTest {
        val notes = listOf(
            NoteEntity(id = 1, title = "Note 1", content = "Content 1"),
            NoteEntity(id = 2, title = "Note 2", content = "Content 2")
        )
        `when`(noteDao.getAllNotes()).thenReturn(flowOf(notes))

        val viewModel = NoteListViewModel(repository)

        // 先观察，触发 switchMap → launch 协程 → advanceUntilIdle 让协程执行
        var captured: UiState<List<NoteEntity>>? = null
        viewModel.filteredNotes.observeForever { captured = it }
        advanceUntilIdle()

        val value = captured
        assertTrue("Expected Success but got $value", value is UiState.Success)
        val data = (value as UiState.Success).data
        assertEquals(2, data.size)
    }

    @Test
    fun `filteredNotes emits Success with empty list when no notes`() = runTest {
        `when`(noteDao.getAllNotes()).thenReturn(flowOf(emptyList()))

        val viewModel = NoteListViewModel(repository)

        var captured: UiState<List<NoteEntity>>? = null
        viewModel.filteredNotes.observeForever { captured = it }
        advanceUntilIdle()

        val value = captured
        assertTrue("Expected Success but got $value", value is UiState.Success)
        val data = (value as UiState.Success).data
        assertTrue(data.isEmpty())
    }

    @Test
    fun `setSearchQuery triggers filtered results`() = runTest {
        val notes = listOf(
            NoteEntity(id = 1, title = "Shopping", content = "Buy milk")
        )
        `when`(noteDao.getAllNotes()).thenReturn(flowOf(emptyList()))
        `when`(noteDao.searchNotes("Shopping")).thenReturn(flowOf(notes))

        val viewModel = NoteListViewModel(repository)

        var captured: UiState<List<NoteEntity>>? = null
        viewModel.filteredNotes.observeForever { captured = it }
        advanceUntilIdle()

        // 确认初始为空
        assertTrue(captured is UiState.Success && (captured as UiState.Success).data.isEmpty())

        viewModel.setSearchQuery("Shopping")
        advanceUntilIdle()

        val value = captured
        val data = (value as UiState.Success).data
        assertEquals(1, data.size)
        assertEquals("Shopping", data[0].title)
    }
}
