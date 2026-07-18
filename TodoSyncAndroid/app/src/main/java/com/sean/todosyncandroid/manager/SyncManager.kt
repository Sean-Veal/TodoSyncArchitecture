package com.sean.todosyncandroid.manager

import android.util.Log
import com.sean.todosyncandroid.dao.SyncDao
import com.sean.todosyncandroid.entity.SyncStatus
import com.sean.todosyncandroid.entity.Todo
import com.sean.todosyncandroid.repository.RemoteRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds

@Singleton
class SyncManager @Inject constructor(
    private val repo: RemoteRepository,
    private val syncDao: SyncDao,
    private val scope: CoroutineScope
) {

    private var job: Job? = null

    fun start() {
        job = scope.launch {
            while (currentCoroutineContext().isActive) {
                try {
                    sync()
                } catch (e: Exception) {
                    Log.e("SyncManager", "Sync failed", e)
                }

                delay(5.seconds)
            }
        }
    }

    fun stop() {
        job?.cancel()
    }

    private suspend fun sync() {
        val syncList = syncDao.getAll()
        if (syncList.isEmpty()) return
        syncList.forEach {  syncData ->
            var sync = syncData
            val todo = Todo(syncData.id, syncData.name, syncData.isCompleted)
            Log.i("SyncManager", "sync started")
            when(syncData.status) {
                SyncStatus.SYNCED -> {}
                SyncStatus.CREATED, SyncStatus.UPDATED -> {
                    Log.i("SyncManager", "upsert")
                    sync.status = SyncStatus.SYNCED
                    repo.upsertTodo(todo)
                    syncDao.upsertAll(sync)
                }
                SyncStatus.DELETED -> {
                    Log.i("SyncManager", "deleted")
                    sync.status = SyncStatus.SYNCED
                    repo.deleteTodo(todo.id)
                    syncDao.upsertAll(sync)
                }
            }
        }
    }
}