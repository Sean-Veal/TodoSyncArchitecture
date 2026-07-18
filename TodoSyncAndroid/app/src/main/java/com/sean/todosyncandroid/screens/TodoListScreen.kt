package com.sean.todosyncandroid.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.sean.todosyncandroid.components.TodoView
import com.sean.todosyncandroid.viewmodels.TodoListViewModel
import androidx.compose.runtime.collectAsState

@Composable
fun TodoListScreen(
    viewModel: TodoListViewModel,
    modifier: Modifier
)
{
    val viewState = viewModel.todoList.collectAsState()
    LaunchedEffect(viewState) {
        viewModel.onAppear()
    }
    Column(modifier = modifier) {
        val todoList = viewState.value.toList()
        if (todoList.isEmpty()) {
            Text("Please add a todo")
        } else {
            todoList.forEachIndexed { index, todo ->
                TodoView(todo = todo, onDelete = {
                    viewModel.onDelete(it)
                }, onUpdate = {
                    viewModel.onUpdate(it)
                })
                if (index < todoList.lastIndex) {
                    HorizontalDivider()
                }
            }
        }
    }
}