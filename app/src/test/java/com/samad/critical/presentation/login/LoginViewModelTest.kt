package com.samad.critical.presentation.login

import app.cash.turbine.test
import com.samad.critical.domain.usecase.BiometricStatus
import com.samad.critical.domain.usecase.GetBiometricStatusUseCase
import com.samad.critical.domain.usecase.SetBiometricPreferenceUseCase
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private lateinit var viewModel: LoginViewModel
    private val getBiometricStatusUseCase: GetBiometricStatusUseCase = mockk()
    private val setBiometricPreferenceUseCase: SetBiometricPreferenceUseCase = mockk(relaxed = true)
    private val testDispatcher = UnconfinedTestDispatcher()

    private val biometricStatusFlow = MutableStateFlow(BiometricStatus.INITIALIZING)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { getBiometricStatusUseCase() } returns biometricStatusFlow
        viewModel = LoginViewModel(getBiometricStatusUseCase, setBiometricPreferenceUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `biometricStatus reflects status from use case`() = runTest {
        viewModel.biometricStatus.test {
            assertEquals(BiometricStatus.INITIALIZING, awaitItem())

            biometricStatusFlow.value = BiometricStatus.READY
            assertEquals(BiometricStatus.READY, awaitItem())

            biometricStatusFlow.value = BiometricStatus.NOT_AVAILABLE
            assertEquals(BiometricStatus.NOT_AVAILABLE, awaitItem())
        }
    }

    @Test
    fun `enableBiometric calls setBiometricPreferenceUseCase`() = runTest {
        viewModel.enableBiometric(true)
        coVerify { setBiometricPreferenceUseCase(true) }

        viewModel.enableBiometric(false)
        coVerify { setBiometricPreferenceUseCase(false) }
    }
}
