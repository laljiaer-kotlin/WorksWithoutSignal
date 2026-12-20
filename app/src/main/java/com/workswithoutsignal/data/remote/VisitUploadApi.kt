package com.workswithoutsignal.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface VisitUploadApi {
    @POST("api/visits")
    suspend fun uploadVisit(@Body request: VisitUploadRequest): Response<VisitUploadResponse>

    @GET("api/visits")
    suspend fun getVisits(): Response<List<VisitUploadResponse>>
}

data class VisitUploadRequest(
    val localId: String,
    val shop: String,
    val outcome: String,
    val note: String,
    val visitedAt: Long,
)

data class VisitUploadResponse(
    val id: Long? = null,
    val localId: String? = null,
    val shop: String? = null,
    val outcome: String? = null,
    val note: String? = null,
    val visitedAt: String? = null,
    val receivedAt: String? = null,
)
