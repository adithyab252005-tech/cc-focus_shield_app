package com.simats.focus_shield.data.remote

import com.simats.focus_shield.data.remote.model.SessionHistoryResponse
import com.simats.focus_shield.data.remote.model.SessionSyncRequest
import com.simats.focus_shield.data.remote.model.SessionSyncResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SessionApiService {

    @POST("sessions/sync")
    suspend fun syncSessions(
        @Body request: SessionSyncRequest
    ): Response<SessionSyncResponse>

    @GET("sessions/history")
    suspend fun getSessionHistory(): Response<SessionHistoryResponse>
}
