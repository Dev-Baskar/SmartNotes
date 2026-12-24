package com.smartnotes.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF11101B)
private val Surface = Color(0xFF1D1A2B)
private val Purple = Color(0xFF9657F5)
private val Muted = Color(0xFFAAA4BE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartNotesApp() }
    }
}

@Composable
fun SmartNotesApp() {
    var selected by remember { mutableStateOf("Home") }
    var dark by remember { mutableStateOf(true) }
    val bg = if (dark) Ink else Color(0xFFF5F3FA)
    val card = if (dark) Surface else Color.White
    val fg = if (dark) Color.White else Color(0xFF211D2B)
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Purple, background = bg, surface = card)
                  else lightColorScheme(primary = Purple, background = bg, surface = card)) {
        Scaffold(containerColor = bg, bottomBar = {
            NavigationBar(containerColor = card) {
                listOf("Home", "Notes", "Tasks", "Planner", "Insights").forEach { item ->
                    NavigationBarItem(selected == item, { selected = item }, icon = {
                        Icon(when (item) {
                            "Home" -> Icons.Rounded.Home
                            "Notes" -> Icons.Rounded.EditNote
                            "Tasks" -> Icons.Rounded.CheckCircle
                            "Planner" -> Icons.Rounded.CalendarMonth
                            else -> Icons.Rounded.Insights
                        }, contentDescription = item)
                    }, label = { Text(item) })
                }
            }
        }) { padding ->
            LazyColumn(Modifier.fillMaxSize().background(bg).padding(padding),
                contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("SmartNotes", color = fg, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Text("Plan • Focus • Achieve", color = Muted, fontSize = 13.sp)
                        }
                        IconButton(onClick = { dark = !dark }) {
                            Icon(if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle theme", tint = Purple)
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Purple), shape = RoundedCornerShape(24.dp)) {
                        Column(Modifier.padding(20.dp)) {
                            Text("Your day, in focus", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            Text("Make space for what matters.", color = Color.White.copy(alpha = .8f))
                            Spacer(Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("0 / 3 tasks completed", color = Color.White, modifier = Modifier.weight(1f))
                                Text("0%", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item { Text(selected, color = fg, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                when (selected) {
                    "Home" -> {
                        item { QuickActions(card, fg) }
                        item { SectionCard("Today's tasks", "Add tasks to start building your day.", card, fg) }
                        item { SectionCard("Pinned notes", "Your important thoughts will appear here.", card, fg) }
                        item { SectionCard("Focus session", "Start a 25-minute focus session.", card, fg) }
                    }
                    "Notes" -> item { SectionCard("All notes", "Create, edit, pin and organize rich-text notes.", card, fg) }
                    "Tasks" -> item { SectionCard("Task lists", "Manage priorities, due dates and recurring tasks.", card, fg) }
                    "Planner" -> item { SectionCard("Your planner", "Calendar, agenda and priority matrix.", card, fg) }
                    else -> item { SectionCard("Your progress", "Focus time, habits and task completion trends.", card, fg) }
                }
            }
        }
    }
}

@Composable
private fun QuickActions(card: Color, fg: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("New note" to Icons.Rounded.NoteAdd, "New task" to Icons.Rounded.AddTask,
            "Voice" to Icons.Rounded.Mic, "Focus" to Icons.Rounded.Timer).forEach { (label, icon) ->
            Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(vertical = 16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(icon, contentDescription = label, tint = Purple)
                    Spacer(Modifier.height(8.dp))
                    Text(label, color = fg, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, body: String, card: Color, fg: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text(title, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(6.dp))
            Text(body, color = Muted, fontSize = 13.sp)
        }
    }
}
