package com.smartnotes.app.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.glance.*
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.smartnotes.app.MainActivity

class NoteWidget : GlanceAppWidget() {
    @Composable
    override fun Content() {
        Column(
            modifier = GlanceModifier.fillMaxSize().background(Color(0xFFFFE9A8)).cornerRadius(18.dp).padding(14.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.Vertical.Top
        ) {
            Text("Pinned note", style = TextStyle(color = ColorProvider(Color(0xFF382B12))))
            Spacer(GlanceModifier.height(8.dp))
            Text("Tap to open SmartNotes and edit this note.",
                style = TextStyle(color = ColorProvider(Color(0xFF382B12))))
        }
    }
}

class NoteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NoteWidget()
}
