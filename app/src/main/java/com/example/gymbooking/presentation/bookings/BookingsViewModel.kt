package com.example.gymbooking.presentation.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymbooking.domain.model.Booking
import com.example.gymbooking.domain.usecase.GetMyBookingsUseCase
import com.example.gymbooking.domain.repository.GymRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookingsViewModel(
    private val getMyBookingsUseCase: GetMyBookingsUseCase
) : ViewModel(), KoinComponent {

    private val gymRepository: GymRepository by inject()

    private val _bookingsState = MutableStateFlow<BookingsState>(BookingsState.Loading)
    val bookingsState: StateFlow<BookingsState> = _bookingsState

    init {
        loadBookings()
    }

    fun loadBookings() {
        _bookingsState.value = BookingsState.Loading
        viewModelScope.launch {
            getMyBookingsUseCase()
                .onSuccess { list ->
                    if (list.isEmpty()) {
                        _bookingsState.value = BookingsState.Empty
                    } else {
                        _bookingsState.value = BookingsState.Success(list.reversed())
                    }
                }
                .onFailure { err ->
                    _bookingsState.value = BookingsState.Error(err.localizedMessage ?: "Ошибка")
                }
        }
    }

    // 🔥 ИСПРАВЛЕННАЯ ОТМЕНА БРОНИРОВАНИЯ
    fun cancelBooking(bookingId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = gymRepository.cancelBooking(bookingId)
            if (result.isSuccess) {
                loadBookings()  // ✅ Обновляем список
                onSuccess()
            } else {
                _bookingsState.value = BookingsState.Error(
                    result.exceptionOrNull()?.localizedMessage ?: "Ошибка отмены"
                )
            }
        }
    }

    fun deleteBookingFromList(bookingId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = gymRepository.deleteTraining(bookingId)
            if (result.isSuccess) {
                loadBookings()  // ✅ Обновляем список
                onSuccess()
            } else {
                _bookingsState.value = BookingsState.Error(
                    result.exceptionOrNull()?.localizedMessage ?: "Ошибка удаления"
                )
            }
        }
    }
}

sealed interface BookingsState {
    object Loading : BookingsState
    object Empty : BookingsState
    data class Success(val bookings: List<Booking>) : BookingsState
    data class Error(val message: String) : BookingsState
}