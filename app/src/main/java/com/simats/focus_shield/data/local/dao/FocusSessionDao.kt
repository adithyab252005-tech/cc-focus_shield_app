package com.simats.focus_shield.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.simats.focus_shield.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<FocusSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSessionEntity)

    @Query("DELETE FROM focus_sessions")
    suspend fun deleteAllSessions()

    @Query("SELECT * FROM focus_sessions WHERE synced = 0")
    suspend fun getUnsyncedSessions(): List<FocusSessionEntity>

    @Query("UPDATE focus_sessions SET synced = 1 WHERE id IN (:sessionIds)")
    suspend fun markAsSynced(sessionIds: List<String>)
}
