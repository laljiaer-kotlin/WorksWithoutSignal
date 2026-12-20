package com.workswithoutsignal.data.repository

import androidx.work.Constraints
import androidx.work.BackoffPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.workswithoutsignal.data.local.VisitDao
import com.workswithoutsignal.data.local.VisitEntity
import com.workswithoutsignal.data.remote.VisitRemoteDataSource
import com.workswithoutsignal.data.sync.VisitSyncWorker
import com.workswithoutsignal.domain.model.Visit
import com.workswithoutsignal.domain.repository.VisitRepository
import com.workswithoutsignal.domain.repository.SyncWorkStatus
import androidx.work.WorkInfo
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineVisitRepository @Inject constructor(
    private val dao: VisitDao,
    private val workManager: WorkManager,
    private val remoteDataSource: VisitRemoteDataSource,
) : VisitRepository {
    override fun observeToday() = dao.observeToday().map { entities -> entities.map(VisitEntity::toDomain) }
    override fun observeSynced() = dao.observeSynced().map { entities -> entities.map(VisitEntity::toDomain) }
    override suspend fun getServerVisits() = remoteDataSource.getVisits()

    override suspend fun save(visit: Visit) {
        dao.insert(VisitEntity.fromDomain(visit))
        scheduleSync()
    }

    override suspend fun delete(visitId: String) = dao.deleteById(visitId)

    override fun scheduleSync() {
        val request = OneTimeWorkRequestBuilder<VisitSyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        workManager.enqueueUniqueWork(SYNC_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    override fun observeSyncStatus() = workManager.getWorkInfosForUniqueWorkFlow(SYNC_WORK_NAME).map { infos ->
        when {
            infos.any { it.state == WorkInfo.State.RUNNING } -> SyncWorkStatus.RUNNING
            infos.any { it.state == WorkInfo.State.ENQUEUED && it.runAttemptCount > 0 } -> SyncWorkStatus.RETRYING
            infos.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED } -> SyncWorkStatus.QUEUED
            else -> SyncWorkStatus.IDLE
        }
    }

    private companion object {
        const val SYNC_WORK_NAME = "visit-sync"
    }
}
