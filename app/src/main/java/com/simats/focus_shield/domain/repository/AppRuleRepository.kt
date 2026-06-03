package com.simats.focus_shield.domain.repository

import com.simats.focus_shield.data.local.dao.BlockedAppRuleDao
import com.simats.focus_shield.data.local.entity.BlockedAppRuleEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRuleRepository @Inject constructor(
    private val blockedAppRuleDao: BlockedAppRuleDao
) {
    fun getAllRules(): Flow<List<BlockedAppRuleEntity>> {
        return blockedAppRuleDao.getAllRules()
    }

    suspend fun insertRule(rule: BlockedAppRuleEntity) {
        blockedAppRuleDao.insertRule(rule)
    }

    suspend fun deleteRule(rule: BlockedAppRuleEntity) {
        blockedAppRuleDao.deleteRule(rule)
    }
    
    suspend fun getRuleByPackage(packageName: String): BlockedAppRuleEntity? {
        return blockedAppRuleDao.getRuleByPackage(packageName)
    }
}
