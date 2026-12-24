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

class TaskWidget : GlanceAppWidget() {
    @Composable
    override fun Content() {
        Column(
            modifier = GlanceModifier.fillMaxSize().background(Color(0xFFDCEEFF)).cornerRadius(18.dp).padding(14.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.Vertical.Top
        ) {
            Text("Today's tasks", style = TextStyle(color = ColorProvider(Color(0xFF18344C))))
            Spacer(GlanceModifier.height(8.dp))
            Text("◯  Plan the day", style = TextStyle(color = ColorProvider(Color(0xFF18344C))))
            Text("◯  Finish one priority", style = TextStyle(color = ColorProvider(Color(0xFF18344C))))
            Text("◯  Review notes", style = TextStyle(color = ColorProvider(Color(0xFF18344C))))
        }
    }
}

class TaskWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TaskWidget()
}
