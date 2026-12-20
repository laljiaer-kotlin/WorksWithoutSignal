package com.workswithoutsignal.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/** Demo endpoint: JSONPlaceholder accepts POSTs but does not persist them. */
interface VisitUploadApi {
    @POST("posts")
    suspend fun uploadVisit(@Body request: VisitUploadRequest): Response<VisitUploadResponse>
}

data class VisitUploadRequest(
    val localId: String,
    val shop: String,
    val outcome: String,
    val note: String,
    val visitedAt: Long,
)

data class VisitUploadResponse(val id: Int? = null)
