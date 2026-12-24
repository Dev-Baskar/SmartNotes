package com.smartnotes.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "notes", indices = [Index("folder"), Index("updatedAt")])
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val color: String = "lavender",
    val pinned: Boolean = false,
    val folder: String = "Personal",
    val tags: String = "",
    val archived: Boolean = false,
    val reminderAt: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks", indices = [Index("dueAt"), Index("isDone")])
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    val isDone: Boolean = false,
    val dueAt: Long? = null,
    val reminderAt: Long? = null,
    val priority: Int = 2,
    val urgency: Int = 2,
    val importance: Int = 2,
    val recurrenceRule: String? = null,
    val parentId: String? = null,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val title: String,
    val targetPerWeek: Int = 7,
    val color: String = "purple",
    val createdAt: Long = System.currentTimeMillis(),
    val archived: Boolean = false
)

@Entity(tableName = "habit_checkins", indices = [Index(value = ["habitId", "dayStart"], unique = true)])
data class HabitCheckInEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val dayStart: Long,
    val completed: Boolean = true
)

@Entity(tableName = "focus_sessions", indices = [Index("startedAt")])
data class FocusSessionEntity(
    @PrimaryKey val id: String,
    val startedAt: Long,
    val durationMinutes: Int,
    val completed: Boolean
)
