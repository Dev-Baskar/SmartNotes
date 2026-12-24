package com.smartnotes.app.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE notes ADD COLUMN folder TEXT NOT NULL DEFAULT 'Personal'")
        db.execSQL("ALTER TABLE notes ADD COLUMN tags TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE notes ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE notes ADD COLUMN reminderAt INTEGER")
        db.execSQL("ALTER TABLE tasks ADD COLUMN description TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE tasks ADD COLUMN reminderAt INTEGER")
        db.execSQL("ALTER TABLE tasks ADD COLUMN urgency INTEGER NOT NULL DEFAULT 2")
        db.execSQL("ALTER TABLE tasks ADD COLUMN importance INTEGER NOT NULL DEFAULT 2")
        db.execSQL("ALTER TABLE tasks ADD COLUMN parentId TEXT")
        db.execSQL("ALTER TABLE tasks ADD COLUMN completedAt INTEGER")
        db.execSQL("ALTER TABLE tasks ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
        db.execSQL("CREATE TABLE IF NOT EXISTS habits (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, targetPerWeek INTEGER NOT NULL, color TEXT NOT NULL, createdAt INTEGER NOT NULL, archived INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE IF NOT EXISTS habit_checkins (id TEXT NOT NULL PRIMARY KEY, habitId TEXT NOT NULL, dayStart INTEGER NOT NULL, completed INTEGER NOT NULL)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_habit_checkins_habitId_dayStart ON habit_checkins(habitId, dayStart)")
        db.execSQL("CREATE TABLE IF NOT EXISTS focus_sessions (id TEXT NOT NULL PRIMARY KEY, startedAt INTEGER NOT NULL, durationMinutes INTEGER NOT NULL, completed INTEGER NOT NULL)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_notes_folder ON notes(folder)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_notes_updatedAt ON notes(updatedAt)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_tasks_dueAt ON tasks(dueAt)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_tasks_isDone ON tasks(isDone)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_focus_sessions_startedAt ON focus_sessions(startedAt)")
    }
}
