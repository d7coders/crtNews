package com.samad.critical.domain.usecase

import android.content.Context
import android.util.Log
import androidx.biometric.BiometricManager
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.samad.critical.domain.repository.UserPreferencesRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class GetBiometricStatusUseCaseTest {

    private lateinit var useCase: GetBiometricStatusUseCase
    private val repository: UserPreferencesRepository = mockk()
    private val context: Context = mockk()
    private val biometricManager: BiometricManager = mockk()

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        
        mockkStatic(BiometricManager::class)
        every { BiometricManager.from(context) } returns biometricManager
        
        useCase = GetBiometricStatusUseCase(repository, context)
    }

    @Test
    fun `when biometric hardware is not available, should return NOT_AVAILABLE`() = runTest {
        // Given
        every { repository.isFingerprintEnabled } returns flowOf(true)
        every { biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) } returns BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE

        // When/Then
        useCase().test {
            assertThat(awaitItem()).isEqualTo(BiometricStatus.NOT_AVAILABLE)
            awaitComplete()
        }
    }

    @Test
    fun `when biometric is success and preference is enabled, should return READY`() = runTest {
        // Given
        every { repository.isFingerprintEnabled } returns flowOf(true)
        every { biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) } returns BiometricManager.BIOMETRIC_SUCCESS

        // When/Then
        useCase().test {
            assertThat(awaitItem()).isEqualTo(BiometricStatus.READY)
            awaitComplete()
        }
    }

    @Test
    fun `when biometric is success and preference is disabled, should return PROMPT_FOR_ENROLLMENT`() = runTest {
        // Given
        every { repository.isFingerprintEnabled } returns flowOf(false)
        every { biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) } returns BiometricManager.BIOMETRIC_SUCCESS

        // When/Then
        useCase().test {
            assertThat(awaitItem()).isEqualTo(BiometricStatus.PROMPT_FOR_ENROLLMENT)
            awaitComplete()
        }
    }
}
