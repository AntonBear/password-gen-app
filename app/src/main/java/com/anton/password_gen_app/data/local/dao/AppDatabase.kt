package com.anton.password_gen_app.data.local.dao

import androidx.room.Database
import androidx.room.RoomDatabase
import com.anton.password_gen_app.data.entity.PasswordEntity

@Database(
    entities = [PasswordEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun passwordDao(): PasswordDao
}
