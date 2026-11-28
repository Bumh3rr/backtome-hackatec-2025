package com.prototipo.data.repository

import com.prototipo.data.model.AuthState
import com.prototipo.data.model.NoteUser
import com.prototipo.data.model.User
import com.prototipo.data.model.response.PredictionResponse
import kotlinx.coroutines.flow.Flow

interface PsychologistRepository {
    fun getAllPatientsFlow(): Flow<List<User>>
    fun getAllNotesUsersFlow() : Flow<List<NoteUser>>

    suspend fun getPrediction(text: String): Result<PredictionResponse>

    suspend fun setSeenNoteUser(noteId: String):Unit

    suspend fun addCommentNote(noteId: String, comment: String)

}