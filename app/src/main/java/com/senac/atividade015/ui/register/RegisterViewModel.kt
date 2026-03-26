package com.senac.atividade015.ui.register

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class RegisterViewModel : ViewModel() {
    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var phone by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")
    
    var passwordVisible by mutableStateOf(false)
    var confirmPasswordVisible by mutableStateOf(false)
    
    var errorMessage by mutableStateOf<String?>(null)

    fun register(onSuccess: () -> Unit) {
        if (name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            errorMessage = "Todos os campos são obrigatórios"
            return
        }
        if (password != confirmPassword) {
            errorMessage = "As senhas não coincidem"
            return
        }
        
        errorMessage = null
        onSuccess()
    }
    
    fun clearError() {
        errorMessage = null
    }
}
