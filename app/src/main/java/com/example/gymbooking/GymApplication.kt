package com.example.gymbooking

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import com.example.gymbooking.data.local.SettingsDataStore
import com.example.gymbooking.di.appModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class GymApplication : Application() {

    companion object {
        lateinit var settingsDataStore: SettingsDataStore
        val isDarkTheme = mutableStateOf(true)
    }

    override fun onCreate() {
        super.onCreate()

        settingsDataStore = SettingsDataStore(this)

        // Загружаем сохраненную тему
        CoroutineScope(Dispatchers.IO).launch {
            settingsDataStore.getTheme().collect { isDark ->
                isDarkTheme.value = isDark
            }
        }

        startKoin {
            androidContext(this@GymApplication)
            modules(appModule)
        }
    }
}