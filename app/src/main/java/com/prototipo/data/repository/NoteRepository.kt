package com.prototipo.data.repository

import com.prototipo.data.model.Note

interface NoteRepository {
    suspend fun addNote(note: Note): Result<Boolean>
}