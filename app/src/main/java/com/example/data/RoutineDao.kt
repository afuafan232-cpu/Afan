package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    // Tasks
    @Query("SELECT * FROM routine_tasks WHERE dateString = :dateString ORDER BY startHour ASC, startMinute ASC")
    fun getTasksForDate(dateString: String): Flow<List<RoutineTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: RoutineTask)

    @Query("DELETE FROM routine_tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: Long)

    @Query("UPDATE routine_tasks SET isCompleted = :isCompleted WHERE id = :taskId")
    suspend fun updateTaskCompletion(taskId: Long, isCompleted: Boolean)

    // Diary Logs
    @Query("SELECT * FROM diary_logs WHERE dateString = :dateString LIMIT 1")
    fun getDiaryForDate(dateString: String): Flow<DiaryLog?>

    @Query("SELECT * FROM diary_logs ORDER BY dateString DESC")
    fun getAllDiaryLogs(): Flow<List<DiaryLog>>

    @Query("SELECT * FROM routine_tasks ORDER BY dateString DESC")
    fun getAllTasks(): Flow<List<RoutineTask>>

    @Query("DELETE FROM diary_logs WHERE dateString = :dateString")
    suspend fun deleteDiaryLog(dateString: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateDiary(diary: DiaryLog)
}
