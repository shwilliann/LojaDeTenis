package com.shwilliann.lojadetenis.utils

import android.util.Patterns

object ValidationUtils {

    fun validateName(name: String): String? {
        return when {
            name.trim().isEmpty() -> "Digite seu nome."
            name.trim().length < 3 -> "O nome precisa ter pelo menos 3 letras."
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        return when {
            email.trim().isEmpty() -> "Digite seu email."
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Digite um email válido."
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isEmpty() -> "Digite sua senha."
            password.length < 6 -> "A senha precisa ter pelo menos 6 caracteres."
            else -> null
        }
    }
}