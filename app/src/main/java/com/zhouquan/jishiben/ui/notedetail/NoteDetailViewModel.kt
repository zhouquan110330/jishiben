package com.zhouquan.jishiben.ui.notedetail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhouquan.jishiben.data.NoteEntity
import com.zhouquan.jishiben.data.NoteRepository
import com.zhouquan.jishiben.util.LogUtils
import com.zhouquan.jishiben.util.Result
import com.zhouquan.jishiben.util.UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NoteDetailViewModel(
    private val repository: NoteRepository,
    private val noteId: Long
) : ViewModel() {

    companion object {
        private const val TAG = "NoteDetailVM"
    }

    private val _note = MutableLiveData<UiState<NoteEntity>>(UiState.Loading)
    val note: LiveData<UiState<NoteEntity>> = _note

    init {
        loadNote()
    }

    private fun loadNote() {
        viewModelScope.launch {
            LogUtils.d(TAG, "加载笔记 id=$noteId")
            repository.getNoteById(noteId).collect { entity ->
                _note.value = when {
                    entity != null -> UiState.Success(entity)
                    else -> UiState.Error("笔记不存在或已被删除")
                }
            }
        }
    }

    fun deleteNote(onDeleted: () -> Unit) {
        viewModelScope.launch {
            // 先查再删，确保拿到最新 entity
            val entity = repository.getNoteById(noteId).first()
            if (entity == null) {
                LogUtils.w(TAG, "删除失败 — 笔记不存在 id=$noteId")
                _note.value = UiState.Error("笔记不存在或已被删除")
                return@launch
            }
            when (val result = repository.deleteNote(entity)) {
                is Result.Success -> {
                    LogUtils.i(TAG, "笔记已删除 id=$noteId")
                    onDeleted()
                }
                is Result.Error -> {
                    LogUtils.e(TAG, "删除失败 id=$noteId", result.exception)
                    _note.value = UiState.Error(result.message)
                }
            }
        }
    }
}
