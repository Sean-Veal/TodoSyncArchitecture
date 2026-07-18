package com.sean.todosyncandroid.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity
data class Todo(
    @PrimaryKey var id: Int,
    @ColumnInfo var name: String,
    @ColumnInfo var isCompleted: Boolean
)