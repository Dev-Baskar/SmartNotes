# SmartNotes — Screen Plan

1. Onboarding: welcome, permissions, theme, optional backup.
2. Home dashboard: daily progress, quick capture, due tasks, pinned notes and focus shortcut.
3. Notes: search, folders, sorting, pinned and archived notes.
4. Rich note editor: formatted body, checklists, attachments, color, tags, reminder and widget action.
5. Tasks: Today, Upcoming and Completed; priority, due date, recurrence and subtasks.
6. Task editor: details, priority, date/time, repeat rule and reminder.
7. Planner: calendar and selected-day agenda.
8. Priority matrix: four urgency/importance quadrants.
9. Focus: Pomodoro timer and session log.
10. Habits: check-ins, streaks, weekly heatmap and reminders.
11. Insights: completion trend, focus minutes and habit consistency.
12. Quick capture: text and voice capture; convert to note or task.
13. AI assistant: summarize notes and extract action items (requires configured AI provider).
14. Widget setup: choose note/task source and appearance; launcher controls resizing.
15. Settings: appearance, notifications, offline data, backup/sync and export/import.

## Architecture
Native Kotlin + Jetpack Compose, Room offline-first persistence, Jetpack Glance home-screen widgets, WorkManager, Android notifications and DataStore. Cloud sync and AI are planned behind repository interfaces.
