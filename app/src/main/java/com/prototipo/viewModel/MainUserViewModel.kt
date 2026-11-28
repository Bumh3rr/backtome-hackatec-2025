package com.prototipo.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.prototipo.data.model.Note
import com.prototipo.data.model.PatientData
import com.prototipo.data.model.UiState
import com.prototipo.data.model.User
import com.prototipo.data.repository.AuthRepository
import com.prototipo.data.repository.MainUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class MainUserViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val mainUserRepository: MainUserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private var db: FirebaseFirestore = Firebase.firestore
    private var _list_notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _list_notes

    // Mostrar la lista de psicologos
    private var _list_psicologos = MutableStateFlow<UiState<List<User>>>(UiState.Loading())
    val list_psicologos = _list_psicologos.asStateFlow()

    // Estado de si el usuario ya selecciono un psicologo
    private var _isRegisterPsicologo = MutableStateFlow<UiState<Boolean>>(UiState.Loading())
    val isRegisterPsicologo = _isRegisterPsicologo.asStateFlow()

    // Estado para mostrar mensajes tipo Toast
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage

    // Estado Psicologo seleccionado
    private var _selectedPsychologist = MutableStateFlow<UiState<User>>(UiState.Loading())
    val selectedPsychologist = _selectedPsychologist.asStateFlow()

    init {
        checkPsychologistStatus()
    }

    private fun checkPsychologistStatus() {
        viewModelScope.launch {
            try {
                _isRegisterPsicologo.value = UiState.Loading()

                val user = authRepository.getCurrentUser()
                if (user == null) {
                    _isRegisterPsicologo.value = UiState.Error("Usuario no encontrado")
                    return@launch
                }

                val hasPsychologist = user.patientData?.uid_psychologist?.isNotEmpty() == true
                _isRegisterPsicologo.value = UiState.Success(hasPsychologist)

            } catch (e: Exception) {
                _isRegisterPsicologo.value = UiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun getPsychologist() {
        viewModelScope.launch {
            _selectedPsychologist.value = UiState.Loading()
            val user = authRepository.getCurrentUser()
            val psychologistId = user?.patientData?.uid_psychologist
            if (psychologistId != null) {
                val result = mainUserRepository.getPsychologistById(psychologistId)
                if (result.isSuccess) {
                    _selectedPsychologist.value = UiState.Success(result.getOrNull()!!)
                } else {
                    _selectedPsychologist.value = UiState.Error("Error al obtener psicólogo")
                    showToast("Error al obtener psicólogo")
                }
            } else {
                _selectedPsychologist.value = UiState.Error("No has seleccionado un psicólogo")
                showToast("No has seleccionado un psicólogo")
            }
        }
    }

    fun getAllPsychologist() {
        viewModelScope.launch {
            try {
                _list_psicologos.value = UiState.Loading()

                val result = mainUserRepository.getAllPsychologist()

                if (result.isSuccess && result.getOrNull() != null) {
                    val psychologists = result.getOrNull()!!
                    _list_psicologos.value = UiState.Success(psychologists)
                } else {
                    val errorMsg = result.exceptionOrNull()?.message ?: "Error desconocido"
                    _list_psicologos.value = UiState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _list_psicologos.value = UiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun selectPsychologist(uid_psicologo: String) {
        viewModelScope.launch {
            try {
                // Cambiar el estado a loading mientras se procesa
                _isRegisterPsicologo.value = UiState.Loading()

                val user = authRepository.getCurrentUser() // <- Obtener el usuario actual
                if (user == null) {
                    showToast("Usuario no encontrado")
                    _isRegisterPsicologo.value = UiState.Error("Usuario no encontrado")
                    return@launch
                }

                val date = SimpleDateFormat("dd/MM/yyyy hh:mm:ss a").format(Date())
                val patientData = PatientData(uid_psicologo, date)

                val result = mainUserRepository.selectPsychologist(user.uid, patientData)

                if (result.isSuccess) {
                    showToast("Psicólogo seleccionado correctamente")
                    delay(500) // Esperar a que se actualice Firestore
                    authRepository.getCurrentUser()// <- Actualizar el usuario local
                    _isRegisterPsicologo.value = UiState.Success(true)
                } else {
                    val errorMsg =
                        result.exceptionOrNull()?.message ?: "Error al seleccionar psicólogo"
                    showToast("Error al guardar psicólogo: $errorMsg")
                    _isRegisterPsicologo.value = UiState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _isRegisterPsicologo.value = UiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun showToast(message: String?) {
        _toastMessage.value = message
    }

}