package com.smartnotes.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [NoteEntity::class, TaskEntity::class], version = 1, exportSchema = true)
abstract class SmartNotesDatabase : RoomDatabase() {
    abstract fun smartNotesDao(): SmartNotesDao
}
