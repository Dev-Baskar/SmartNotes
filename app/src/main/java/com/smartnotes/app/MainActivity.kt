@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.smartnotes.app

import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Room
import com.smartnotes.app.data.SmartNotesDatabase
import com.smartnotes.app.data.SmartNotesDao
import com.smartnotes.app.data.MIGRATION_1_2
import com.smartnotes.app.data.NoteEntity
import com.smartnotes.app.data.TaskEntity
import com.smartnotes.app.data.HabitEntity
import com.smartnotes.app.data.HabitCheckInEntity
import com.smartnotes.app.data.FocusSessionEntity
import com.smartnotes.app.data.darkThemeFlow
import com.smartnotes.app.data.setDarkTheme
import androidx.compose.ui.Modifier
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.AnimatedContent
import java.util.Calendar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import java.util.UUID
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.smartnotes.app.widget.NoteWidget
import com.smartnotes.app.widget.TaskWidget
import androidx.glance.appwidget.updateAll
import com.smartnotes.app.reminders.ReminderScheduler
import java.util.Date
import java.text.DateFormat

private val Ink = Color(0xFF11101B)
private val Panel = Color(0xFF1D1A2B)
private val Purple = Color(0xFF9657F5)
private val Muted = Color(0xFFAAA4BE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = Room.databaseBuilder(applicationContext, SmartNotesDatabase::class.java, "smartnotes.db")
            .addMigrations(MIGRATION_1_2).build()
        setContent { SmartNotesApp(database.smartNotesDao()) }
    }
}

