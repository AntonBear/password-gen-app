package com.anton.password_gen_app.data.repository

import com.anton.password_gen_app.data.local.dao.PasswordDao
import com.anton.password_gen_app.data.entity.PasswordEntity
import com.anton.password_gen_app.data.local.dao.model.Password
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface PasswordRepository {
    suspend fun insert(password: Password)
    suspend fun getAll(): Flow<List<Password>>
    suspend fun delete(password: Password)
}

class PasswordRepositoryImpl @Inject constructor(
    private val dao: PasswordDao,
) : PasswordRepository {
    override suspend fun insert(password: Password) {
        dao.insert(
            PasswordEntity(
                value = password.value,
                entropy = password.entropy,
                source = password.source,
                charSet = password.charSet
            )
        )
    }

    override suspend fun getAll(): Flow<List<Password>> {
        return dao.getAll()
            .map { entities ->
                entities.map { entity ->
                    Password(
                        id = entity.id,
                        value = entity.value,
                        entropy = entity.entropy,
                        source = entity.source,
                        charSet = entity.charSet
                    )
                }
            }
    }

    override suspend fun delete(password: Password) {
        dao.delete(
            PasswordEntity(
                id = password.id,
                value = password.value,
                entropy = password.entropy,
                source = password.source,
                charSet = password.charSet
            )
        )
    }
}
