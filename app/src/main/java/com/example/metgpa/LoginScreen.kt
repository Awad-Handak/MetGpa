package com.example.metgpa

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF0E1B35)
private val Gold = Color(0xFFC8921A)
private val Cream = Color(0xFFFBF8F1)
private val ErrorRed = Color(0xFFB3261E)
private val Grey = Color(0xFF4A5366)

@Composable
fun LoginScreen(
    onLoginClick: (email: String, password: String) -> Unit,
    onSignUpClick: () -> Unit,
    isLoading: Boolean = false,
    authError: String? = null
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 56.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.university_logo),
            contentDescription = "شعار الجامعة",
            modifier = Modifier.size(120.dp)
        )
        Text("تسجيل الدخول", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text("ادخل بحسابك عشان تشوف موادك ومعدلك", fontSize = 15.sp, color = Grey)

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("البريد الإلكتروني") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("كلمة السر") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                TextButton(onClick = { passwordVisible = !passwordVisible }) {
                    Text(if (passwordVisible) "إخفاء" else "إظهار", color = Gold)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        val message = formError ?: authError
        if (message != null) {
            Text(message, color = ErrorRed, fontSize = 14.sp, modifier = Modifier.fillMaxWidth())
        }

        Button(
            onClick = {
                formError = validateLogin(email, password)
                if (formError == null) onLoginClick(email.trim(), password)
            },
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = Navy),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text("تسجيل الدخول", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        TextButton(onClick = onSignUpClick) {
            Text("ما عندكش حساب؟ إنشاء حساب جديد", color = Gold, fontWeight = FontWeight.Bold)
        }
    }
}