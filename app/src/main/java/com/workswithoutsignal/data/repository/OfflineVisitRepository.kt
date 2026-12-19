package com.workswithoutsignal.data.repository

import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.workswithoutsignal.data.local.VisitDao
import com.workswithoutsignal.data.local.VisitEntity
import com.workswithoutsignal.data.sync.VisitSyncWorker
import com.workswithoutsignal.domain.model.Visit
import com.workswithoutsignal.domain.repository.VisitRepository
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineVisitRepository @Inject constructor(
    private val dao: VisitDao,
    private val workManager: WorkManager,
) : VisitRepository {
    override fun observeToday() = dao.observeToday().map { entities -> entities.map(VisitEntity::toDomain) }

    override suspend fun save(visit: Visit) {
        dao.insert(VisitEntity.fromDomain(visit))
        scheduleSync()
    }

    override suspend fun delete(visitId: String) = dao.deleteById(visitId)

    override fun scheduleSync() {
        val request = OneTimeWorkRequestBuilder<VisitSyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        workManager.enqueueUniqueWork(SYNC_WORK_NAME, ExistingWorkPolicy.KEEP, request)
    }

    private companion object {
        const val SYNC_WORK_NAME = "visit-sync"
    }
}
