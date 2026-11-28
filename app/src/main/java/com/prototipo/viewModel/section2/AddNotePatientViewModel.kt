package com.prototipo.viewModel.section2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prototipo.data.model.Note
import com.prototipo.data.model.UiState
import com.prototipo.data.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddNotePatientViewModel @Inject constructor(
    private val noteRepository: NoteRepository
) : ViewModel() {
    private val _isNoteAdded = MutableStateFlow<UiState<Unit>?>(null)
    val isNoteAdded = _isNoteAdded.asStateFlow()

    fun addNote(note: Note) {
        viewModelScope.launch {
            _isNoteAdded.value = UiState.Loading()
            noteRepository.addNote(note).onSuccess {
                _isNoteAdded.value = UiState.Success(Unit)
                delay(800)
                _isNoteAdded.value = null
            }.onFailure {
                _isNoteAdded.value = UiState.Error("Error: ${it.message}")
                delay(800)
                _isNoteAdded.value = null
            }
        }
    }
}