# SmartNotes

A native Android productivity app built with Kotlin, Jetpack Compose, Room, Jetpack Glance and WorkManager.

## Implemented in the current development build

- Offline Room storage for notes, tasks, habits, check-ins and focus sessions, with a versioned migration.
- Notes with create/edit/delete, pinning, folders, tags, search and Markdown-style formatting shortcuts.
- Speech-to-text capture in the note editor through Android's speech recognition activity.
- Tasks with completion checkboxes, priority, urgency, importance, due dates, reminders and daily/weekly recurrence.
- Eisenhower priority matrix and a selectable-day planner.
- WorkManager notifications for task reminders.
- Daily habit check-ins and consecutive-day streak calculation.
- 25-minute Pomodoro timer with completed-session logging.
- Productivity overview for tasks, notes, habits and focus minutes.
- Persistent light/dark theme preference using DataStore.
- Resizable Android home-screen note and task widgets backed by Room data.
- Animated timer transitions, expanding cards and a gradient dashboard.

## Integrations that still require setup

- AI note assistant: needs a configured AI provider and API credentials.
- Cloud backup and cross-device sync: needs a cloud backend/account configuration.
- Rich-text editing is currently a basic Markdown-shortcut editor; a full WYSIWYG editor and interactive checklists inside notes remain to be completed.
- Voice capture currently converts speech to text; it does not save raw audio recordings.

## Build

Pushes to `main` trigger the GitHub Actions workflow to build a debug APK. Check the Actions tab for the latest build and artifact.
