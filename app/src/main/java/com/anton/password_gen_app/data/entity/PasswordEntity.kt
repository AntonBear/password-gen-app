package com.anton.password_gen_app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.anton.password_gen_app.data.local.dao.model.SourceType

@Entity(tableName = "passwords")
data class PasswordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val value: String,
    val entropy: Double,
    val source: SourceType,
    val charSet: String? = null,
)
