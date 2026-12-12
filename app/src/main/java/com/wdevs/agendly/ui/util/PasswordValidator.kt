package com.agendly.app.util

object PasswordValidator {
    fun validarPasswordSegura(password: String): String? {
        if (password.length < 8) {
            return "La contraseña debe tener al menos 8 caracteres."
        }
        if (!password.any { it.isUpperCase() }) {
            return "La contraseña debe incluir al menos una letra mayúscula."
        }
        if (!password.any { it.isLowerCase() }) {
            return "La contraseña debe incluir al menos una letra minúscula."
        }
        if (!password.any { it.isDigit() }) {
            return "La contraseña debe incluir al menos un número."
        }
        return null
    }
}