package com.senac.atividade015.ui.register

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.senac.atividade015.data.User
import com.senac.atividade015.data.UserDao
import kotlinx.coroutines.launch

class RegisterViewModel(private val userDao: UserDao) : ViewModel() {
    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var phone by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")
    
    var passwordVisible by mutableStateOf(false)
    var confirmPasswordVisible by mutableStateOf(false)
    
    var errorMessage by mutableStateOf<String?>(null)
    var successMessage by mutableStateOf<String?>(null)

    fun register(onSuccess: () -> Unit) {
        if (name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            errorMessage = "Todos os campos são obrigatórios"
            return
        }
        if (password != confirmPassword) {
            errorMessage = "As senhas não coincidem"
            return
        }
        
        viewModelScope.launch {
            try {
                val existingUser = userDao.getUserByEmail(email)
                if (existingUser != null) {
                    errorMessage = "E-mail já cadastrado"
                    return@launch
                }

                val newUser = User(
                    name = name,
                    email = email,
                    phone = phone,
                    password = password
                )
                userDao.insert(newUser)
                
                errorMessage = null
                successMessage = "Usuário cadastrado com sucesso!"
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "Erro ao cadastrar usuário: ${e.message}"
            }
        }
    }
    
    fun clearError() {
        errorMessage = null
    }

    fun clearSuccess() {
        successMessage = null
    }
}
