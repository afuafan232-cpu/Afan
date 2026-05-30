package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DiaryLog
import com.example.data.RoutineRepository
import com.example.data.RoutineTask
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class RoutineViewModel(private val repository: RoutineRepository) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    val selectedDate = MutableStateFlow(LocalDate.now().format(dateFormatter))

    @OptIn(ExperimentalCoroutinesApi::class)
    val tasks: StateFlow<List<RoutineTask>> = selectedDate
        .flatMapLatest { date -> repository.getTasksForDate(date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val diary: StateFlow<DiaryLog?> = selectedDate
        .flatMapLatest { date -> repository.getDiaryForDate(date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allDiaries: StateFlow<List<DiaryLog>> = repository.getAllDiaryLogs()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allTasks: StateFlow<List<RoutineTask>> = repository.getAllTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun setDate(date: LocalDate) {
        selectedDate.value = date.format(dateFormatter)
    }

    fun changeDate(offsetDays: Long) {
        val current = LocalDate.parse(selectedDate.value, dateFormatter)
        val newDate = current.plusDays(offsetDays)
        selectedDate.value = newDate.format(dateFormatter)
    }

    fun addTask(title: String, hour: Int, minute: Int, description: String = "") {
        viewModelScope.launch {
            val task = RoutineTask(
                dateString = selectedDate.value,
                startHour = hour,
                startMinute = minute,
                title = title,
                description = description,
                isCompleted = false
            )
            repository.insertTask(task)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun toggleTask(taskId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateTaskCompletion(taskId, isCompleted)
        }
    }

    fun saveDiary(summary: String, winOfTheDay: String) {
        viewModelScope.launch {
            val entry = DiaryLog(
                dateString = selectedDate.value,
                summary = summary,
                winOfTheDay = winOfTheDay
            )
            repository.insertOrUpdateDiary(entry)
        }
    }

    fun deleteDiaryLog(dateString: String) {
        viewModelScope.launch {
            repository.deleteDiaryLog(dateString)
        }
    }

    fun populateDefaultTemplate() {
        viewModelScope.launch {
            val date = selectedDate.value
            val defaults = listOf(
                RoutineTask(dateString = date, startHour = 7, startMinute = 0, title = "Morning Meditation & Stretch", description = "Calming begin to the day"),
                RoutineTask(dateString = date, startHour = 8, startMinute = 30, title = "Healthy Breakfast", description = "High protein meal"),
                RoutineTask(dateString = date, startHour = 9, startMinute = 0, title = "Deep Focus Work Session", description = "No distractions, 90 mins"),
                RoutineTask(dateString = date, startHour = 12, startMinute = 0, title = "Lunch & Walk", description = "Get fresh air and hydrate"),
                RoutineTask(dateString = date, startHour = 14, startMinute = 0, title = "Afternoon Project Focus", description = "Review plans and execute"),
                RoutineTask(dateString = date, startHour = 17, startMinute = 30, title = "Light Exercise / Jog", description = "Stretch and move"),
                RoutineTask(dateString = date, startHour = 19, startMinute = 0, title = "Dinner & Family Time", description = "Decompress and connect"),
                RoutineTask(dateString = date, startHour = 21, startMinute = 30, title = "Read & Micro-Diary Reflection", description = "Unplug screen time")
            )
            for (task in defaults) {
                repository.insertTask(task)
            }
        }
    }
}

class RoutineViewModelFactory(private val repository: RoutineRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RoutineViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RoutineViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
