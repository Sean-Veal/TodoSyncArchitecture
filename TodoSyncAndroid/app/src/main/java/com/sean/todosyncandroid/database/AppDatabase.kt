package com.sean.todosyncandroid.database

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sean.todosyncandroid.dao.SyncDao
import com.sean.todosyncandroid.dao.TodoDao
import com.sean.todosyncandroid.entity.SyncTable
import com.sean.todosyncandroid.entity.Todo

@Database(entities = [Todo::class, SyncTable::class],
    version = 2
)
abstract class AppDatabase: RoomDatabase() {

    abstract fun todoDao(): TodoDao
    abstract fun syncDao(): SyncDao
}