package com.prototipo.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prototipo.data.model.Note
import com.prototipo.data.model.NoteUser
import com.prototipo.data.model.UiState
import com.prototipo.data.model.User
import com.prototipo.data.model.request.TextPredictionRequest
import com.prototipo.data.model.response.PredictionResponse
import com.prototipo.data.repository.AuthRepository
import com.prototipo.data.repository.PsychologistRepository
import com.prototipo.data.service.NoteService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainPsychologistViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val psychologistRepository: PsychologistRepository
) : ViewModel() {
    private val _concurrentUser = MutableStateFlow<UiState<User>>(UiState.Loading())
    val concurrentUser = _concurrentUser

    private val _listPatient = MutableStateFlow<UiState<List<User>>>(UiState.Loading())
    val listPatient = _listPatient

    private val _listNoteUser = MutableStateFlow<UiState<List<NoteUser>>>(UiState.Loading())
    val listNoteUser = _listNoteUser

    private val _prediction = MutableStateFlow<UiState<PredictionResponse>>(UiState.Loading())
    val prediction = _prediction

    private val _addComment = MutableStateFlow<UiState<Unit>?>(null)
    val addComment = _addComment

    init {
        refreshConcurrentUser()
        refreshPatients()
        refreshNoteUser()
    }

    fun refreshConcurrentUser() {
        _concurrentUser.value = UiState.Loading()
        viewModelScope.launch {
            try {
                authRepository.getCurrentUser()?.let { user ->
                    _concurrentUser.value = UiState.Success(user)
                } ?: run {
                    _concurrentUser.value = UiState.Error("No authenticated user")
                }
            } catch (e: Exception) {
                _concurrentUser.value = UiState.Error(e.message ?: "Error loading user")
            }
        }
    }

    fun refreshPatients() {
        _listPatient.value = UiState.Loading()
        viewModelScope.launch {
            try {
                psychologistRepository.getAllPatientsFlow().collect { patients ->
                    _listPatient.value = UiState.Success(patients)
                }
            } catch (e: Exception) {
                _listPatient.value = UiState.Error(e.message ?: "Error loading patients")
            }
        }
    }

    fun refreshNoteUser() {
        _listNoteUser.value = UiState.Loading()
        viewModelScope.launch {
            try {
                psychologistRepository.getAllNotesUsersFlow().collect { notes ->
                    _listNoteUser.value = UiState.Success(notes)
                }
            } catch (e: Exception) {
                _listNoteUser.value = UiState.Error(e.message ?: "Error loading notes")
            }
        }
    }

    fun loadPrediction(text: String) {
        viewModelScope.launch {
            try {
                _prediction.value = UiState.Loading()
                val result = psychologistRepository.getPrediction(text)
                result.onSuccess {
                    _prediction.value = UiState.Success(it)
                }
                result.onFailure {
                    _prediction.value = UiState.Error(it.message ?: "Error desconocido")
                }
            } catch (e: Exception) {
                _prediction.value = UiState.Error(e.message ?: "Error loading prediction")
            }
        }
    }

    fun setSeenNote(uid: String?, seen: Boolean?) {
        viewModelScope.launch {
            if (uid == null || seen == null || seen) {
                Log.e("pos", "uid:${uid} seen:${seen} ")
                return@launch
            }
            try {
                psychologistRepository.setSeenNoteUser(uid)
            } catch (e: Exception) {
                Log.e("MainPsychologistVM", "Error setting note as seen: ${e.message}")
            }
        }
    }

    fun addCommentNote(uid: String, comment: String,onSuccess: ()->Unit) {
        _addComment.value = UiState.Loading()
        viewModelScope.launch {
            try {
                psychologistRepository.addCommentNote(uid, comment)
                _addComment.value = UiState.Success(Unit)
                onSuccess()
                delay(900)
                _addComment.value = null
            } catch (e: Exception) {
                _addComment.value = UiState.Error(e.message ?: "Error adding comment")
                delay(800)
                _addComment.value = null
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }


}