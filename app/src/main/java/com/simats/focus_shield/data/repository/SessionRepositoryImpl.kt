package com.simats.focus_shield.data.repository

import com.simats.focus_shield.data.local.dao.FocusSessionDao
import com.simats.focus_shield.data.local.entity.FocusSessionEntity
import com.simats.focus_shield.data.remote.SessionApiService
import com.simats.focus_shield.data.remote.model.FocusSessionDto
import com.simats.focus_shield.data.remote.model.SessionSyncRequest
import com.simats.focus_shield.domain.repository.SessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val sessionDao: FocusSessionDao,
    private val sessionApiService: SessionApiService
) : SessionRepository {

    override fun getAllSessions(): Flow<List<FocusSessionEntity>> {
        return sessionDao.getAllSessions()
    }

    override suspend fun insertSession(session: FocusSessionEntity): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            sessionDao.insertSession(session)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncPendingSessions(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val unsynced = sessionDao.getUnsyncedSessions()
            if (unsynced.isEmpty()) {
                return@withContext Result.success(0)
            }

            // Map local entities to Remote DTOs (using ISO ISO-8601 strings)
            val dtos = unsynced.map {
                val startIso = Instant.ofEpochMilli(it.startTime).toString()
                val endIso = Instant.ofEpochMilli(it.endTime).toString()
                val statusText = if (it.isCompleted) "completed" else "abandoned"
                
                FocusSessionDto(
                    startTime = startIso,
                    endTime = endIso,
                    duration = it.duration.toInt(),
                    status = statusText,
                    distractionsCount = it.distractionsCount
                )
            }

            val response = sessionApiService.syncSessions(SessionSyncRequest(dtos))
            if (response.isSuccessful && response.body()?.success == true) {
                // Bulk update local Room database items as synced
                sessionDao.markAsSynced(unsynced.map { it.id })
                Result.success(unsynced.size)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Sync failed on remote server"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun fetchHistoryFromServer(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = sessionApiService.getSessionHistory()
            if (response.isSuccessful && response.body()?.success == true) {
                val sessions = response.body()?.sessions ?: emptyList()
                sessions.forEach { dto ->
                    // Parse back backend ISO ISO-8601 to Long epoch milli
                    val startMilli = try {
                        Instant.parse(dto.startTime).toEpochMilli()
                    } catch (ex: Exception) {
                        System.currentTimeMillis()
                    }

                    val endMilli = try {
                        Instant.parse(dto.endTime).toEpochMilli()
                    } catch (ex: Exception) {
                        System.currentTimeMillis()
                    }

                    val entity = FocusSessionEntity(
                        id = UUID.randomUUID().toString(),
                        category = "General",
                        startTime = startMilli,
                        endTime = endMilli,
                        duration = dto.duration.toLong(),
                        isCompleted = dto.status == "completed",
                        synced = true,
                        distractionsCount = dto.distractionsCount
                    )
                    sessionDao.insertSession(entity)
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Fetch failed on remote server"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
