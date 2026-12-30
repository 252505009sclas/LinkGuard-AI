package com.example.linkguard.presentation.screens.recovery

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.presentation.components.AppLogo
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.CustomTextField
import com.example.linkguard.presentation.components.CustomTopBar
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.PasswordField
import com.example.linkguard.presentation.components.PrimaryButton
import com.example.linkguard.presentation.components.SecondaryButton
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.screens.auth.AuthViewModel
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.DangerousRedBg
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SafeGreenBg
import com.example.linkguard.presentation.theme.TextSecondary

/**
 * Screen 07: Password Recovery Screen.
 */
@Composable
fun PasswordRecoveryScreen(
    viewModel: AuthViewModel,
    onReturnToLogin: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            CustomTopBar(
                title = "Password Recovery",
                subtitle = "Step ${state.recoveryStep} of 3",
                onBackClick = {
                    viewModel.resetRecoveryFlow()
                    onBack()
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(20.dp))

                if (state.recoveryStep == 3) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SafeGreen,
                        modifier = Modifier.size(88.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("Password Updated!", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Your LinkGuard AI password has been securely reset. Sign in with your new credentials.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(28.dp))
                    PrimaryButton(
                        text = "Back to Sign In",
                        onClick = {
                            viewModel.resetRecoveryFlow()
                            onReturnToLogin()
                        }
                    )
                } else {
                    AppLogo(modifier = Modifier.size(80.dp))
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (state.recoveryStep == 1) "Reset Your Password" else "Verify & Create Password",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (state.recoveryStep == 1) {
                            "Enter the email associated with your account to generate a local 6-digit verification code."
                        } else {
                            "Enter the 6-digit code shown below and set a new strong password."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(20.dp))

                    if (state.errorMessage != null) {
                        SecurityCard(containerColor = DangerousRedBg, borderColor = DangerousRed) {
                            Text(state.errorMessage.orEmpty(), color = DangerousRed, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    if (state.successMessage != null) {
                        SecurityCard(containerColor = SafeGreenBg, borderColor = SafeGreen) {
                            Text(state.successMessage.orEmpty(), color = SafeGreen, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    if (state.recoveryStep == 1) {
                        CustomTextField(
                            value = email,
                            onValueChange = { email = it; viewModel.clearError() },
                            label = "Registered Email",
                            placeholder = "you@example.com",
                            leadingIcon = Icons.Rounded.Email,
                            keyboardType = KeyboardType.Email
                        )
                        Spacer(Modifier.height(22.dp))
                        PrimaryButton(
                            text = "Generate Verification Code",
                            isLoading = state.isLoading,
                            onClick = { viewModel.requestRecoveryCode(email) }
                        )
                    } else {
                        CustomTextField(
                            value = code,
                            onValueChange = { code = it; viewModel.clearError() },
                            label = "6-Digit Verification Code",
                            placeholder = state.recoveryCodePreview ?: "123456",
                            leadingIcon = Icons.Rounded.Pin,
                            keyboardType = KeyboardType.Number
                        )
                        Spacer(Modifier.height(12.dp))
                        PasswordField(
                            value = newPassword,
                            onValueChange = { newPassword = it; viewModel.clearError() },
                            label = "New Password",
                            placeholder = "Minimum 6 characters",
                            leadingIcon = Icons.Rounded.Lock
                        )
                        Spacer(Modifier.height(22.dp))
                        PrimaryButton(
                            text = "Update Password",
                            isLoading = state.isLoading,
                            onClick = { viewModel.verifyAndResetPassword(email, code, newPassword) }
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    SecondaryButton(
                        text = "Return to Sign In",
                        onClick = {
                            viewModel.resetRecoveryFlow()
                            onReturnToLogin()
                        },
                        contentColor = NeonCyan
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
