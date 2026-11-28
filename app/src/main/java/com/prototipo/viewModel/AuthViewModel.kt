package com.prototipo.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prototipo.data.model.AuthState
import com.prototipo.data.model.UiState
import com.prototipo.data.model.User
import com.prototipo.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState = _authState.asStateFlow()

    private val _userState = MutableStateFlow<UiState<User>>(UiState.Loading())
    val userState = _userState.asStateFlow()


    init {
        checkInitialAuthState()
    }

    private fun checkInitialAuthState() {
        viewModelScope.launch {
            try {
                // Primero verificamos si hay un usuario autenticado
                val currentUser = auth.getCurrentUser()

                if (currentUser != null) {
                    _authState.value = AuthState.Authenticated
                    _userState.value = UiState.Success(currentUser)
                } else {
                    _authState.value = AuthState.Unauthenticated
                    _userState.value = UiState.Loading()
                }

                // Después nos suscribimos a cambios de estado
                auth.getAuthStateFlow().collect { state ->
                    _authState.value = state

                    // Si el estado cambia a no autenticado, limpiamos el usuario
                    if (state is AuthState.Unauthenticated) {
                        _userState.value = UiState.Loading()
                    }
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Error al verificar autenticación")
                _userState.value = UiState.Error(e.message ?: "Error al cargar usuario")
            }
        }
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Email y contraseña son requeridos")
            return
        }

        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading
                _userState.value = UiState.Loading()

                auth.signIn(email, password)
                    .onSuccess { user ->
                        _authState.value = AuthState.Authenticated
                        _userState.value = UiState.Success(user)
                    }
                    .onFailure { error ->
                        _authState.value = AuthState.Error(error.message ?: "Error de autenticación")
                        _userState.value = UiState.Error(error.message ?: "Error de autenticación")
                    }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Error inesperado")
                _userState.value = UiState.Error(e.message ?: "Error inesperado")
            }
        }
    }

    fun signUp(email: String, password: String, user: User,onFailure: ()->Unit={},onSuccess: ()->Unit={}) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading
                _userState.value = UiState.Loading()

                auth.signUp(email, password, user)
                    .onSuccess { registeredUser ->
                        _authState.value = AuthState.Authenticated
                        _userState.value = UiState.Success(registeredUser)
                        onSuccess()
                    }
                    .onFailure { error ->
                        _authState.value = AuthState.Error(error.message ?: "Error al registrar")
                        _userState.value = UiState.Error(error.message ?: "Error al registrar")
                        onFailure()
                    }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Error inesperado al registrar")
                _userState.value = UiState.Error(e.message ?: "Error inesperado al registrar")
            }
        }
    }

    fun getCurrentUser() {
        viewModelScope.launch {
            try {
                _userState.value = UiState.Loading()

                val currentUser = auth.getCurrentUser()
                if (currentUser != null) {
                    _userState.value = UiState.Success(currentUser)
                } else {
                    _userState.value = UiState.Error("No se pudo cargar el usuario")
                    _authState.value = AuthState.Unauthenticated
                }
            } catch (e: Exception) {
                _userState.value = UiState.Error(e.message ?: "Error al cargar usuario")
                _authState.value = AuthState.Error(e.message ?: "Error al cargar usuario")
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            try {
                auth.signOut()
                _authState.value = AuthState.Unauthenticated
                _userState.value = UiState.Loading()
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Error al cerrar sesión")
            }
        }
    }

    fun clearError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Unauthenticated
        }
        if (_userState.value is UiState.Error) {
            _userState.value = UiState.Loading()
        }
    }

    fun retryCurrentUser() {
        getCurrentUser()
    }
}