@Composable
fun SmartNotesApp(dao: SmartNotesDao) {
    val context = LocalContext.current
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var selected by remember { mutableStateOf("Home") }
    val dark by context.darkThemeFlow.collectAsState(initial = true)
    var showNoteDialog by remember { mutableStateOf(false) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var showHabitDialog by remember { mutableStateOf(false) }
    var noteSearch by remember { mutableStateOf("") }
    val todayStart = remember { Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis }
    var plannerDate by remember { mutableStateOf(todayStart) }
    var showPlannerCalendar by remember { mutableStateOf(false) }
    val plannerDateState = rememberDatePickerState(initialSelectedDateMillis = plannerDate)
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    val notes by dao.observeNotes().collectAsState(initial = emptyList())
    val tasks by dao.observeTasks().collectAsState(initial = emptyList())
    val habits by dao.observeHabits().collectAsState(initial = emptyList())
    val checkIns by dao.observeCheckInsForDay(todayStart).collectAsState(initial = emptyList())
    val totalFocus by dao.observeTotalFocusMinutes().collectAsState(initial = 0)
    var habitStreaks by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    LaunchedEffect(habits) {
        val calculated = mutableMapOf<String, Int>()
        habits.forEach { habit ->
            val completedDays = dao.observeHabitHistory(habit.id).first().filter { it.completed }.map { it.dayStart }.toSet()
            val cursor = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                if (!completedDays.contains(timeInMillis)) add(Calendar.DAY_OF_YEAR, -1)
            }
            var streak = 0
            while (completedDays.contains(cursor.timeInMillis)) {
                streak++
                cursor.add(Calendar.DAY_OF_YEAR, -1)
            }
            calculated[habit.id] = streak
        }
        habitStreaks = calculated
    }
    LaunchedEffect(notes, tasks) {
        NoteWidget().updateAll(context)
        TaskWidget().updateAll(context)
    }
    val scope = rememberCoroutineScope()
    val bg = if (dark) Ink else Color(0xFFF5F3FA)
    val card = if (dark) Panel else Color.White
    val fg = if (dark) Color.White else Color(0xFF211D2B)
    var seconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && seconds > 0) {
            delay(1000)
            if (seconds == 1) {
                seconds = 0
                dao.saveFocusSession(FocusSessionEntity(
                    id = UUID.randomUUID().toString(),
                    startedAt = System.currentTimeMillis() - 25L * 60L * 1000L,
                    durationMinutes = 25,
                    completed = true
                ))
                running = false
            } else {
                seconds--
            }
        }
    }

    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Purple, background = bg, surface = card)
        else lightColorScheme(primary = Purple, background = bg, surface = card)) {
        Scaffold(containerColor = bg, bottomBar = {
            NavigationBar(containerColor = card) {
                listOf("Home", "Notes", "Tasks", "Planner", "Habits", "Insights").forEach { item ->
                    NavigationBarItem(selected == item, { selected = item }, icon = {
                        Icon(when (item) {
                            "Home" -> Icons.Rounded.Home
                            "Notes" -> Icons.Rounded.EditNote
                            "Tasks" -> Icons.Rounded.CheckCircle
                            "Planner" -> Icons.Rounded.CalendarMonth
                            "Habits" -> Icons.Rounded.Favorite
                            else -> Icons.Rounded.Insights
                        }, contentDescription = item)
                    }, label = { Text(item) })
                }
            }
        }) { padding ->
            LazyColumn(Modifier.fillMaxSize().background(bg).padding(padding),
                contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("SmartNotes", color = fg, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Text("Plan • Focus • Achieve", color = Muted, fontSize = 13.sp)
                        }
                        IconButton(onClick = { scope.launch { context.setDarkTheme(!dark) } }) {
                            Icon(if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle theme", tint = Purple)
                        }
                    }
                }
                when (selected) {
                    "Home" -> {
                        item {
                            Column(
                                Modifier.fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF4F46E5))),
                                        RoundedCornerShape(24.dp)
                                    )
                                    .padding(20.dp)
                            ) {
                                Text("Your day, in focus", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(8.dp))
                                Text("Make space for what matters.", color = Color.White.copy(alpha = .82f))
                                Spacer(Modifier.height(16.dp))
                                val done = tasks.count { it.isDone }
                                Text("$done / ${tasks.size} tasks completed", color = Color.White)
                                Spacer(Modifier.height(8.dp))
                                Box(Modifier.fillMaxWidth().height(6.dp).background(Color.White.copy(alpha = .25f), RoundedCornerShape(8.dp))) {
                                    Box(Modifier.fillMaxWidth(if (tasks.isEmpty()) 0f else done.toFloat() / tasks.size).height(6.dp)
                                        .background(Color.White, RoundedCornerShape(8.dp)))
                                }
                            }
                        }
                        item { QuickActions(card, fg, { showNoteDialog = true }, { showTaskDialog = true }, { selected = "Focus" }) }
                        item { SectionTitle("Today's tasks", fg) }
                        items(tasks.filter { !it.isDone }.take(4), key = { it.id }) { task ->
                            TaskRow(task, card, fg, { checked -> scope.launch { updateTaskCompletion(context, dao, task, checked) } },
                                { scope.launch { dao.deleteTask(task.id) } })
                        }
                        item { SectionTitle("Pinned notes", fg) }
                        items(notes.filter { it.pinned }.take(3), key = { it.id }) { note ->
                            NoteRow(note, card, fg, { editingNote = note; showNoteDialog = true },
                                { scope.launch { dao.deleteNote(note.id) } })
                        }
                        item { FocusCard(card, fg, seconds, running, { running = !running }, {
                            running = false; seconds = 25 * 60
                        }) }
                    }
                    "Notes" -> {
                        item { PageHeader("Your notes", "Capture ideas and keep important thoughts.", fg) }
                        item {
                            OutlinedTextField(
                                value = noteSearch,
                                onValueChange = { noteSearch = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                placeholder = { Text("Search notes") }
                            )
                        }
                        item { Button(onClick = { editingNote = null; showNoteDialog = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(8.dp)); Text("Create note")
                        } }
                        if (notes.isEmpty()) item { EmptyCard("No notes yet", "Create your first note.", card, fg) }
                        items(notes.filter { it.title.contains(noteSearch, ignoreCase = true) || it.content.contains(noteSearch, ignoreCase = true) || it.tags.contains(noteSearch, ignoreCase = true) || it.folder.contains(noteSearch, ignoreCase = true) }, key = { it.id }) { note ->
                            NoteRow(note, card, fg, { editingNote = note; showNoteDialog = true },
                                { scope.launch { dao.deleteNote(note.id) } })
                        }
                    }
                    "Tasks" -> {
                        item { PageHeader("Tasks & priorities", "Keep your next actions clear.", fg) }
                        item { Button(onClick = { showTaskDialog = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(8.dp)); Text("Add task")
                        } }
                        if (tasks.isEmpty()) item { EmptyCard("Nothing on your list", "Add a task to get started.", card, fg) }
                        items(tasks, key = { it.id }) { task ->
                            TaskRow(task, card, fg, { checked -> scope.launch { updateTaskCompletion(context, dao, task, checked) } },
                                { scope.launch { dao.deleteTask(task.id) } })
                        }
                    }
                    "Planner" -> {
                        item { PageHeader("Planner & priority matrix", "Choose what deserves your attention first.", fg) }
                        item {
                            OutlinedButton(onClick = { showPlannerCalendar = true }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Rounded.CalendarMonth, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Calendar · " + DateFormat.getDateInstance(DateFormat.FULL).format(Date(plannerDate)))
                            }
                        }
                        item { SectionTitle("SCHEDULED FOR THIS DAY", fg) }
                        items(tasks.filter { !it.isDone && it.dueAt != null && isSameDay(it.dueAt, plannerDate) }, key = { "calendar-${it.id}" }) { task ->
                            TaskRow(task, card, fg, { checked -> scope.launch { updateTaskCompletion(context, dao, task, checked) } },
                                { scope.launch { dao.deleteTask(task.id) } })
                        }
                        item { SectionTitle("DO FIRST  ·  Urgent & important", fg) }
                        items(tasks.filter { !it.isDone && it.urgency >= 2 && it.importance >= 2 }, key = { it.id }) { task ->
                            TaskRow(task, card, fg, { checked -> scope.launch { updateTaskCompletion(context, dao, task, checked) } },
                                { scope.launch { dao.deleteTask(task.id) } })
                        }
                        item { SectionTitle("SCHEDULE  ·  Important, not urgent", fg) }
                        items(tasks.filter { !it.isDone && it.urgency < 2 && it.importance >= 2 }, key = { it.id }) { task ->
                            TaskRow(task, card, fg, { checked -> scope.launch { updateTaskCompletion(context, dao, task, checked) } },
                                { scope.launch { dao.deleteTask(task.id) } })
                        }
                        item { SectionTitle("DELEGATE  ·  Urgent, less important", fg) }
                        items(tasks.filter { !it.isDone && it.urgency >= 2 && it.importance < 2 }, key = { it.id }) { task ->
                            TaskRow(task, card, fg, { checked -> scope.launch { updateTaskCompletion(context, dao, task, checked) } },
                                { scope.launch { dao.deleteTask(task.id) } })
                        }
                        item { SectionTitle("LATER  ·  Neither urgent nor important", fg) }
                        items(tasks.filter { !it.isDone && it.urgency < 2 && it.importance < 2 }, key = { it.id }) { task ->
                            TaskRow(task, card, fg, { checked -> scope.launch { updateTaskCompletion(context, dao, task, checked) } },
                                { scope.launch { dao.deleteTask(task.id) } })
                        }
                        item { Text("COMPLETED", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        items(tasks.filter { it.isDone }, key = { it.id }) { task ->
                            TaskRow(task, card, fg, { checked -> scope.launch { updateTaskCompletion(context, dao, task, checked) } },
                                { scope.launch { dao.deleteTask(task.id) } })
                        }
                    }
                    "Habits" -> {
                        item { PageHeader("Daily habits", "Build consistency, one check-in at a time.", fg) }
                        item { Button(onClick = { showHabitDialog = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(8.dp)); Text("Create habit")
                        } }
                        if (habits.isEmpty()) item { EmptyCard("Start a small routine", "Add a habit and check it off each day.", card, fg) }
                        items(habits, key = { it.id }) { habit ->
                            val checked = checkIns.any { it.habitId == habit.id && it.completed }
                            Card(modifier = Modifier.fillMaxWidth().animateContentSize(), colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(18.dp)) {
                                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = checked, onCheckedChange = { value ->
                                        scope.launch {
                                            if (value) dao.saveCheckIn(HabitCheckInEntity(UUID.randomUUID().toString(), habit.id, todayStart))
                                            else dao.removeCheckIn(habit.id, todayStart)
                                        }
                                    })
                                    Column(Modifier.weight(1f)) {
                                        Text(habit.title, color = fg, fontWeight = FontWeight.SemiBold)
                                        Text(if (checked) "Completed today" else "Not completed yet", color = Muted, fontSize = 12.sp)
                                        Text("${habitStreaks[habit.id] ?: 0}-day streak", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    IconButton(onClick = { scope.launch { dao.archiveHabit(habit.id) } }) {
                                        Icon(Icons.Rounded.DeleteOutline, "Archive habit", tint = Muted)
                                    }
                                }
                            }
                        }
                        item { Text("${checkIns.count { it.completed }} of ${habits.size} habits completed today", color = Muted) }
                    }
                    "Insights" -> {
                        item { PageHeader("Your progress", "A simple view of your productivity.", fg) }
                        item { StatCard("Tasks completed", "${tasks.count { it.isDone }} / ${tasks.size}", card, fg) }
                        item { StatCard("Notes captured", notes.size.toString(), card, fg) }
                        item { StatCard("Tasks remaining", tasks.count { !it.isDone }.toString(), card, fg) }
                        item { StatCard("Habits checked in today", "${checkIns.count { it.completed }} / ${habits.size}", card, fg) }
                        item { StatCard("Focus minutes completed", totalFocus.toString(), card, fg) }
                        item { Text("Keep showing up. Small steps add up.", color = Muted) }
                    }
                    else -> {
                        item { PageHeader("Focus timer", "Work in a focused 25-minute session.", fg) }
                        item { FocusCard(card, fg, seconds, running, { running = !running }, {
                            running = false; seconds = 25 * 60
                        }) }
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        NoteEditor(editingNote, dark, onDismiss = { showNoteDialog = false; editingNote = null }) { title, body, pinned, folder, tags ->
            scope.launch {
                val old = editingNote
                dao.saveNote(NoteEntity(id = old?.id ?: UUID.randomUUID().toString(),
                    title = title, content = body, pinned = pinned, folder = folder, tags = tags, updatedAt = System.currentTimeMillis()))
                showNoteDialog = false
                editingNote = null
            }
        }
    }
    if (showTaskDialog) {
        TaskEditor(dark, onDismiss = { showTaskDialog = false }) { title, priority, urgency, importance, dueAt, recurrence ->
            scope.launch {
                val taskId = UUID.randomUUID().toString()
                val reminderAt = dueAt?.let { date ->
                    Calendar.getInstance().apply {
                        timeInMillis = date
                        set(Calendar.HOUR_OF_DAY, 9)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                }
                dao.saveTask(TaskEntity(
                    id = taskId,
                    title = title,
                    priority = priority,
                    urgency = urgency,
                    importance = importance,
                    dueAt = dueAt,
                    reminderAt = reminderAt,
                    recurrenceRule = recurrence
                ))
                reminderAt?.let {
                    if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    ReminderScheduler.schedule(context, taskId, title, "Your task is due today.", it)
                }
                showTaskDialog = false
            }
        }
    }
    if (showPlannerCalendar) {
        DatePickerDialog(
            onDismissRequest = { showPlannerCalendar = false },
            confirmButton = {
                TextButton(onClick = { plannerDate = plannerDateState.selectedDateMillis ?: plannerDate; showPlannerCalendar = false }) { Text("Select day") }
            },
            dismissButton = { TextButton(onClick = { showPlannerCalendar = false }) { Text("Cancel") } }
        ) { DatePicker(state = plannerDateState) }
    }
    if (showHabitDialog) {
        HabitEditor(onDismiss = { showHabitDialog = false }) { title ->
            scope.launch {
                dao.saveHabit(HabitEntity(id = UUID.randomUUID().toString(), title = title))
                showHabitDialog = false
            }
        }
    }
}

@Composable
private fun QuickActions(card: Color, fg: Color, newNote: () -> Unit, newTask: () -> Unit, focus: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(Triple("New note", Icons.Rounded.NoteAdd, newNote),
            Triple("New task", Icons.Rounded.AddTask, newTask),
            Triple("Focus", Icons.Rounded.Timer, focus)).forEach { (label, icon, action) ->
            Card(Modifier.weight(1f).clickable { action() }, colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(vertical = 16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(icon, contentDescription = label, tint = Purple)
                    Spacer(Modifier.height(8.dp)); Text(label, color = fg, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, fg: Color) {
    Text(title, color = fg, fontSize = 18.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun PageHeader(title: String, subtitle: String, fg: Color) {
    Column {
        Text(title, color = fg, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun NoteRow(note: NoteEntity, card: Color, fg: Color, edit: () -> Unit, delete: () -> Unit) {
    Card(modifier = Modifier.animateContentSize(), colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().clickable { edit() }.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(note.title.ifBlank { "Untitled note" }, color = fg, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f))
                if (note.pinned) Icon(Icons.Rounded.PushPin, null, tint = Purple, modifier = Modifier.size(17.dp))
                IconButton(onClick = delete) { Icon(Icons.Rounded.DeleteOutline, "Delete note", tint = Muted) }
            }
            if (note.folder.isNotBlank()) Text(note.folder, color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(note.content, color = Muted, fontSize = 13.sp, maxLines = 3)
            if (note.tags.isNotBlank()) Text(note.tags, color = Muted, fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
private fun TaskRow(task: TaskEntity, card: Color, fg: Color, toggle: (Boolean) -> Unit, delete: () -> Unit) {
    Card(modifier = Modifier.animateContentSize(), colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = task.isDone, onCheckedChange = toggle)
            Column(Modifier.weight(1f).padding(vertical = 12.dp)) {
                Text(task.title, color = fg, fontWeight = FontWeight.Medium)
                Text(buildString {
                    append(when (task.priority) { 3 -> "High priority"; 1 -> "Low priority"; else -> "Normal priority" })
                    task.dueAt?.let { append("  •  "); append(DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(it))) }
                    task.recurrenceRule?.let { append("  •  "); append(if (it == "DAILY") "Daily" else "Weekly") }
                }, color = Muted, fontSize = 11.sp)
            }
            IconButton(onClick = delete) { Icon(Icons.Rounded.DeleteOutline, "Delete task", tint = Muted) }
        }
    }
}

@Composable
private fun FocusCard(card: Color, fg: Color, seconds: Int, running: Boolean, toggle: () -> Unit, reset: () -> Unit) {
    Card(modifier = Modifier.animateContentSize(), colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("POMODORO FOCUS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            AnimatedContent(targetState = seconds, label = "timer") { remaining ->
                Text(String.format("%02d:%02d", remaining / 60, remaining % 60), color = fg, fontSize = 42.sp, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = toggle) { Text(if (running) "Pause" else "Start focus") }
                OutlinedButton(onClick = reset) { Text("Reset") }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, card: Color, fg: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Muted); Text(value, color = fg, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyCard(title: String, body: String, card: Color, fg: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(22.dp)) {
            Text(title, color = fg, fontWeight = FontWeight.SemiBold)
            Text(body, color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun NoteEditor(note: NoteEntity?, dark: Boolean, onDismiss: () -> Unit,
                       onSave: (String, String, Boolean, String, String) -> Unit) {
    var title by remember(note?.id) { mutableStateOf(note?.title ?: "") }
    var body by remember(note?.id) { mutableStateOf(note?.content ?: "") }
    var pinned by remember(note?.id) { mutableStateOf(note?.pinned ?: false) }
    var folder by remember(note?.id) { mutableStateOf(note?.folder ?: "Personal") }
    var tags by remember(note?.id) { mutableStateOf(note?.tags ?: "") }
    val speechCapture = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) body = if (body.isBlank()) spoken else "$body\n$spoken"
    }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (note == null) "New note" else "Edit note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { body = if (body.isBlank()) "**bold text**" else "**$body**" }) { Text("B") }
                    TextButton(onClick = { body = if (body.isBlank()) "_italic text_" else "_${body}_" }) { Text("I") }
                    TextButton(onClick = { body += "\n• " }) { Text("• List") }
                    TextButton(onClick = { body += "\n- [ ] " }) { Text("☐ Check") }
                }
                OutlinedTextField(body, { body = it }, label = { Text("Write your note") },
                    minLines = 5, maxLines = 9)
                OutlinedButton(onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your note")
                    }
                    try { speechCapture.launch(intent) } catch (_: Exception) { }
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Mic, null); Spacer(Modifier.width(8.dp)); Text("Capture with voice")
                }
                OutlinedTextField(folder, { folder = it }, label = { Text("Folder") }, singleLine = true)
                OutlinedTextField(tags, { tags = it }, label = { Text("Tags (comma separated)") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(pinned, { pinned = it }); Text("Pin this note")
                }
            }
        }, confirmButton = { TextButton(onClick = { if (title.isNotBlank() || body.isNotBlank()) onSave(title, body, pinned, folder, tags) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskEditor(dark: Boolean, onDismiss: () -> Unit, onSave: (String, Int, Int, Int, Long?, String?) -> Unit) {
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableIntStateOf(2) }
    var urgency by remember { mutableIntStateOf(2) }
    var importance by remember { mutableIntStateOf(2) }
    var dueAt by remember { mutableStateOf<Long?>(null) }
    var recurrence by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val dateState = rememberDatePickerState(initialSelectedDateMillis = dueAt)
    AlertDialog(onDismissRequest = onDismiss, title = { Text("New task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Task name") }, singleLine = true)
                Text("Priority")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1 to "Low", 2 to "Normal", 3 to "High").forEach { (value, label) ->
                        FilterChip(selected = priority == value, onClick = { priority = value }, label = { Text(label) })
                    }
                }
                Text("Urgency")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1 to "Low", 2 to "Medium", 3 to "High").forEach { (value, label) ->
                        FilterChip(selected = urgency == value, onClick = { urgency = value }, label = { Text(label) })
                    }
                }
                Text("Importance")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1 to "Low", 2 to "Medium", 3 to "High").forEach { (value, label) ->
                        FilterChip(selected = importance == value, onClick = { importance = value }, label = { Text(label) })
                    }
                }
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.CalendarMonth, null)
                    Spacer(Modifier.width(8.dp))
                    Text(dueAt?.let { DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(it)) } ?: "Add due date & reminder")
                }
                Text("Repeat")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = recurrence == null, onClick = { recurrence = null }, label = { Text("Never") })
                    FilterChip(selected = recurrence == "DAILY", onClick = { recurrence = "DAILY" }, label = { Text("Daily") })
                    FilterChip(selected = recurrence == "WEEKLY", onClick = { recurrence = "WEEKLY" }, label = { Text("Weekly") })
                }
            }
        }, confirmButton = { TextButton(onClick = { if (title.isNotBlank()) onSave(title, priority, urgency, importance, dueAt, recurrence) }) { Text("Add task") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { dueAt = dateState.selectedDateMillis; showDatePicker = false }) { Text("Set date") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = dateState) }
    }
}




