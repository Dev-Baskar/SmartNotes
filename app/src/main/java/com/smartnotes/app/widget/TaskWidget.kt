package com.smartnotes.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.unit.dp

class TaskWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            TaskWidgetContent()
        }
    }
}

@Composable
private fun TaskWidgetContent() {
    val textColor = ColorProvider(Color(0xFF18344C))
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFFDCEEFF)))
            .padding(14.dp),
        verticalAlignment = Alignment.Vertical.Top
    ) {
        Text("Today's tasks", style = TextStyle(color = textColor))
        Spacer(GlanceModifier.height(8.dp))
        Text("◯  Plan the day", style = TextStyle(color = textColor))
        Text("◯  Finish one priority", style = TextStyle(color = textColor))
        Text("◯  Review notes", style = TextStyle(color = textColor))
    }
}

class TaskWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TaskWidget()
}
