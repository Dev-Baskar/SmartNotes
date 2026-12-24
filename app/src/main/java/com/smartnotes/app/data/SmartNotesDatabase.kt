package com.smartnotes.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        NoteEntity::class,
        TaskEntity::class,
        HabitEntity::class,
        HabitCheckInEntity::class,
        FocusSessionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SmartNotesDatabase : RoomDatabase() {
    abstract fun smartNotesDao(): SmartNotesDao
}
