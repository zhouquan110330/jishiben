package com.example.jishiben.ui.notedetail

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.jishiben.data.NoteEntity
import com.example.jishiben.data.NoteRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NoteDetailViewModel(
    private val repository: NoteRepository,
    private val noteId: Long
) : ViewModel() {

    val note: LiveData<NoteEntity?> = repository.getNoteById(noteId).asLiveData()

    fun deleteNote() {
        viewModelScope.launch {
            // 直接用 noteId 查一次再删，避免 note.value 尚未加载导致删除失败
            val entity = repository.getNoteById(noteId).first()
            if (entity != null) {
                repository.deleteNote(entity)
            }
        }
    }
}
