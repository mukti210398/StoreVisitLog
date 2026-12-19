package com.storewizard.sync

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface VisitApi {
    @POST("visits")
    suspend fun upload(
        @Header("Idempotency-Key") id: String,
        @Body body: VisitRequest
    ): Response<Void>
}
