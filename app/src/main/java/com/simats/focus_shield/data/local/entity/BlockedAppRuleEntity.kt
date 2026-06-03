package com.simats.focus_shield.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_app_rules")
data class BlockedAppRuleEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val dailyLimitMins: Int
)
