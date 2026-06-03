package com.example.gymbooking.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymbooking.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onAuthSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var isRegisterMode by remember { mutableStateOf(false) }

    val state by viewModel.state.collectAsState()

    LaunchedEffect(state) {
        if (state is AuthState.Success) {
            onAuthSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FitnessBlack)
            .verticalScroll(rememberScrollState()) // 🔥 ДОБАВИЛИ ПЛАВНЫЙ СКРОЛЛ ЭКРАНА С КЛАВИАТУРОЙ!
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(FitnessNeonGreen, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("GYM", color = FitnessOnNeon, fontWeight = FontWeight.Black, fontSize = 24.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isRegisterMode) "СОЗДАТЬ АККАУНТ" else "ДОБРО ПОЖАЛОВАТЬ",
            color = FitnessTextWhite,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Text(
            text = if (isRegisterMode) "Заполните данные для регистрации" else "Войдите, чтобы записаться на тренировку",
            color = FitnessTextGrey,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
        )

        if (isRegisterMode) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Ваше имя") },
                leadingIcon = { Icon(Icons.Default.Person, tint = FitnessNeonGreen, contentDescription = null) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = FitnessTextWhite,      // ← цвет текста при вводе (фокус)
                    unfocusedTextColor = FitnessTextWhite,    // ← цвет текста без фокуса
                    focusedBorderColor = FitnessNeonGreen,
                    focusedLabelColor = FitnessNeonGreen,
                    cursorColor = FitnessNeonGreen,
                    unfocusedBorderColor = FitnessDarkGrey,
                    unfocusedContainerColor = FitnessDarkGrey,
                    focusedContainerColor = FitnessDarkGrey
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            )
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            leadingIcon = { Icon(Icons.Default.Email, tint = FitnessNeonGreen, contentDescription = null) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = FitnessTextWhite,      // ← цвет текста при вводе (фокус)
                unfocusedTextColor = FitnessTextWhite,    // ← цвет текста без фокуса
                focusedBorderColor = FitnessNeonGreen,
                focusedLabelColor = FitnessNeonGreen,
                cursorColor = FitnessNeonGreen,
                unfocusedBorderColor = FitnessDarkGrey,
                unfocusedContainerColor = FitnessDarkGrey,
                focusedContainerColor = FitnessDarkGrey
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            leadingIcon = { Icon(Icons.Default.Lock, tint = FitnessNeonGreen, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = FitnessTextWhite,      // ← цвет текста при вводе (фокус)
                unfocusedTextColor = FitnessTextWhite,    // ← цвет текста без фокуса
                focusedBorderColor = FitnessNeonGreen,
                focusedLabelColor = FitnessNeonGreen,
                cursorColor = FitnessNeonGreen,
                unfocusedBorderColor = FitnessDarkGrey,
                unfocusedContainerColor = FitnessDarkGrey,
                focusedContainerColor = FitnessDarkGrey
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        )

        if (state is AuthState.Loading) {
            CircularProgressIndicator(color = FitnessNeonGreen, modifier = Modifier.padding(bottom = 16.dp))
        } else {
            Button(
                onClick = {
                    if (isRegisterMode) viewModel.register(email, password, name)
                    else viewModel.login(email, password)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FitnessNeonGreen, contentColor = FitnessOnNeon),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text(text = if (isRegisterMode) "ЗАРЕГИСТРИРОВАТЬСЯ" else "ВОЙТИ В ПРИЛОЖЕНИЕ", fontWeight = FontWeight.Bold)
            }
        }

        if (state is AuthState.Error) {
            Text(text = (state as AuthState.Error).message, color = FitnessErrorRed, fontSize = 14.sp, modifier = Modifier.padding(top = 16.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = { isRegisterMode = !isRegisterMode }) {
            Text(text = if (isRegisterMode) "Уже есть аккаунт? Войти" else "Нет аккаунта? Создать профиль", color = FitnessNeonGreen)
        }
    }
}
