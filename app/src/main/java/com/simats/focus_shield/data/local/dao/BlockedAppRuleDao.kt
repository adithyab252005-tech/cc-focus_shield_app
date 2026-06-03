package com.simats.focus_shield.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.simats.focus_shield.data.local.entity.BlockedAppRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedAppRuleDao {
    @Query("SELECT * FROM blocked_app_rules")
    fun getAllRules(): Flow<List<BlockedAppRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: BlockedAppRuleEntity)

    @Delete
    suspend fun deleteRule(rule: BlockedAppRuleEntity)
    
    @Query("SELECT * FROM blocked_app_rules WHERE packageName = :packageName")
    suspend fun getRuleByPackage(packageName: String): BlockedAppRuleEntity?
}
