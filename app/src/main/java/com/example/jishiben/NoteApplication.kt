package com.example.jishiben

import android.app.Application
import com.example.jishiben.data.NoteDatabase
import com.example.jishiben.data.NoteRepository

class NoteApplication : Application() {

    val database by lazy { NoteDatabase.getInstance(this) }
    val repository by lazy { NoteRepository(database.noteDao()) }
}
