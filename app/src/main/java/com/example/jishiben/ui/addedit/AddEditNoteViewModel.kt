package com.example.jishiben.ui.addedit

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.jishiben.data.NoteEntity
import com.example.jishiben.data.NoteRepository
import kotlinx.coroutines.launch

class AddEditNoteViewModel(
    private val repository: NoteRepository,
    private val noteId: Long?
) : ViewModel() {

    val title = MutableLiveData<String>("")
    val content = MutableLiveData<String>("")

    private val _noteLoaded = MutableLiveData(false)
    val noteLoaded: LiveData<Boolean> = _noteLoaded

    val isEditing: Boolean get() = noteId != null && noteId > 0

    private var existingNote: NoteEntity? = null

    init {
        if (isEditing && noteId != null) {
            viewModelScope.launch {
                repository.getNoteById(noteId).collect { note ->
                    note?.let {
                        existingNote = it
                        title.value = it.title
                        content.value = it.content
                        _noteLoaded.value = true
                    }
                }
            }
        }
    }

    fun saveNote(): Long? {
        val titleText = title.value?.trim() ?: ""
        if (titleText.isEmpty()) return null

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

        var resultId: Long? = null
        viewModelScope.launch {
            if (isEditing) {
                repository.updateNote(note)
                resultId = note.id
            } else {
                resultId = repository.insertNote(note)
            }
        }
        return resultId
    }

    suspend fun saveNoteSync(): Long {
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

        return if (isEditing) {
            repository.updateNote(note)
            note.id
        } else {
            repository.insertNote(note)
        }
    }
}
