package com.sean.todosyncandroid.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sean.todosyncandroid.dao.SyncDao
import com.sean.todosyncandroid.dao.TodoDao
import com.sean.todosyncandroid.entity.SyncStatus
import com.sean.todosyncandroid.entity.SyncTable
import com.sean.todosyncandroid.entity.Todo
import com.sean.todosyncandroid.repository.RemoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TodoListViewModel @Inject constructor(
    private val todoDao: TodoDao,
    private val syncDao: SyncDao,
    private val repo: RemoteRepository
) : ViewModel() {
    val todoList: StateFlow<List<Todo>> =
        todoDao.getAll()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun onAppear() = viewModelScope.launch {
        val todoResponse = repo.getAllTodos()
        val tag = "Todo Request"
    }

    fun onSubmit(todo: Todo) {
        viewModelScope.launch {
            todoDao.insertAll(todo)
            syncDao.upsertAll(SyncTable(todo.id, todo.name, todo.isCompleted, SyncStatus.CREATED))
        }
    }

    fun onUpdate(todo: Todo) {
        viewModelScope.launch {
            todoDao.updateAll(todo)
            syncDao.upsertAll(SyncTable(todo.id, todo.name, todo.isCompleted, SyncStatus.UPDATED))
        }
    }

    fun onDelete(todo: Todo) {
        viewModelScope.launch {
            todoDao.delete(todo)
            syncDao.upsertAll(SyncTable(todo.id, todo.name, todo.isCompleted, SyncStatus.DELETED))
        }
    }

}