package com.simats.focus_shield.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.simats.focus_shield.data.local.dao.FocusSessionDao
import com.simats.focus_shield.data.local.dao.BlockedAppRuleDao
import com.simats.focus_shield.data.local.entity.FocusSessionEntity
import com.simats.focus_shield.data.local.entity.BlockedAppRuleEntity

@Database(entities = [FocusSessionEntity::class, BlockedAppRuleEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun blockedAppRuleDao(): BlockedAppRuleDao
}
