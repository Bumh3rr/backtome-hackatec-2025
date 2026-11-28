package com.prototipo.viewModel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.prototipo.data.store.OnboardingDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OnboardingViewModel(application: Application) : AndroidViewModel(application) {
    private val _showOnboarding = MutableStateFlow(false)
    val showOnboarding = _showOnboarding.asStateFlow()

    init {
        viewModelScope.launch {
            OnboardingDataStore.getShowOnboarding(application).collectLatest {
                //_showOnboarding.value = it
                _showOnboarding.value = true
            }
        }
    }

    fun finishOnboarding() {
        viewModelScope.launch {
            OnboardingDataStore.setShowOnboarding(getApplication(), false)
        }
    }
}