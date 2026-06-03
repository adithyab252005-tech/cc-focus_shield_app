package com.simats.focus_shield.domain.repository

import com.simats.focus_shield.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun getAllSessions(): Flow<List<FocusSessionEntity>>
    suspend fun insertSession(session: FocusSessionEntity): Result<Unit>
    suspend fun syncPendingSessions(): Result<Int>
    suspend fun fetchHistoryFromServer(): Result<Unit>
}
