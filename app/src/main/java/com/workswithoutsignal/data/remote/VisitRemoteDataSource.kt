package com.workswithoutsignal.data.remote

import com.workswithoutsignal.data.local.VisitEntity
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
}
