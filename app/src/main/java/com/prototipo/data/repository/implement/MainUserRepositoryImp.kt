package com.prototipo.data.repository.implement

import android.util.Log
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.prototipo.data.model.Note
import com.prototipo.data.model.NoteUser
import com.prototipo.data.model.PatientData
import com.prototipo.data.model.Patients
import com.prototipo.data.model.PsychologistData
import com.prototipo.data.model.User
import com.prototipo.data.repository.AuthRepository
import com.prototipo.data.repository.MainUserRepository
import com.prototipo.viewModel.AuthViewModel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MainUserRepositoryImp @Inject constructor(
    private val auth: AuthRepository,
    private val firebaseStore: FirebaseFirestore
) : MainUserRepository {

    override suspend fun getAllPsychologist(): Result<List<User>> {
        return try {
            val snapshot = firebaseStore
                .collection("users")
                .whereEqualTo("type", "PROFESSIONAL")
                .get()
                .await()
            val users = snapshot.documents.mapNotNull { it.toObject(User::class.java) }
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun selectPsychologist(
        uid_patient: String,
        dataSet: PatientData
    ): Result<Boolean> {
        return try {
            val userRef = firebaseStore
                .collection("users")
                .document(uid_patient)

            userRef.update("patientData", dataSet).await()

            val psychologistRef = firebaseStore
                .collection("users")
                .document(dataSet.uid_psychologist!!)

            val psychologist = psychologistRef
                .get()
                .await()
                .toObject(User::class.java)

            Log.i("PSYCHOLOGIST", "Psychologist fetched: $psychologist")

            val psychologistData = psychologist?.psychologistData?.patients?.toMutableList() ?: mutableListOf()
            psychologistData.add(Patients(uid = uid_patient, date_register = dataSet.date_register ?: ""))

            val copy = psychologist?.psychologistData?.copy(patients = psychologistData)
            psychologistRef.update("psychologistData", copy).await()

            Log.i("PSYCHOLOGIST", "Data: $copy")

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPsychologistById(uid: String): Result<User?> {
        return try {
            val document = firebaseStore
                .collection("users")
                .document(uid)
                .get()
                .await()
            val user = document.toObject(User::class.java)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getAllNotesFlow(): Flow<List<Note>> = callbackFlow {
        val userCurrent = auth.getCurrentUser()

        if (userCurrent == null) {
            close(Exception("No authenticated user"))
            return@callbackFlow
        }

        // Obtener las Notas del paciente actual
        val listenerRegistration = firebaseStore.collection("notes")
            .whereEqualTo("uid_patient", userCurrent.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val notes = snapshot.documents.mapNotNull { it.toObject(Note::class.java) }
                    trySend(notes)
                }
            }
        awaitClose { listenerRegistration.remove() }
    }
}