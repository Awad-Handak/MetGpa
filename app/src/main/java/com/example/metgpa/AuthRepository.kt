package com.example.metgpa

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Failure(val message: String) : AuthResult()
}

class AuthRepository(private val userDao: UserDao) {

    suspend fun signUp(name: String, email: String, password: String): AuthResult {
        val cleanEmail = email.trim().lowercase()

        if (name.isBlank()) {
            return AuthResult.Failure("اكتب اسمك")
        }
        if (password.length < 8) {
            return AuthResult.Failure("كلمة السر لازم تكون 8 حروف على الأقل")
        }
        if (userDao.findByEmail(cleanEmail) != null) {
            return AuthResult.Failure("الإيميل ده مسجل قبل كده")
        }

        val user = UserEntity(
            email = cleanEmail,
            name = name.trim(),
            passwordHash = hashPassword(password)
        )
        userDao.insert(user)
        return AuthResult.Success(user)
    }

    suspend fun signIn(email: String, password: String): AuthResult {
        val user = userDao.findByEmail(email.trim().lowercase())
        // رسالة واحدة للحالتين، عشان ما نقولش الغلط فين بالظبط
        if (user == null || user.passwordHash != hashPassword(password)) {
            return AuthResult.Failure("البريد أو كلمة السر مش صح")
        }
        return AuthResult.Success(user)
    }
}