package com.example.linkguard.presentation.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.DangerousRedBg
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.PrimaryPurple
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary

/**
 * Screen 05: Create Account Screen.
 */
@Composable
fun CreateAccountScreen(
    viewModel: AuthViewModel,
    onAccountCreated: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var acceptedTerms by remember { mutableStateOf(true) }

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            CustomTopBar(
                title = "Create Account",
                subtitle = "Start your AI link shield",
                onBackClick = onBack
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(8.dp))
                AppLogo(modifier = Modifier.size(72.dp))
                Spacer(Modifier.height(12.dp))
                Text("Join LINKGUARD AI", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Your credentials are hashed securely with SHA-256 on device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(Modifier.height(20.dp))

                if (state.errorMessage != null) {
                    SecurityCard(containerColor = DangerousRedBg, borderColor = DangerousRed) {
                        Text(state.errorMessage.orEmpty(), color = DangerousRed, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(12.dp))
                }

                CustomTextField(
                    value = fullName,
                    onValueChange = { fullName = it; viewModel.clearError() },
                    label = "Full Name",
                    placeholder = "Enter your full name",
                    leadingIcon = Icons.Rounded.Person
                )
                Spacer(Modifier.height(12.dp))
                CustomTextField(
                    value = email,
                    onValueChange = { email = it; viewModel.clearError() },
                    label = "Email Address",
                    placeholder = "you@example.com",
                    leadingIcon = Icons.Rounded.Email,
                    keyboardType = KeyboardType.Email
                )
                Spacer(Modifier.height(12.dp))
                PasswordField(
                    value = password,
                    onValueChange = { password = it; viewModel.clearError() },
                    label = "Password",
                    placeholder = "Minimum 6 characters",
                    leadingIcon = Icons.Rounded.Lock
                )
                Spacer(Modifier.height(12.dp))
                PasswordField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; viewModel.clearError() },
                    label = "Confirm Password",
                    placeholder = "Re-enter password",
                    leadingIcon = Icons.Rounded.Lock
                )

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { acceptedTerms = !acceptedTerms },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = acceptedTerms,
                        onCheckedChange = { acceptedTerms = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = PrimaryPurple,
                            checkmarkColor = TextPrimary
                        )
                    )
                    Text(
                        text = "I agree to the LinkGuard AI Privacy Policy & local notification scanning terms.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Spacer(Modifier.height(18.dp))

                PrimaryButton(
                    text = "Create Account   →",
                    isLoading = state.isLoading,
                    onClick = {
                        viewModel.register(
                            fullName = fullName,
                            email = email,
                            password = password,
                            confirmPassword = confirmPassword,
                            acceptedTerms = acceptedTerms,
                            onSuccess = onAccountCreated
                        )
                    }
                )

                Spacer(Modifier.height(12.dp))

                SecondaryButton(
                    text = "Continue as Guest",
                    onClick = { viewModel.continueAsGuest(onAccountCreated) }
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Already have an account? ", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text(
                        text = "Sign In",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigateToLogin() }.padding(4.dp)
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/**
 * Screen 06: Login Screen.
 */
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            CustomTopBar(
                title = "Welcome Back",
                subtitle = "Sign in to LINKGUARD AI",
                onBackClick = onBack
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(18.dp))
                AppLogo(modifier = Modifier.size(92.dp))
                Spacer(Modifier.height(16.dp))
                Text("Sign In to Your Shield", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Access your real-time monitor, threat reports, and protection policy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(Modifier.height(24.dp))

                if (state.errorMessage != null) {
                    SecurityCard(containerColor = DangerousRedBg, borderColor = DangerousRed) {
                        Text(state.errorMessage.orEmpty(), color = DangerousRed, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(12.dp))
                }

                CustomTextField(
                    value = email,
                    onValueChange = { email = it; viewModel.clearError() },
                    label = "Email Address",
                    placeholder = "you@example.com",
                    leadingIcon = Icons.Rounded.Email,
                    keyboardType = KeyboardType.Email
                )
                Spacer(Modifier.height(14.dp))
                PasswordField(
                    value = password,
                    onValueChange = { password = it; viewModel.clearError() },
                    label = "Password",
                    placeholder = "Enter your password",
                    leadingIcon = Icons.Rounded.Lock
                )

                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        text = "Forgot Password?",
                        color = NeonCyan,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onForgotPassword() }.padding(6.dp)
                    )
                }

                Spacer(Modifier.height(18.dp))

                PrimaryButton(
                    text = "Sign In   →",
                    isLoading = state.isLoading,
                    onClick = { viewModel.login(email, password, onLoginSuccess) }
                )

                Spacer(Modifier.height(12.dp))

                SecondaryButton(
                    text = "Continue as Guest",
                    onClick = { viewModel.continueAsGuest(onLoginSuccess) }
                )

                Spacer(Modifier.height(22.dp))

                Row(horizontalArrangement = Arrangement.Center) {
                    Text("New to LinkGuard AI? ", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text(
                        text = "Create Account",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigateToRegister() }.padding(4.dp)
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
