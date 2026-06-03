package com.example.gymbooking.presentation.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymbooking.domain.model.Booking
import com.example.gymbooking.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingsScreen(
    viewModel: BookingsViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.bookingsState.collectAsState()
    val showDialog = remember { mutableStateOf(false) }
    val selectedBookingId = remember { mutableStateOf<Int?>(null) }

    // Диалог подтверждения отмены
    if (showDialog.value && selectedBookingId.value != null) {
        AlertDialog(
            onDismissRequest = { showDialog.value = false },
            title = { Text("Отмена записи", fontWeight = FontWeight.Bold, color = FitnessTextWhite) },
            text = { Text("Вы точно хотите отменить запись на эту тренировку?", color = FitnessTextGrey) },
            containerColor = FitnessCardBg,
            confirmButton = {
                Button(
                    onClick = {
                        val bookingId = selectedBookingId.value ?: return@Button
                        showDialog.value = false
                        viewModel.cancelBooking(bookingId) {
                            // ✅ После успешной отмены закрываем диалог
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FitnessErrorRed)
                ) {
                    Text("Да, отменить", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog.value = false }) {
                    Text("Нет", fontWeight = FontWeight.Bold, color = FitnessNeonGreen)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мои записи", color = FitnessTextWhite, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Назад", color = FitnessNeonGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FitnessBlack)
            )
        },
        containerColor = FitnessBlack
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues).background(FitnessBlack)) {
            when (val s = state) {
                is BookingsState.Loading -> CircularProgressIndicator(color = FitnessNeonGreen, modifier = Modifier.align(Alignment.Center))
                is BookingsState.Empty -> Text("Вы еще не записались ни на одну тренировку", color = FitnessTextGrey, modifier = Modifier.align(Alignment.Center))
                is BookingsState.Error -> Text(s.message, color = FitnessErrorRed, modifier = Modifier.align(Alignment.Center))
                is BookingsState.Success -> {
                    if (s.bookings.isEmpty()) {
                        Text("У вас пока нет активных записей", color = FitnessTextGrey, modifier = Modifier.align(Alignment.Center))
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item { Spacer(modifier = Modifier.height(8.dp)) }

                            items(s.bookings) { booking ->
                                val isCanceled = booking.status == "отменён" || booking.status == "cancelled"

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = FitnessCardBg)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Запись №${booking.id}", style = MaterialTheme.typography.titleMedium, color = FitnessTextWhite)

                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        color = if (isCanceled) FitnessErrorRed.copy(alpha = 0.15f) else FitnessNeonGreen.copy(alpha = 0.15f),
                                                        shape = RoundedCornerShape(6.dp)
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = if (isCanceled) "ОТМЕНЕНА" else "АКТИВНА",
                                                    color = if (isCanceled) FitnessErrorRed else FitnessNeonGreen,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("ID Тренировки: ${booking.trainingId}", style = MaterialTheme.typography.bodyMedium, color = FitnessTextGrey)
                                        Text("Дата брони: ${booking.bookedAt.replace("T", " ")}", style = MaterialTheme.typography.bodySmall, color = FitnessTextGrey)

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                            if (!isCanceled) {
                                                Button(
                                                    onClick = {
                                                        selectedBookingId.value = booking.id
                                                        showDialog.value = true
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = FitnessErrorRed),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Text("ОТМЕНИТЬ ЗАПИСЬ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                            } else {
                                                TextButton(
                                                    onClick = {
                                                        viewModel.deleteBookingFromList(booking.id) {
                                                            // После удаления обновляем список
                                                        }
                                                    }
                                                ) {
                                                    Text("УДАЛИТЬ ИЗ СПИСКА 🗑️", color = FitnessTextGrey, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                    }
                }
            }
        }
    }
}