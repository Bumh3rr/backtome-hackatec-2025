package com.prototipo.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.prototipo.data.model.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FormPerfilePsicViewModel(auth: FirebaseAuth): ViewModel(){
    private var db: FirebaseFirestore = Firebase.firestore
    private var _usuario = MutableStateFlow(Usuario())
    val usuario: StateFlow<Usuario> = _usuario

    init {
        val email = auth.currentUser?.email
        getUsuarioBD(email)
    }

    fun getUsuarioBD(email: String?){
        if (email == null) return
        viewModelScope.launch {
            val withContext: Usuario =
                withContext(Dispatchers.IO) { getUsuario(email) }
            _usuario.value = withContext
        }
    }

    suspend fun getUsuario(email: String):Usuario {
        return try {
            db.collection(Usuario.Fields.COLLECTION_NAME)
                .whereEqualTo("email", email)
                .get()
                .await()
                .documents.firstNotNullOf { it.toObject(Usuario::class.java) }
        }catch (e: Exception){
            Usuario()
        }
    }
}


