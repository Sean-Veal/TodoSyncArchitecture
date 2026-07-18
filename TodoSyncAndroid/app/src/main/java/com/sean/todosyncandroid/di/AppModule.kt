package com.sean.todosyncandroid.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sean.todosyncandroid.dao.SyncDao
import com.sean.todosyncandroid.dao.TodoDao
import com.sean.todosyncandroid.database.AppDatabase
import com.sean.todosyncandroid.datasource.RemoteDatasource
import com.sean.todosyncandroid.repository.RemoteRepository
import com.sean.todosyncandroid.repository.RemoteRepositoryImpl
import com.sean.todosyncandroid.util.Constants
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton
import retrofit2.create

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE synctable ADD COLUMN status TEXT NOT NULL DEFAULT ''"
                )
            }
        }
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "todo.db"
        ).addMigrations(MIGRATION_1_2).build()
    }

    @Provides
    @Singleton
    fun provideTodoDao(
        database: AppDatabase
    ) : TodoDao {
        return database.todoDao()
    }

    @Provides
    @Singleton
    fun provideSyncDao(
        database: AppDatabase
    ) : SyncDao {
        return database.syncDao()
    }

    @Singleton
    @Provides
    fun provideRemoteDatasource(): RemoteDatasource {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        return Retrofit.Builder()
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .baseUrl(Constants.BASE_URL)
            .build()
            .create<RemoteDatasource>()
    }

    @Singleton
    @Provides
    fun provideRepository(
        datasource: RemoteDatasource
    ): RemoteRepository {
        return RemoteRepositoryImpl(datasource)
    }

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun todoDao(): TodoDao
}