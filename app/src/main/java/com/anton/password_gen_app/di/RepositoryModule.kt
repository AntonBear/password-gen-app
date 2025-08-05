package com.anton.password_gen_app.di

import com.anton.password_gen_app.data.repository.PasswordRepository
import com.anton.password_gen_app.data.repository.PasswordRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindPasswordRepository(
        impl: PasswordRepositoryImpl,
    ): PasswordRepository
}
