package com.samad.critical.presentation.login

import android.content.Context
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samad.critical.domain.repository.UserPreferencesRepository
import com.samad.critical.domain.usecase.BiometricStatus
import com.samad.critical.domain.usecase.GetBiometricStatusUseCase
import com.samad.critical.domain.usecase.SetBiometricPreferenceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val getBiometricStatusUseCase: GetBiometricStatusUseCase,
    private val setBiometricPreferenceUseCase: SetBiometricPreferenceUseCase,

): ViewModel() {
    val biometricStatus: StateFlow<BiometricStatus> = getBiometricStatusUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BiometricStatus.INITIALIZING
        )

    fun enableBiometric(enabled: Boolean) {
        viewModelScope.launch {
            setBiometricPreferenceUseCase(enabled)
        }
    }

}