package com.samad.critical.domain.usecase

import android.content.Context
import android.util.Log
import androidx.biometric.BiometricManager
import com.samad.critical.domain.repository.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

class GetBiometricStatusUseCase @Inject constructor(
    private val repository: UserPreferencesRepository,
    @param:ApplicationContext private val context: Context
) {
    operator fun invoke(): Flow<BiometricStatus> = repository.isFingerprintEnabled.map { prefEnabled ->
        val biometricManager = BiometricManager.from(context)
        val hardwareStatus = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)

        when {
            hardwareStatus != BiometricManager.BIOMETRIC_SUCCESS -> BiometricStatus.NOT_AVAILABLE
            prefEnabled -> BiometricStatus.READY
            else -> BiometricStatus.PROMPT_FOR_ENROLLMENT
        }
    }.onEach { status ->
        Log.d("samadDebug", "Emitting status: $status")
    }
}

enum class BiometricStatus {
    INITIALIZING,
    READY,
    PROMPT_FOR_ENROLLMENT,
    NOT_AVAILABLE
}