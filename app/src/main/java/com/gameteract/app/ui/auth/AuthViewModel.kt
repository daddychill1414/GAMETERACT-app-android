package com.gameteract.app.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gameteract.app.di.AppContainer
import com.gameteract.app.domain.repository.AuthRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * ViewModel for the Auth screen.
 * Manages email/password sign-in and sign-up flows.
 */
class AuthViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    var username by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var confirmPassword by mutableStateOf("")
        private set
    var isSignUp by mutableStateOf(false)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var authSuccess by mutableStateOf(false)
        private set

    var isVerifyingOtp by mutableStateOf(false)
        private set
    var otpCode by mutableStateOf("")
        private set

    fun onOtpCodeChange(value: String) {
        if (value.length <= 8) {
            otpCode = value
        }
        error = null
    }

    fun onUsernameChange(value: String) {
        username = value
        error = null
    }

    fun onEmailChange(value: String) {
        email = value
        error = null
    }

    fun onPasswordChange(value: String) {
        password = value
        error = null
    }

    fun onConfirmPasswordChange(value: String) {
        confirmPassword = value
        error = null
    }

    fun toggleMode() {
        isSignUp = !isSignUp
        isVerifyingOtp = false
        error = null
    }

    fun submit() {
        if (isSignUp && username.isBlank()) {
            error = "Username is required"
            return
        }
        if (email.isBlank() || password.isBlank()) {
            error = "Email and password are required"
            return
        }
        if (password.length < 6) {
            error = "Password must be at least 6 characters"
            return
        }
        if (isSignUp && password != confirmPassword) {
            error = "Passwords do not match"
            return
        }

        viewModelScope.launch {
            isLoading = true
            error = null

            val result = withTimeoutOrNull(10_000L) {
                if (isSignUp) {
                    authRepository.signUp(email.trim(), username.trim(), password)
                } else {
                    authRepository.signIn(email.trim(), password)
                }
            }

            if (result == null) {
                error = "Connection timed out. Check your internet and try again."
            } else {
                result.fold(
                    onSuccess = {
                        if (isSignUp) {
                            isVerifyingOtp = true
                        } else {
                            authSuccess = true
                        }
                    },
                    onFailure = { e ->
                        val msg = e.message ?: "Authentication failed"
                        if (!isSignUp && msg.contains("Invalid login credentials", ignoreCase = true)) {
                            error = "No account found with this email, or incorrect password."
                        } else {
                            error = msg
                        }
                    }
                )
            }
            isLoading = false
        }
    }

    fun verifyOtp() {
        if (otpCode.length < 6) {
            error = "Please enter the verification code"
            return
        }

        viewModelScope.launch {
            isLoading = true
            error = null

            val result = withTimeoutOrNull(15_000L) {
                authRepository.verifyEmailOtp(email.trim(), otpCode)
            }

            if (result == null) {
                error = "Connection timed out."
            } else {
                result.fold(
                    onSuccess = {
                        authSuccess = true
                    },
                    onFailure = { e ->
                        error = e.message ?: "Invalid verification code"
                    }
                )
            }
            isLoading = false
        }
    }
}
