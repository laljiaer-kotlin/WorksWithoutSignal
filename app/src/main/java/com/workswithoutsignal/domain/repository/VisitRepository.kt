package com.workswithoutsignal.domain.repository

import com.workswithoutsignal.domain.model.Visit
import kotlinx.coroutines.flow.Flow

interface VisitRepository {
    fun observeToday(): Flow<List<Visit>>
    suspend fun save(visit: Visit)
    suspend fun delete(visitId: String)
    fun scheduleSync()
}
