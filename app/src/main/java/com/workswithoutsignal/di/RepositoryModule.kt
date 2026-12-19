package com.workswithoutsignal.di

import com.workswithoutsignal.data.repository.OfflineVisitRepository
import com.workswithoutsignal.domain.repository.VisitRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton
    abstract fun bindVisitRepository(implementation: OfflineVisitRepository): VisitRepository
}
