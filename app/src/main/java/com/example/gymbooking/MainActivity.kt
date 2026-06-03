package com.example.gymbooking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gymbooking.di.appModule
import com.example.gymbooking.presentation.auth.AuthScreen
import com.example.gymbooking.presentation.auth.AuthViewModel
import com.example.gymbooking.presentation.bookings.BookingsScreen
import com.example.gymbooking.presentation.bookings.BookingsViewModel
import com.example.gymbooking.presentation.trainings.TrainingsScreen
import com.example.gymbooking.presentation.trainings.TrainingsViewModel
import com.example.gymbooking.ui.theme.GymBookingTheme
import com.google.firebase.FirebaseApp
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.compose.koinViewModel
import org.koin.core.context.GlobalContext.getOrNull
import org.koin.core.context.startKoin

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // 1. Принудительно инициализируем контекст Google Firebase при старте Активити
        FirebaseApp.initializeApp(this)

        // 2. Безопасно запускаем контейнер Koin
        if (getOrNull() == null) {
            startKoin {
                androidContext(this@MainActivity)
                modules(appModule)
            }
        }

        super.onCreate(savedInstanceState)
        setContent {
            // 🔥 ИСПОЛЬЗУЕМ НАШУ ТЕМУ
            GymBookingTheme(
                darkTheme = GymApplication.isDarkTheme.value
            ) {
                // Применяем цвета к системной строке состояния
                val view = LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        val window = (view.context as ComponentActivity).window
                        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !GymApplication.isDarkTheme.value
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = if (GymApplication.isDarkTheme.value) androidx.compose.ui.graphics.Color(0xFF121212) else androidx.compose.ui.graphics.Color(0xFFF5F5F5)
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "auth"
                    ) {
                        composable("auth") {
                            val authViewModel: AuthViewModel = koinViewModel()
                            AuthScreen(
                                viewModel = authViewModel,
                                onAuthSuccess = {
                                    navController.navigate("trainings") {
                                        popUpTo("auth") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("trainings") {
                            val trainingsViewModel: TrainingsViewModel = koinViewModel()
                            val bookingsViewModel: BookingsViewModel = koinViewModel()

                            TrainingsScreen(
                                viewModel = trainingsViewModel,
                                bookingsViewModel = bookingsViewModel,
                                onNavigateToBookings = {
                                    navController.navigate("bookings")
                                },
                                onLogoutSuccess = {
                                    navController.navigate("auth") {
                                        popUpTo("trainings") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("bookings") {
                            val bookingsViewModel: BookingsViewModel = koinViewModel()
                            BookingsScreen(
                                viewModel = bookingsViewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}