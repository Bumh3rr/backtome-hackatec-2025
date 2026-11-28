package com.prototipo.viewModel.section2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prototipo.data.model.Note
import com.prototipo.data.model.NoteUser
import com.prototipo.data.model.UiState
import com.prototipo.data.model.User
import com.prototipo.data.repository.AuthRepository
import com.prototipo.data.repository.MainUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeUserViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val mainUserRepository: MainUserRepository
): ViewModel() {
    private val _user = MutableStateFlow<UiState<User>>(UiState.Loading())
    val user = _user.asStateFlow()

    private val _listNotes = MutableStateFlow<UiState<List<Note>>>(UiState.Loading())
    val listNotes = _listNotes.asStateFlow()

    init {
        refreshConcurrentUser()
        refreshNotes()
    }

    fun refreshConcurrentUser() {
        _user.value = UiState.Loading()
        viewModelScope.launch {
            try {
                authRepository.getCurrentUser()?.let { user ->
                    _user.value = UiState.Success(user)
                } ?: run {
                    _user.value = UiState.Error("No authenticated user")
                }
            } catch (e: Exception) {
                _user.value = UiState.Error(e.message ?: "Error loading user")
            }
        }
    }

    fun refreshNotes() {
        _listNotes.value = UiState.Loading()
        viewModelScope.launch {
            try {
                mainUserRepository.getAllNotesFlow().collect { notes ->
                    _listNotes.value = UiState.Success(notes)
                }
            } catch (e: Exception) {
                _listNotes.value = UiState.Error(e.message ?: "Error loading notes")
            }
        }
    }
}