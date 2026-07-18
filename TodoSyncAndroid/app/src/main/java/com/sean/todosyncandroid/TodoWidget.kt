package com.sean.todosyncandroid

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.util.Log
import android.widget.RemoteViews
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.BackgroundModifier
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.Switch
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextDefaults
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.sean.todosyncandroid.dao.TodoDao
import com.sean.todosyncandroid.di.WidgetEntryPoint
import com.sean.todosyncandroid.entity.Todo
import dagger.hilt.android.EntryPointAccessors
import javax.inject.Inject

/**
 * Implementation of App Widget functionality.
 */
class TodoWidgetReceiver: GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodoWidget()
}

val TodoKey = ActionParameters.Key<Int>("todoId")

class TodoWidget: GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        ).todoDao()

        provideContent {
            val todos by dao.getAll().collectAsState(initial = emptyList())
            MyContent(todos)
        }
    }

    @Composable
    private fun MyContent(todos: List<Todo>) {
        Column(modifier = GlanceModifier
            .fillMaxSize()
            .background(Color.Magenta)
        ) {
            todos.forEach { todo ->
                TodoRow(todo)
            }
        }
    }

    @Composable
    private fun TodoRow(todo: Todo) {
        Row(
            modifier =
            GlanceModifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Text(todo.name, style = TextStyle(color = androidx.glance.color.ColorProvider(Color.White, Color.White)))
            Switch(checked = todo.isCompleted, onCheckedChange = actionRunCallback<ToggleCallback>(
                actionParametersOf(TodoKey to todo.id)
            ))
        }
    }
}

class ToggleCallback: ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val dao = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        ).todoDao()
        val id = parameters[TodoKey] ?: return
        val todo = dao.getById(id)
        todo.isCompleted = !todo.isCompleted
        dao.updateAll(todo)
        TodoWidget().update(context, glanceId)
    }
}
//class TodoWidget : AppWidgetProvider() {
//    override fun onUpdate(
//        context: Context,
//        appWidgetManager: AppWidgetManager,
//        appWidgetIds: IntArray
//    ) {
//        // There may be multiple widgets active, so update all of them
//        for (appWidgetId in appWidgetIds) {
//            updateAppWidget(context, appWidgetManager, appWidgetId)
//        }
//    }
//
//    override fun onEnabled(context: Context) {
//        // Enter relevant functionality for when the first widget is created
//    }
//
//    override fun onDisabled(context: Context) {
//        // Enter relevant functionality for when the last widget is disabled
//    }
//}
//
//internal fun updateAppWidget(
//    context: Context,
//    appWidgetManager: AppWidgetManager,
//    appWidgetId: Int
//) {
//    val widgetText = context.getString(R.string.appwidget_text)
//    // Construct the RemoteViews object
//    val views = RemoteViews(context.packageName, R.layout.todo_widget)
//    views.setTextViewText(R.id.appwidget_text, widgetText)
//
//    // Instruct the widget manager to update the widget
//    appWidgetManager.updateAppWidget(appWidgetId, views)
//}