private fun isSameDay(timestamp: Long?, selectedDay: Long): Boolean {
    if (timestamp == null) return false
    val a = Calendar.getInstance().apply { timeInMillis = timestamp }
    val b = Calendar.getInstance().apply { timeInMillis = selectedDay }
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}

private suspend fun updateTaskCompletion(
    context: android.content.Context,
    dao: SmartNotesDao,
    task: TaskEntity,
    done: Boolean
) {
    dao.setTaskDone(task.id, done)
    if (done && task.recurrenceRule != null) {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = task.dueAt ?: System.currentTimeMillis()
            if (task.recurrenceRule == "DAILY") add(Calendar.DAY_OF_YEAR, 1)
            else add(Calendar.WEEK_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nextId = UUID.randomUUID().toString()
        val nextDue = calendar.timeInMillis
        val nextTask = task.copy(
            id = nextId,
            isDone = false,
            dueAt = nextDue,
            reminderAt = nextDue,
            completedAt = null,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        dao.saveTask(nextTask)
        ReminderScheduler.schedule(context, nextId, task.title, "Your recurring task is due today.", nextDue)
    }
}

@Composable
private fun HabitEditor(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var title by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New habit") },
        text = { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Habit name") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { if (title.isNotBlank()) onSave(title.trim()) }) { Text("Create") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
