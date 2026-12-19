package com.workswithoutsignal.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import androidx.hilt.work.HiltWorker
import com.workswithoutsignal.data.local.VisitDao

@HiltWorker
class VisitSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val visitDao: VisitDao,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        visitDao.getPending().forEach { visit ->
            delay(350) // Local fake endpoint; replace with the remote API call.
            visitDao.markSynced(visit.id)
        }
        Result.success()
    } catch (_: Exception) {
        Result.retry()
    }
}
