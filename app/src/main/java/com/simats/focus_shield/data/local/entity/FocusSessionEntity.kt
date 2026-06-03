package com.simats.focus_shield.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey
    val id: String,
    val category: String,
    val startTime: Long,
    val endTime: Long,
    val duration: Long,
    val isCompleted: Boolean,
    val synced: Boolean,
    val distractionsCount: Int = 0
)
