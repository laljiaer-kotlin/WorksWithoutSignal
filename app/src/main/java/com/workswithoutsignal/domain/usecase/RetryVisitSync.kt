package com.workswithoutsignal.domain.usecase

import com.workswithoutsignal.domain.repository.VisitRepository
import com.workswithoutsignal.domain.repository.SyncWorkStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RetryVisitSync @Inject constructor(private val repository: VisitRepository) {
    operator fun invoke() = repository.scheduleSync()
    fun observeStatus(): Flow<SyncWorkStatus> = repository.observeSyncStatus()
}
