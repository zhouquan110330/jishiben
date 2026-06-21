package com.example.jishiben.ui.notelist

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.jishiben.data.NoteEntity
import com.example.jishiben.data.NoteRepository
import kotlinx.coroutines.launch

class NoteListViewModel(private val repository: NoteRepository) : ViewModel() {

    private val searchQuery = MutableLiveData<String>("")

    private val allNotes: LiveData<List<NoteEntity>> = repository.getAllNotes().asLiveData()

    val filteredNotes: LiveData<List<NoteEntity>> = searchQuery.switchMap { query ->
        if (query.isNullOrBlank()) {
            repository.getAllNotes().asLiveData()
        } else {
            repository.searchNotes(query).asLiveData()
        }
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }
}
