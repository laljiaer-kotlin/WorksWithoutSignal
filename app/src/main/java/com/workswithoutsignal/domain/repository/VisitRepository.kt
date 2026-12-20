package com.workswithoutsignal.domain.repository

import com.workswithoutsignal.domain.model.Visit
import kotlinx.coroutines.flow.Flow

enum class SyncWorkStatus { IDLE, QUEUED, RUNNING, RETRYING }

interface VisitRepository {
    fun observeToday(): Flow<List<Visit>>
    fun observeSynced(): Flow<List<Visit>>
    suspend fun getServerVisits(): List<Visit>
    suspend fun save(visit: Visit)
    suspend fun delete(visitId: String)
    fun scheduleSync()
    fun observeSyncStatus(): Flow<SyncWorkStatus>
}
