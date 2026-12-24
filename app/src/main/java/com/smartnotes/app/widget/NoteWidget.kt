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
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.room.Room
import com.smartnotes.app.data.NoteEntity
import com.smartnotes.app.data.SmartNotesDatabase
import com.smartnotes.app.data.MIGRATION_1_2

class NoteWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = Room.databaseBuilder(context, SmartNotesDatabase::class.java, "smartnotes.db").addMigrations(MIGRATION_1_2).build()
        val note = db.smartNotesDao().getPinnedNote()
        provideContent { NoteWidgetContent(note) }
    }
}

@Composable
private fun NoteWidgetContent(note: NoteEntity?) {
    val ink = ColorProvider(Color(0xFF382B12))
    Column(
        modifier = GlanceModifier.fillMaxSize()
            .background(ColorProvider(Color(0xFFFFE9A8)))
            .padding(14.dp),
        verticalAlignment = Alignment.Vertical.Top
    ) {
        Text(if (note == null) "Pinned note" else note.title.ifBlank { "Untitled note" },
            style = TextStyle(color = ink))
        Text(note?.content?.take(180) ?: "Pin a note in SmartNotes to see it here.",
            style = TextStyle(color = ink))
    }
}

class NoteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NoteWidget()
}
