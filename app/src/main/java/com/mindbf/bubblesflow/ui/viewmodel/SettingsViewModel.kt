package com.mindbf.bubblesflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindbf.bubblesflow.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val motionSpeed: StateFlow<String> = settingsRepository.motionSpeed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "normal")

    val bubbleSizeScale: StateFlow<Float> = settingsRepository.bubbleSizeScale
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    val interactionMode: StateFlow<String> = settingsRepository.interactionMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "drag")

    val userName: StateFlow<String> = settingsRepository.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "User")

    val onboardingCompleted: StateFlow<Boolean> = settingsRepository.onboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val avatarUri: StateFlow<String> = settingsRepository.avatarUri
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun setMotionSpeed(speed: String) {
        viewModelScope.launch { settingsRepository.setMotionSpeed(speed) }
    }

    fun setBubbleSizeScale(scale: Float) {
        viewModelScope.launch { settingsRepository.setBubbleSizeScale(scale) }
    }

    fun setInteractionMode(mode: String) {
        viewModelScope.launch { settingsRepository.setInteractionMode(mode) }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { settingsRepository.setUserName(name) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { settingsRepository.setOnboardingCompleted(true) }
    }

    fun setAvatarUri(uri: String) {
        viewModelScope.launch { settingsRepository.setAvatarUri(uri) }
    }
}
