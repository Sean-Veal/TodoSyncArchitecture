package com.sean.todosyncandroid.repository

import com.sean.todosyncandroid.datasource.RemoteDatasource
import com.sean.todosyncandroid.entity.Todo
import javax.inject.Inject
import javax.inject.Singleton

interface RemoteRepository {
    suspend fun getAllTodos(): ApiOperation<List<Todo>>
    suspend fun upsertTodo(todo: Todo): ApiOperation<Todo>
    suspend fun deleteTodo(id: Int): ApiOperation<Unit>
}

@Singleton
class RemoteRepositoryImpl @Inject constructor(
    private val datasource: RemoteDatasource
): RemoteRepository {
    override suspend fun getAllTodos(): ApiOperation<List<Todo>> {
        return safeApiCall {
            datasource.getTodos()
        }
    }

    override suspend fun upsertTodo(todo: Todo): ApiOperation<Todo> {
        return safeApiCall {
            datasource.upsertTodo(todo)
        }
    }

    override suspend fun deleteTodo(id: Int): ApiOperation<Unit> {
        return safeApiCall {
            datasource.deleteTodo(id)
        }
    }

    private inline fun <T> safeApiCall(apiCall: () -> T): ApiOperation<T> {
        return try {
            ApiOperation.Success(data = apiCall())
        } catch(e: Exception) {
            ApiOperation.Failure(e)
        }
    }
}