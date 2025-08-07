package com.anton.password_gen_app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.anton.password_gen_app.data.entity.PasswordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PasswordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(password: PasswordEntity)

    @Query("SELECT * FROM passwords")
    fun getAll(): Flow<List<PasswordEntity>>

    @Delete
    suspend fun delete(password: PasswordEntity)
}
