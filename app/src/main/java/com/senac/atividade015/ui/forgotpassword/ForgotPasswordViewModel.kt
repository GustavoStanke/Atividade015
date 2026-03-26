package com.senac.atividade015.ui.forgotpassword

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class ForgotPasswordViewModel : ViewModel() {
    var email by mutableStateOf("")

    fun onEmailChange(newValue: String) {
        email = newValue
    }

    fun sendRecoveryEmail(onSuccess: () -> Unit) {
        if (email.isNotBlank()) {
            onSuccess()
        }
    }
}
