package com.workswithoutsignal.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import androidx.hilt.work.HiltWorker
import com.workswithoutsignal.data.local.VisitDao
import com.workswithoutsignal.data.remote.VisitRemoteDataSource
import kotlinx.coroutines.CancellationException

@HiltWorker
class VisitSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val visitDao: VisitDao,
    private val remoteDataSource: VisitRemoteDataSource,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        visitDao.getPending().forEach { visit ->
            remoteDataSource.upload(visit)
            visitDao.markSynced(visit.id)
        }
        Result.success()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        Result.retry()
    }
}
