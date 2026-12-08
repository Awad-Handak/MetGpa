package com.example.metgpa

private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

fun validateLogin(email: String, password: String): String? {
    if (email.isBlank() || password.isBlank()) {
        return "ادخل البريد الإلكتروني وكلمة السر عشان تكمل"
    }
    if (!emailRegex.matches(email.trim())) {
        return "البريد الإلكتروني مش صحيح"
    }
    return null
}