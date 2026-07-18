package com.sean.todosyncandroid.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sean.todosyncandroid.entity.Todo

@Composable
fun TodoView(todo: Todo, onDelete: (Todo) -> Unit, onUpdate: (Todo) -> Unit) {
    var isCompleted by remember { mutableStateOf(todo.isCompleted) }
    val swipeToDismissBoxState = rememberSwipeToDismissBoxState()
    SwipeToDismissBox(swipeToDismissBoxState, backgroundContent = {
        when(swipeToDismissBoxState.dismissDirection) {
            SwipeToDismissBoxValue.StartToEnd -> {}
            SwipeToDismissBoxValue.EndToStart -> {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove Item",
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Red)
                        .wrapContentSize(Alignment.CenterEnd)
                        .padding(12.dp),
                    tint = Color.White
                )
            }
            SwipeToDismissBoxValue.Settled -> {}
        }
    }, enableDismissFromStartToEnd = false, onDismiss = { onDelete(todo) }) {
        Row(
            modifier = Modifier
                .fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.2f),
                Arrangement.SpaceAround
            ) {
                Text(todo.id.toString(), color = MaterialTheme.colorScheme.primary)
                Text(todo.name, color = MaterialTheme.colorScheme.primary)
            }
            Switch(checked = isCompleted, onCheckedChange = {
                isCompleted = it
                todo.isCompleted = it
                onUpdate(todo)
            })
        }
    }
}

@Preview
@Composable
fun TodoView_Preview() {
    TodoView(todo = Todo(id = 1, name = "Dang", isCompleted = true), onDelete = {}, onUpdate = {})
}