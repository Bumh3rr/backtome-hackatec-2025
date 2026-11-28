package com.prototipo.data.repository.implement

import androidx.lifecycle.viewmodel.viewModelFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.prototipo.data.model.AuthState
import com.prototipo.data.model.User
import com.prototipo.data.repository.AuthRepository
import com.prototipo.nav.TypeUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImp @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseStore: FirebaseFirestore
) : AuthRepository {

    override suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("No se pudo obtener UID")

            // Obtener datos adicionales del usuario desde Firestore
            val user = firebaseStore.collection("users")
                .document(uid)
                .get()
                .await()
                .toObject(User::class.java)
                ?: return Result.failure(Exception("Datos del usuario no encontrados"))

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signUp(email: String, password: String, user: User): Result<User> {
        return try {
            // Crear usuario en Firebase Auth
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("No se pudo obtener UID")

            // Guardar datos adicionales en Firestore
            val save = user.copy(uid = uid)
            firebaseStore.collection("users")
                .document(uid)
                .set(save)
                .await()

            Result.success(save)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUser(): User? {
        return try {
            val uid = firebaseAuth.currentUser?.uid ?: return null
            firebaseStore.collection("users")
                .document(uid)
                .get()
                .await()
                .toObject(User::class.java)
        }catch (e: Exception){
            null
        }
    }

    override fun getAuthStateFlow(): Flow<AuthState> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val state = when {
                auth.currentUser != null -> AuthState.Authenticated
                else -> AuthState.Unauthenticated
            }
            trySend(state)
        }

        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override fun signOut() {
        firebaseAuth.signOut()
    }

}

