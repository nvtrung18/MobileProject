package com.example.myapplication.utils

object ValidationUtils {
    fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPhone(phone: String): Boolean {
        return phone.length == 10 && phone.all { it.isDigit() }
    }

    fun isStrongPassword(password: String): Boolean {
        val hasUpperCase = password.any { it.isUpperCase() }
        val hasLowerCase = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecial = password.any { !it.isLetterOrDigit() }
        return password.length >= 8 && hasUpperCase && hasLowerCase && hasDigit && hasSpecial
    }

    fun isValidDate(date: String): Boolean {
        // Date is expected to be 8 digits (DDMMYYYY)
        if (date.length != 8) return false
        val day = date.substring(0, 2).toIntOrNull() ?: return false
        val month = date.substring(2, 4).toIntOrNull() ?: return false
        val year = date.substring(4, 8).toIntOrNull() ?: return false
        
        if (month !in 1..12) return false
        if (day !in 1..31) return false
        if (year < 1900 || year > 2100) return false
        
        return true
    }
}
