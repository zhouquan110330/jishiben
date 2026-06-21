package com.zhouquan.jishiben.ui.addedit

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhouquan.jishiben.data.NoteEntity
import com.zhouquan.jishiben.data.NoteRepository
import com.zhouquan.jishiben.util.LogUtils
import com.zhouquan.jishiben.util.Result
import com.zhouquan.jishiben.util.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddEditNoteViewModel(
    private val repository: NoteRepository,
    private val noteId: Long?
) : ViewModel() {

    companion object {
        private const val TAG = "AddEditVM"
    }

    val title = MutableLiveData("")
    val content = MutableLiveData("")

    private val _saveState = MutableLiveData<UiState<Long>>()
    val saveState: LiveData<UiState<Long>> = _saveState

    /** 重置保存状态（导航完成后调用） */
    fun resetSaveState() {
        _saveState.value = UiState.Loading
    }

    val isEditing: Boolean get() = noteId != null && noteId > 0

    private var existingNote: NoteEntity? = null

    init {
        if (isEditing && noteId != null) {
            loadExistingNote(noteId)
        }
    }

    private fun loadExistingNote(id: Long) {
        viewModelScope.launch {
            LogUtils.d(TAG, "加载已有笔记 id=$id")
            repository.getNoteById(id).collect { note ->
                note?.let {
                    existingNote = it
                    title.value = it.title
                    content.value = it.content
                }
            }
        }
    }

    /**
     * 保存笔记（在 IO 线程执行数据库操作）。
     * 调用方只需观察 [saveState] 即可获知保存结果。
     */
    fun save() {
        val titleText = title.value?.trim() ?: ""
        val contentText = content.value?.trim() ?: ""
        val now = System.currentTimeMillis()

        val note = if (isEditing && existingNote != null) {
            existingNote!!.copy(
                title = titleText,
                content = contentText,
                updatedAt = now
            )
        } else {
            NoteEntity(
                title = titleText,
                content = contentText,
                createdAt = now,
                updatedAt = now
            )
        }

        LogUtils.d(TAG, "保存笔记 isEditing=$isEditing title=\"$titleText\"")

        _saveState.value = UiState.Loading

        viewModelScope.launch(Dispatchers.IO) {
            val result: Result<Long> = if (isEditing) {
                repository.updateNote(note).map { note.id }
            } else {
                repository.insertNote(note)
            }

            withContext(Dispatchers.Main) {
                _saveState.value = when (result) {
                    is Result.Success -> UiState.Success(result.data)
                    is Result.Error -> UiState.Error(result.message)
                }
            }
        }
    }
}

private fun Result<Unit>.map(block: () -> Long): Result<Long> = when (this) {
    is Result.Success -> Result.Success(block())
    is Result.Error -> Result.Error(this.exception, this.message)
}
