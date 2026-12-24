package com.smartnotes.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SmartNotesDao {
    @Query("SELECT * FROM notes ORDER BY pinned DESC, updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: String)

    @Query("SELECT * FROM tasks ORDER BY isDone ASC, dueAt ASC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: String)

    @Query("UPDATE tasks SET isDone = :done, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setTaskDone(id: String, done: Boolean, updatedAt: Long = System.currentTimeMillis())
}
