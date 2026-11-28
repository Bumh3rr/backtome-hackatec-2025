package com.prototipo.data.repository.implement

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.prototipo.data.model.Note
import com.prototipo.data.repository.AuthRepository
import com.prototipo.data.repository.NoteRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepositoryImp @Inject constructor(
    private val auth: AuthRepository,
    private val firebaseStore: FirebaseFirestore
) : NoteRepository {

    override suspend fun addNote(note: Note): Result<Boolean> {
        return try {
            val user =
                auth.getCurrentUser() ?: return Result.failure(Exception("User not authenticated"))

            val noteId = firebaseStore.collection("notes")
                .document(user.uid)
                .collection("notes")
                .document().id

            val dateFormat = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            val currentDate = dateFormat.format(java.util.Date());

            val noteCopy = note.copy(
                uid = noteId,
                uid_patient = user.uid,
                uid_psychologist = user.patientData?.uid_psychologist,
                dateRegister = currentDate,
            )

            firebaseStore.collection("notes")
                .document(noteId)
                .set(noteCopy)
                .await()

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}