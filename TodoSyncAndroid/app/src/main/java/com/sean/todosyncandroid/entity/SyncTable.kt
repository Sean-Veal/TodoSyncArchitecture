package com.sean.todosyncandroid.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters

@Entity
@TypeConverters(SyncStatusConverter::class)
data class SyncTable(
    @PrimaryKey var id: Int,
    @ColumnInfo var name: String,
    @ColumnInfo var isCompleted: Boolean,
    @ColumnInfo(defaultValue = "") var status: SyncStatus
)

enum class SyncStatus {
    CREATED,
    UPDATED,
    DELETED,
    SYNCED
}

class SyncStatusConverter {
    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String {
        return status.name
    }

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus {
        return SyncStatus.valueOf(value)
    }
}
