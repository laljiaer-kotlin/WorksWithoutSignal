package com.workswithoutsignal.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import com.workswithoutsignal.data.local.VisitDao
import com.workswithoutsignal.data.local.VisitDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VisitDatabase =
        Room.databaseBuilder(context, VisitDatabase::class.java, "field-visits.db").build()

    @Provides
    fun provideVisitDao(database: VisitDatabase): VisitDao = database.visitDao()
}
