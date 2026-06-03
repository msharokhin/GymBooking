package com.example.gymbooking.presentation.trainings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gymbooking.domain.model.Training
import com.example.gymbooking.ui.theme.*
import com.example.gymbooking.presentation.bookings.BookingsViewModel
import com.example.gymbooking.presentation.bookings.BookingsState
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingsScreen(
    viewModel: TrainingsViewModel,
    bookingsViewModel: BookingsViewModel,
    onNavigateToBookings: () -> Unit,
    onLogoutSuccess: () -> Unit
) {
    val state by viewModel.trainingsState.collectAsStateWithLifecycle()
    val bookingsState by bookingsViewModel.bookingsState.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme

    var searchQuery by remember { mutableStateOf("") }
    var showSearchHistory by remember { mutableStateOf(false) }
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var showPasswordDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showDeleteTrainingDialog by remember { mutableStateOf<Int?>(null) }
    var newPassword by remember { mutableStateOf("") }

    val filteredTrainings = if (searchQuery.isBlank()) {
        (state as? TrainingsState.Success)?.trainings ?: emptyList()
    } else {
        (state as? TrainingsState.Success)?.trainings?.filter { training ->
            training.gymName.contains(searchQuery, ignoreCase = true) ||
                    training.trainerName.contains(searchQuery, ignoreCase = true)
        } ?: emptyList()
    }

    val bookedTrainingIds = remember(bookingsState) {
        if (bookingsState is BookingsState.Success) {
            (bookingsState as BookingsState.Success).bookings.map { it.trainingId }.toSet()
        } else {
            emptySet()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadTrainings()
        bookingsViewModel.loadBookings()
    }

    // Диалог смены пароля
    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text("Смена пароля", fontWeight = FontWeight.Bold, color = Color.White) },
            text = {
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Новый пароль", color = Color.White) },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        focusedLabelColor = colors.primary,
                        cursorColor = colors.primary,
                        unfocusedContainerColor = colors.surface,
                        focusedContainerColor = colors.surface,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            },
            containerColor = Color.Black,
            confirmButton = {
                Button(
                    onClick = {
                        val user = FirebaseAuth.getInstance().currentUser
                        user?.updatePassword(newPassword)?.addOnCompleteListener { task ->
                            if (task.isSuccessful) showPasswordDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = Color.White)
                ) { Text("Сохранить", fontWeight = FontWeight.Bold, color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showPasswordDialog = false }) { Text("Отмена", color = Color.White) } }
        )
    }

    // Диалог удаления аккаунта
    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("Удаление профиля", fontWeight = FontWeight.Bold, color = Color.White) },
            text = { Text("Вы точно хотите безвозвратно удалить свой аккаунт? Все ваши бронирования будут стерты.", color = Color.White) },
            containerColor = colors.surface,
            confirmButton = {
                Button(
                    onClick = {
                        val user = FirebaseAuth.getInstance().currentUser
                        user?.delete()?.addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                showDeleteAccountDialog = false
                                onLogoutSuccess()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Red, contentColor = Color.White)
                ) { Text("Да, удалить", fontWeight = FontWeight.Bold, color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showDeleteAccountDialog = false }) { Text("Нет", color = Color.White) } }
        )
    }

    // Диалог удаления тренировки
    if (showDeleteTrainingDialog != null) {
        AlertDialog(
            onDismissRequest = { showDeleteTrainingDialog = null },
            title = { Text("Удалить тренировку?", fontWeight = FontWeight.Bold, color = Color.White) },
            text = { Text("Это действие удалит тренировку и все записи на неё. Отменить нельзя.", color = Color.White) },
            containerColor = colors.surface,
            confirmButton = {
                Button(
                    onClick = {
                        val trainingId = showDeleteTrainingDialog ?: return@Button
                        viewModel.deleteTraining(trainingId) {
                            showDeleteTrainingDialog = null
                            bookingsViewModel.loadBookings()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Red)
                ) { Text("Удалить", fontWeight = FontWeight.Bold, color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteTrainingDialog = null }) {
                    Text("Отмена", color = Color.White)
                }
            }
        )
    }

    // Боковое меню
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = colors.surface,
                drawerContentColor = colors.onSurface,
                modifier = Modifier.width(300.dp).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(24.dp))

                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(colors.surfaceVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Аватар",
                            tint = colors.primary,
                            modifier = Modifier.size(54.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = FirebaseAuth.getInstance().currentUser?.email ?: "Спортсмен GYM",
                        color = Color.Black,  // ← было Color.White
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "Статус: PRO Клубный", color = colors.primary, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))

                    Spacer(modifier = Modifier.height(44.dp))

                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = null,
                                tint = colors.primary
                            )
                        },
                        label = { Text(if (isDarkTheme) "Темная тема" else "Светлая тема", fontWeight = FontWeight.Medium, color = Color.Black) },
                        selected = false,
                        onClick = { viewModel.toggleTheme() },
                        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                    )

                    NavigationDrawerItem(
                        icon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = colors.primary) },
                        label = { Text("Сменить пароль", fontWeight = FontWeight.Medium, color = Color.Black) },
                        selected = false,
                        onClick = { showPasswordDialog = true },
                        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                    )

                    NavigationDrawerItem(
                        icon = { Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = Red) },
                        label = { Text("Удалить аккаунт", color = Red, fontWeight = FontWeight.Medium) },
                        selected = false,
                        onClick = { showDeleteAccountDialog = true },
                        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    NavigationDrawerItem(
                        icon = { Icon(imageVector = Icons.Default.Close, contentDescription = null, tint = colors.primary) },
                        label = { Text("ВЫЙТИ ИЗ ПРОФИЛЯ", fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp, color = Color.Black) },
                        selected = false,
                        onClick = {
                            FirebaseAuth.getInstance().signOut()
                            scope.launch { drawerState.close() }
                            onLogoutSuccess()
                        },
                        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = colors.surfaceVariant.copy(alpha = 0.5f))
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("РАСПИСАНИЕ", fontWeight = FontWeight.Black, letterSpacing = 1.sp, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Меню профиля", tint = colors.primary)
                        }
                    },
                    actions = {
                        Button(
                            onClick = onNavigateToBookings,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceVariant, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) { Text("Мои записи", fontWeight = FontWeight.Bold, color = Color.White) }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(paddingValues)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    SearchBar(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { newQuery ->
                            searchQuery = newQuery
                            if (newQuery.isNotBlank()) {
                                viewModel.addToSearchHistory(newQuery)
                            }
                        },
                        onClear = {
                            searchQuery = ""
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        },
                        onFocusChanged = { hasFocus ->
                            showSearchHistory = hasFocus && searchQuery.isBlank() && searchHistory.isNotEmpty()
                        },
                        searchHistory = searchHistory,
                        onHistoryItemClick = { historyItem ->
                            searchQuery = historyItem
                            showSearchHistory = false
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            viewModel.addToSearchHistory(historyItem)
                        },
                        onClearHistory = {
                            viewModel.clearSearchHistory()
                            showSearchHistory = false
                        }
                    )

                    when (val s = state) {
                        is TrainingsState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = colors.primary)
                            }
                        }
                        is TrainingsState.Error -> {
                            PlaceholderError(
                                message = s.message,
                                onRetry = { viewModel.loadTrainings() }
                            )
                        }
                        is TrainingsState.Success -> {
                            if (filteredTrainings.isEmpty()) {
                                if (searchQuery.isNotBlank()) {
                                    PlaceholderNoResults()
                                } else {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("Нет доступных тренировок", color = Color.White)
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    item { Spacer(modifier = Modifier.height(8.dp)) }
                                    items(filteredTrainings) { training ->
                                        val isBooked = bookedTrainingIds.contains(training.id)
                                        TrainingItem(
                                            training = training,
                                            isBooked = isBooked,
                                            onBookClick = {
                                                viewModel.bookTraining(training.id)
                                                bookingsViewModel.loadBookings()
                                            },
                                            onDeleteClick = { showDeleteTrainingDialog = training.id }
                                        )
                                    }
                                    item { Spacer(modifier = Modifier.height(16.dp)) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 🔥 ФУНКЦИЯ TRAININGITEM - ВСЕ БУКВЫ БЕЛЫЕ
@Composable
fun TrainingItem(
    training: Training,
    isBooked: Boolean,
    onBookClick: () -> Unit,
    onDeleteClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.DarkGray)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = training.gymName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Инструктор: ${training.trainerName}",
                        fontSize = 14.sp,
                        color = Color.White,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Удалить тренировку",
                        tint = Red
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "⏱️ Время нач.: ${training.dateTime.replace("T", "  ")}",
                fontSize = 14.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))
            val hasSlots = training.availableSlots > 0

            Text(
                text = if (isBooked) "Вы уже записаны"
                else if (hasSlots) "Доступно мест: ${training.availableSlots} / ${training.capacity}"
                else "Все места заняты",
                fontSize = 13.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBookClick,
                    enabled = hasSlots && !isBooked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBooked) Color.Gray else Color(0xFF00E676),
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray,
                        disabledContentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(
                        text = if (isBooked) "ЗАПИСАН ✓"
                        else if (hasSlots) "ЗАПИСАТЬСЯ"
                        else "МЕСТ НЕТ",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}