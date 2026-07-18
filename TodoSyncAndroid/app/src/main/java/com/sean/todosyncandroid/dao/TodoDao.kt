package com.sean.todosyncandroid.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sean.todosyncandroid.entity.Todo
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM todo")
    fun getAll(): Flow<List<Todo>>

    @Query("SELECT * FROM todo WHERE id = :todoId")
    fun getById(todoId: Int): Todo

    @Insert
    suspend fun insertAll(vararg todos: Todo)

    @Delete
    suspend fun delete(todo: Todo)

    @Update
    suspend fun updateAll(vararg todos: Todo)
}