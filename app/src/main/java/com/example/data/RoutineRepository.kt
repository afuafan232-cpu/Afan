package com.example.data

import kotlinx.coroutines.flow.Flow

class RoutineRepository(private val routineDao: RoutineDao) {
    fun getTasksForDate(dateString: String): Flow<List<RoutineTask>> =
        routineDao.getTasksForDate(dateString)

    suspend fun insertTask(task: RoutineTask) =
        routineDao.insertTask(task)

    suspend fun deleteTask(taskId: Long) =
        routineDao.deleteTask(taskId)

    suspend fun updateTaskCompletion(taskId: Long, isCompleted: Boolean) =
        routineDao.updateTaskCompletion(taskId, isCompleted)

    fun getDiaryForDate(dateString: String): Flow<DiaryLog?> =
        routineDao.getDiaryForDate(dateString)

    fun getAllDiaryLogs(): Flow<List<DiaryLog>> =
        routineDao.getAllDiaryLogs()

    fun getAllTasks(): Flow<List<RoutineTask>> =
        routineDao.getAllTasks()

    suspend fun deleteDiaryLog(dateString: String) =
        routineDao.deleteDiaryLog(dateString)

    suspend fun insertOrUpdateDiary(diary: DiaryLog) =
        routineDao.insertOrUpdateDiary(diary)
}
