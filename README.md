# SmartNotes

SmartNotes is a native Android productivity app built with Kotlin, Jetpack Compose, Room and Jetpack Glance.

## Current milestone
This repository is being initialized with the Android starter architecture:
- Compose navigation shell: Home, Notes, Tasks, Planner and Insights
- Room persistence foundation for notes and tasks
- Native Android home-screen note and task widgets (Jetpack Glance)
- Light/dark theme foundation

## Project status
This is an early starter milestone, not a completed production app. Widget editing and database-backed widget updates, reminders, habits, Pomodoro, AI assistance and cloud synchronization remain future implementation work.

See [SCREEN_PLAN.md](SCREEN_PLAN.md) for the planned screens and feature scope.


## Build
A GitHub Actions workflow builds a debug APK on pushes to `main`. See the Actions tab for the latest run.
