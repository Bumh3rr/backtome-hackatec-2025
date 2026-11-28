package com.prototipo.data.repository.implement

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.prototipo.data.model.Comments
import com.prototipo.data.model.Note
import com.prototipo.data.model.NoteUser
import com.prototipo.data.model.User
import com.prototipo.data.model.request.TextPredictionRequest
import com.prototipo.data.model.response.PredictionResponse
import com.prototipo.data.repository.AuthRepository
import com.prototipo.data.repository.PsychologistRepository
import com.prototipo.data.service.NoteService
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

@Singleton
class PsychologistRepositoryImp @Inject constructor(
    private val firebaseStore: FirebaseFirestore,
    private val auth: AuthRepository,
    private val noteService: NoteService
) : PsychologistRepository {

    override fun getAllPatientsFlow(): Flow<List<User>> = callbackFlow {
        val userCurrent = auth.getCurrentUser()

        if (userCurrent == null) {
            close(Exception("No authenticated user"))
            return@callbackFlow
        }

        val patientUids = userCurrent.psychologistData?.patients?.map { it.uid } ?: emptyList()

        if (patientUids.isEmpty()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listenerRegistration = firebaseStore.collection("users")
            .whereIn("uid", patientUids)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val patients = snapshot.documents.mapNotNull { it.toObject(User::class.java) }
                    trySend(patients)
                }
            }
        awaitClose { listenerRegistration.remove() }
    }

    override fun getAllNotesUsersFlow(): Flow<List<NoteUser>> = callbackFlow {
        val userCurrent = auth.getCurrentUser()

        if (userCurrent == null) {
            close(Exception("No authenticated user"))
            return@callbackFlow
        }

        val patientUids = userCurrent.psychologistData?.patients?.map { it.uid } ?: emptyList()
        if (patientUids.isEmpty()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listenerRegistration = firebaseStore.collection("notes")
            .whereIn("uid_patient", patientUids)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    // Obtén las notas y sus UIDs de paciente
                    val notesList = snapshot.documents.mapNotNull { doc ->
                        val note = doc.toObject(Note::class.java)
                        val patientUid = doc.getString("uid_patient") ?: return@mapNotNull null
                        Pair(note, patientUid)
                    }

                    // VALIDACIÓN: Si no hay notas, enviar lista vacía
                    if (notesList.isEmpty()) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }

                    // Obtener UIDs únicos para evitar duplicados
                    val uniquePatientUids = notesList.map { it.second }.distinct()

                    // Busca los usuarios de los UIDs
                    firebaseStore.collection("users")
                        .whereIn("uid", uniquePatientUids)
                        .get()
                        .addOnSuccessListener { userSnapshot ->
                            val usersMap = userSnapshot.documents
                                .mapNotNull { it.toObject(User::class.java) }
                                .associateBy { it.uid }

                            val noteUsers = notesList.mapNotNull { (note, uid) ->
                                val user = usersMap[uid]
                                if (note != null && user != null) NoteUser(note, user) else null
                            }
                            trySend(noteUsers)
                        }
                        .addOnFailureListener { exception ->
                            // Manejar error en la consulta de usuarios
                            Log.e("NotesFlow", "Error fetching users", exception)
                            trySend(emptyList())
                        }
                } else {
                    // Snapshot es null, enviar lista vacía
                    trySend(emptyList())
                }
            }

        awaitClose { listenerRegistration.remove() }
    }

    override suspend fun getPrediction(text: String): Result<PredictionResponse> {
        return try {
            val repose = noteService.analyzeSentiment(TextPredictionRequest(text))
            if (repose.isSuccessful) {
                val result = repose.body() ?: PredictionResponse()
                Result.success(result)
            } else {
                Result.failure(Exception("Error en la respuesta del servidor"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun setSeenNoteUser(noteId: String) {
        val noteRef = firebaseStore.collection("notes").document(noteId)
        val document = noteRef.get().await()
        val note = document.toObject(Note::class.java)

        if (note != null && !note.seen) {
            try {
                noteRef.update("seen", true).await()
                Log.i("pos", "Campo 'seen' actualizado a true para $noteId")
            } catch (e: Exception) {
                Log.i("pos", "Error al actualizar: ${e.message}")
            }
        }
    }

    override suspend fun addCommentNote(noteId: String, comment: String) {
        val noteRef = firebaseStore.collection("notes").document(noteId)
        val note = noteRef.get().await().toObject(Note::class.java)

        val commentsList = note?.comments?.toMutableList() ?: mutableListOf()
        commentsList.add(Comments(comment = comment, date = System.currentTimeMillis().toString()))
        noteRef.update("comments", commentsList).await()
    }

}