package com.samad.critical.presentation.login

import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.samad.critical.app.navigation.NavRoutes
import com.samad.critical.domain.usecase.BiometricStatus

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    navigateTo: (route: String) -> Unit,
) {
    val status by viewModel.biometricStatus.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(status) {
        if (status == BiometricStatus.NOT_AVAILABLE) {
            navigateTo(NavRoutes.HeadLines.route)
        }
    }

    val executor = remember { ContextCompat.getMainExecutor(context) }
    val biometricPrompt = remember {
        BiometricPrompt(
            context as FragmentActivity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    navigateTo(NavRoutes.HeadLines.route)
                }
            }
        )
    }

    val promptInfo = remember {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric Login")
            .setSubtitle("Log in using your biometric credential")
            .setNegativeButtonText("Cancel")
            .build()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        when (status) {
            BiometricStatus.INITIALIZING -> {
                CircularProgressIndicator()
            }

            BiometricStatus.READY -> {
                Text(
                    text = "Welcome Back!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { biometricPrompt.authenticate(promptInfo) }) {
                    Text("Login with Biometrics")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = {
                    navigateTo(NavRoutes.HeadLines.route)
                }) {
                    Text("Skip")
                }
            }

            BiometricStatus.PROMPT_FOR_ENROLLMENT -> {
                Text(
                    text = "Biometrics Login Support",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Your device supports biometric authentication. Would you like to use it?",
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(onClick = {
                    viewModel.enableBiometric(true)
                    navigateTo(NavRoutes.HeadLines.route)
                }) {
                    Text("Yes, Enable")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = {
                    navigateTo(NavRoutes.HeadLines.route)
                }) {
                    Text("No, thanks")
                }
            }

            BiometricStatus.NOT_AVAILABLE -> {
                Text("Redirecting...")
            }


        }
    }
}
