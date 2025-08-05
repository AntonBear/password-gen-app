package com.anton.password_gen_app.di

import android.content.Context
import androidx.room.Room
import com.anton.password_gen_app.data.local.dao.PasswordDao
import com.anton.password_gen_app.data.local.dao.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "password_db"
        )
        .fallbackToDestructiveMigration(true)
        .build()
    }

    @Provides
    fun providePasswordDao(db: AppDatabase): PasswordDao = db.passwordDao()
}
