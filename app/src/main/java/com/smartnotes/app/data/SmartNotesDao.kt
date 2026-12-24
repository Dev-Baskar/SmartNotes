package com.smartnotes.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SmartNotesDao {
    @Query("SELECT * FROM notes WHERE archived = 0 ORDER BY pinned DESC, updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE archived = 1 ORDER BY updatedAt DESC")
    fun observeArchivedNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getNote(id: String): NoteEntity?

    @Query("SELECT * FROM notes WHERE pinned = 1 AND archived = 0 ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getPinnedNote(): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: String)

    @Query("UPDATE notes SET archived = :archived, updatedAt = :now WHERE id = :id")
    suspend fun archiveNote(id: String, archived: Boolean, now: Long = System.currentTimeMillis())

    @Query("SELECT * FROM tasks ORDER BY isDone ASC, dueAt IS NULL, dueAt ASC, priority DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE dueAt BETWEEN :from AND :to ORDER BY dueAt ASC")
    fun observeTasksBetween(from: Long, to: Long): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTask(task: TaskEntity)

    @Query("SELECT * FROM tasks WHERE isDone = 0 ORDER BY dueAt IS NULL, dueAt ASC, priority DESC LIMIT 5")
    suspend fun getUpcomingTasks(): List<TaskEntity>

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: String)

    @Query("UPDATE tasks SET isDone = :done, completedAt = :completedAt, updatedAt = :completedAt WHERE id = :id")
    suspend fun setTaskDone(id: String, done: Boolean, completedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM habits WHERE archived = 0 ORDER BY createdAt DESC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveHabit(habit: HabitEntity)

    @Query("UPDATE habits SET archived = 1 WHERE id = :id")
    suspend fun archiveHabit(id: String)

    @Query("SELECT * FROM habit_checkins WHERE dayStart = :dayStart")
    fun observeCheckInsForDay(dayStart: Long): Flow<List<HabitCheckInEntity>>

    @Query("SELECT * FROM habit_checkins WHERE habitId = :habitId ORDER BY dayStart DESC")
    fun observeHabitHistory(habitId: String): Flow<List<HabitCheckInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCheckIn(checkIn: HabitCheckInEntity)

    @Query("DELETE FROM habit_checkins WHERE habitId = :habitId AND dayStart = :dayStart")
    suspend fun removeCheckIn(habitId: String, dayStart: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFocusSession(session: FocusSessionEntity)

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC")
    fun observeFocusSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT COALESCE(SUM(durationMinutes), 0) FROM focus_sessions WHERE completed = 1")
    fun observeTotalFocusMinutes(): Flow<Int>
}
