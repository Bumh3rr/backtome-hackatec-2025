package com.prototipo.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val auth: FirebaseAuth
) : ViewModel() {
    var nombre by mutableStateOf("")
    var apellidoPaterno by mutableStateOf("")
    var apellidoMaterno by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var celular by mutableStateOf("")
    var fechaNacimiento by mutableStateOf("")
    var cedulaProfesional by mutableStateOf("")
    var especialidad by mutableStateOf("")
    var opcion by mutableStateOf<Int?>(null)
    var error by mutableStateOf<String?>(null)

    fun register(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                if (result.user?.uid == null) {
                    error = "Error al registrar el usuario"
                    return@launch
                }
                val uid = email
                val db = FirebaseFirestore.getInstance()
                val userMap = mutableMapOf(
                    "nombre" to nombre,
                    "apellidoPaterno" to apellidoPaterno,
                    "apellidoMaterno" to apellidoMaterno,
                    "email" to email,
                    "fechaNacimiento" to fechaNacimiento,
                    "celular" to celular,
                    "tipo" to if (opcion == 1) "Paciente" else "Profesional"
                )
                if (opcion == 2) {
                    userMap["cedulaProfesional"] = cedulaProfesional
                    userMap["especialidad"] = especialidad
                }

                db.collection("usuarios").document(uid).set(userMap).await()
                onSuccess()
            } catch (e: Exception) {
                error = e.message
            }
        }
    }
}
