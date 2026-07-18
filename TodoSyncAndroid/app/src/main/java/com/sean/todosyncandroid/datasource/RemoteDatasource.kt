package com.sean.todosyncandroid.datasource

import com.sean.todosyncandroid.entity.Todo
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface  RemoteDatasource {
    @GET(".")
    suspend fun getTodos(): List<Todo>

    @GET("{id}")
    suspend fun getTodoById(
        @Path("id") id: Int
    ): Todo

    @PUT(".")
    suspend fun upsertTodo(
        @Body todo: Todo
    ): Todo

    @DELETE("{id}")
    suspend fun deleteTodo(
        @Path("id") id: Int
    )
}