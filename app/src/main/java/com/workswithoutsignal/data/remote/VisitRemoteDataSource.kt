package com.workswithoutsignal.data.remote

import com.workswithoutsignal.data.local.VisitEntity
import com.workswithoutsignal.domain.model.Visit
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

class VisitUploadException(message: String, cause: Throwable? = null) : Exception(message, cause)

@Singleton
class VisitRemoteDataSource @Inject constructor(private val api: VisitUploadApi) {
    suspend fun upload(visit: VisitEntity) {
        try {
            val response = api.uploadVisit(
                VisitUploadRequest(
                    localId = visit.id,
                    shop = visit.shop,
                    outcome = visit.outcome,
                    note = visit.note,
                    visitedAt = visit.createdAt,
                )
            )
            if (!response.isSuccessful) {
                throw VisitUploadException(
                    "Visit upload failed with HTTP ${response.code()} ${response.message()}"
                )
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (uploadError: VisitUploadException) {
            throw uploadError
        } catch (error: Exception) {
            throw VisitUploadException("Visit upload request failed", error)
        }
    }

    suspend fun getVisits(): List<Visit> {
        try {
            val response = api.getVisits()
            if (!response.isSuccessful) {
                throw VisitUploadException(
                    "Visit download failed with HTTP ${response.code()} ${response.message()}"
                )
            }
            return response.body().orEmpty().mapNotNull { remoteVisit ->
                val localId = remoteVisit.localId ?: return@mapNotNull null
                val createdAt = remoteVisit.visitedAt?.let { timestamp ->
                    runCatching { java.time.Instant.parse(timestamp).toEpochMilli() }.getOrNull()
                } ?: return@mapNotNull null
                Visit(
                    id = localId,
                    shop = remoteVisit.shop.orEmpty(),
                    outcome = remoteVisit.outcome.orEmpty(),
                    note = remoteVisit.note.orEmpty(),
                    createdAt = createdAt,
                    synced = true,
                )
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (downloadError: VisitUploadException) {
            throw downloadError
        } catch (error: Exception) {
            throw VisitUploadException("Visit download request failed", error)
        }
    }
}
