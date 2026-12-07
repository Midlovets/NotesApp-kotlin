package com.example.notesapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.notesapp.data.dao.CategoryDao
import com.example.notesapp.data.dao.NoteDao
import com.example.notesapp.data.dao.PendingDeleteDao
import com.example.notesapp.data.dao.UserDao
import com.example.notesapp.data.entity.CategoryEntity
import com.example.notesapp.data.entity.NoteEntity
import com.example.notesapp.data.entity.PendingDeleteEntity
import com.example.notesapp.data.entity.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        NoteEntity::class,
        PendingDeleteEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun noteDao(): NoteDao
    abstract fun pendingDeleteDao(): PendingDeleteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val DEFAULT_CATEGORIES = listOf(
            "Загальне", "Навчання", "Робота", "Особисте"
        )

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "notes_app.db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        populateCategories()
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        populateCategories()
                    }

                    private fun populateCategories() {
                        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                            val database = INSTANCE
                            database?.categoryDao()?.insertAll(
                                DEFAULT_CATEGORIES.map { CategoryEntity(name = it) }
                            )
                        }
                    }
                }).build().also { INSTANCE = it }
            }
        }
    }
}
