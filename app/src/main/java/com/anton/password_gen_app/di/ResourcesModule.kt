package com.anton.password_gen_app.di

import com.anton.password_gen_app.data.local.dao.ResourcesProvider
import com.anton.password_gen_app.data.local.dao.ResourcesProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ResourcesModule {
    @Binds
    abstract fun bindResourcesProvider(impl: ResourcesProviderImpl): ResourcesProvider
}
