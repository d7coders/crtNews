package com.samad.critical.domain.usecase

import com.samad.critical.domain.repository.UserPreferencesRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class SetBiometricPreferenceUseCaseTest {

    private lateinit var useCase: SetBiometricPreferenceUseCase
    private val repository: UserPreferencesRepository = mockk()

    @Before
    fun setUp() {
        useCase = SetBiometricPreferenceUseCase(repository)
    }

    @Test
    fun `invoke should call repository updateFingerprintPreference with true`() = runTest {
        // Given
        val isEnabled = true
        coEvery { repository.updateFingerprintPreference(any()) } returns Unit

        // When
        useCase(isEnabled)

        // Then
        coVerify { repository.updateFingerprintPreference(isEnabled) }
    }

    @Test
    fun `invoke should call repository updateFingerprintPreference with false`() = runTest {
        // Given
        val isEnabled = false
        coEvery { repository.updateFingerprintPreference(any()) } returns Unit

        // When
        useCase(isEnabled)

        // Then
        coVerify { repository.updateFingerprintPreference(isEnabled) }
    }
}
