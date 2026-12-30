package com.example.linkguard.presentation.screens.protection

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.linkguard.domain.model.ProtectedApp
import com.example.linkguard.domain.model.ProtectionPreferences
import com.example.linkguard.domain.model.SensitivityMode
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.domain.repository.PreferencesRepository
import com.example.linkguard.domain.repository.ProtectedAppRepository
import com.example.linkguard.domain.repository.ScanRepository
import com.example.linkguard.utils.NotificationPermissionUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProtectionSetupViewModel @Inject constructor(
    private val protectedAppRepository: ProtectedAppRepository,
    private val preferencesRepository: PreferencesRepository,
    private val scanRepository: ScanRepository
) : ViewModel() {

    val protectedApps: StateFlow<List<ProtectedApp>> = protectedAppRepository.observeProtectedApps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<ProtectionPreferences> = preferencesRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProtectionPreferences())

    private val _listenerGranted = MutableStateFlow(false)
    val listenerGranted: StateFlow<Boolean> = _listenerGranted.asStateFlow()

    private val _postNotificationGranted = MutableStateFlow(true)
    val postNotificationGranted: StateFlow<Boolean> = _postNotificationGranted.asStateFlow()

    init {
        viewModelScope.launch {
            protectedAppRepository.ensureDefaultsSeeded()
            scanRepository.seedDemoDataIfEmpty()
        }
    }

    fun refreshPermissionState(context: Context) {
        _listenerGranted.value = NotificationPermissionUtils.isNotificationListenerEnabled(context)
        _postNotificationGranted.value = NotificationPermissionUtils.hasPostNotificationsPermission(context)
    }

    fun setSensitivity(mode: SensitivityMode) {
        viewModelScope.launch {
            preferencesRepository.setSensitivityMode(mode)
        }
    }

    fun toggleApp(appType: SupportedAppType, enabled: Boolean) {
        viewModelScope.launch {
            protectedAppRepository.setAppEnabled(appType, enabled)
        }
    }

    fun setAllAppsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            SupportedAppType.entries.forEach { app ->
                protectedAppRepository.setAppEnabled(app, enabled)
            }
        }
    }

    fun completeSetup() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingComplete(true)
            preferencesRepository.setSetupComplete(true)
        }
    }
}
