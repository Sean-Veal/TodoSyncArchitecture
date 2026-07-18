package com.sean.todosyncandroid.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.sean.todosyncandroid.entity.SyncTable

@Dao
interface SyncDao {
    @Query("SELECT * FROM SYNCTABLE")
    fun getAll(): List<SyncTable>
    @Upsert
    suspend fun upsertAll(vararg syncTable: SyncTable)

    @Delete
    suspend fun delete(syncTable: SyncTable)

}