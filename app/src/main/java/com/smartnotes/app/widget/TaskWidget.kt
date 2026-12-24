package com.smartnotes.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.room.Room
import com.smartnotes.app.data.SmartNotesDatabase
import com.smartnotes.app.data.MIGRATION_1_2
import com.smartnotes.app.data.TaskEntity

class TaskWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = Room.databaseBuilder(context, SmartNotesDatabase::class.java, "smartnotes.db").addMigrations(MIGRATION_1_2).build()
        val tasks = db.smartNotesDao().getUpcomingTasks()
        provideContent { TaskWidgetContent(tasks) }
    }
}

@Composable
private fun TaskWidgetContent(tasks: List<TaskEntity>) {
    val ink = ColorProvider(Color(0xFF18344C))
    Column(
        modifier = GlanceModifier.fillMaxSize()
            .background(ColorProvider(Color(0xFFDCEEFF)))
            .padding(14.dp),
        verticalAlignment = Alignment.Vertical.Top
    ) {
        Text("Today's tasks", style = TextStyle(color = ink))
        Spacer(GlanceModifier.height(8.dp))
        if (tasks.isEmpty()) {
            Text("You're all caught up.", style = TextStyle(color = ink))
        } else {
            tasks.forEach { task ->
                Text("◯  ${task.title.take(34)}", style = TextStyle(color = ink))
            }
        }
    }
}

class TaskWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TaskWidget()
}
