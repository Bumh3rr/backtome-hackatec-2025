package com.prototipo.data.repository

import com.prototipo.data.model.Note
import com.prototipo.data.model.PatientData
import com.prototipo.data.model.User
import kotlinx.coroutines.flow.Flow

interface MainUserRepository {
    suspend fun getAllPsychologist(): Result<List<User>>

    suspend fun selectPsychologist(uid_patient: String, dataSet: PatientData): Result<Boolean>

    suspend fun getPsychologistById(uid: String): Result<User?>

    fun getAllNotesFlow() : Flow<List<Note>>
}