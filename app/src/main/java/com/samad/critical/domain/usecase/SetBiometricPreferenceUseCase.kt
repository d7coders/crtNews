package com.samad.critical.domain.usecase

import com.samad.critical.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class SetBiometricPreferenceUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    suspend operator fun invoke(isEnabled: Boolean) {
        repository.updateFingerprintPreference(isEnabled)
    }
}