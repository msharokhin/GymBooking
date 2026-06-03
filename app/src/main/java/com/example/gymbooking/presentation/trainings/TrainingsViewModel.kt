package com.example.gymbooking.presentation.trainings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymbooking.GymApplication
import com.example.gymbooking.domain.model.Training
import com.example.gymbooking.domain.usecase.BookTrainingUseCase
import com.example.gymbooking.domain.usecase.DeleteTrainingUseCase
import com.example.gymbooking.domain.usecase.GetTrainingsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TrainingsViewModel(
    private val getTrainingsUseCase: GetTrainingsUseCase,
    private val bookTrainingUseCase: BookTrainingUseCase,
    private val deleteTrainingUseCase: DeleteTrainingUseCase
) : ViewModel() {

    private val _trainingsState = MutableStateFlow<TrainingsState>(TrainingsState.Loading)
    val trainingsState: StateFlow<TrainingsState> = _trainingsState

    // 🔥 СОСТОЯНИЕ ДЛЯ ТЕМЫ
    private val _isDarkTheme = MutableStateFlow(GymApplication.isDarkTheme.value)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // 🔥 ИСТОРИЯ ПОИСКА
    private val _searchHistory = MutableStateFlow<List<String>>(emptyList())
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    init {
        loadTrainings()
        loadSearchHistory()
        loadThemePreference()
    }

    fun loadTrainings() {
        _trainingsState.value = TrainingsState.Loading
        viewModelScope.launch {
            getTrainingsUseCase()
                .onSuccess { list ->
                    _trainingsState.value = TrainingsState.Success(list)
                }
                .onFailure { err ->
                    _trainingsState.value = TrainingsState.Error(err.localizedMessage ?: "Ошибка загрузки")
                }
        }
    }

    fun bookTraining(trainingId: Int) {
        viewModelScope.launch {
            bookTrainingUseCase(trainingId)
                .onSuccess {
                    loadTrainings()
                }
                .onFailure { err ->
                    _trainingsState.value = TrainingsState.Error(err.localizedMessage ?: "Ошибка")
                }
        }
    }

    fun deleteTraining(trainingId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            deleteTrainingUseCase(trainingId)
                .onSuccess {
                    loadTrainings()
                    onSuccess()
                }
                .onFailure { err ->
                    _trainingsState.value = TrainingsState.Error(err.localizedMessage ?: "Ошибка удаления")
                }
        }
    }

    // 🔥 ПЕРЕКЛЮЧЕНИЕ ТЕМЫ (С СОХРАНЕНИЕМ)
    fun toggleTheme() {
        val newTheme = !_isDarkTheme.value
        _isDarkTheme.value = newTheme
        GymApplication.isDarkTheme.value = newTheme
        viewModelScope.launch {
            GymApplication.settingsDataStore.saveTheme(newTheme)
        }
    }

    // 🔥 ДОБАВЛЕНИЕ ЗАПРОСА В ИСТОРИЮ
    fun addToSearchHistory(query: String) {
        if (query.isBlank()) return

        val currentHistory = _searchHistory.value.toMutableList()
        currentHistory.remove(query)
        currentHistory.add(0, query)
        val limitedHistory = currentHistory.take(10)
        _searchHistory.value = limitedHistory

        viewModelScope.launch {
            GymApplication.settingsDataStore.saveSearchHistory(limitedHistory)
        }
    }

    // 🔥 ОЧИСТКА ИСТОРИИ ПОИСКА
    fun clearSearchHistory() {
        _searchHistory.value = emptyList()
        viewModelScope.launch {
            GymApplication.settingsDataStore.saveSearchHistory(emptyList())
        }
    }

    // 🔥 ЗАГРУЗКА ИСТОРИИ ИЗ DataStore
    private fun loadSearchHistory() {
        viewModelScope.launch {
            GymApplication.settingsDataStore.getSearchHistory().collect { history ->
                _searchHistory.value = history
            }
        }
    }

    // 🔥 ЗАГРУЗКА ПРЕДПОЧТЕНИЙ ТЕМЫ
    private fun loadThemePreference() {
        viewModelScope.launch {
            GymApplication.settingsDataStore.getTheme().collect { isDark ->
                _isDarkTheme.value = isDark
                GymApplication.isDarkTheme.value = isDark
            }
        }
    }
}

sealed interface TrainingsState {
    object Loading : TrainingsState
    data class Success(val trainings: List<Training>) : TrainingsState
    data class Error(val message: String) : TrainingsState
}