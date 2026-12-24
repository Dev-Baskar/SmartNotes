package com.smartnotes.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val color: String = "lavender",
    val pinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val isDone: Boolean = false,
    val dueAt: Long? = null,
    val priority: Int = 2,
    val recurrenceRule: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
