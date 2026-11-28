package com.prototipo.data.repository

import com.prototipo.data.model.AuthState
import com.prototipo.data.model.User
import com.prototipo.nav.TypeUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun signUp(email: String, password: String, user: User): Result<User>
    suspend fun getCurrentUser(): User?
    fun getAuthStateFlow(): Flow<AuthState>
    fun signOut()
}