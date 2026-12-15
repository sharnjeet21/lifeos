package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.AutomationRuleDao
import com.lifeos.data.dao.AutomationExecutionDao
import com.lifeos.data.dao.SmartDeviceDao
import com.lifeos.domain.model.AutomationRule
import com.lifeos.domain.model.AutomationExecution
import com.lifeos.domain.model.SmartDevice
import com.lifeos.domain.repository.AutomationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutomationRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : AutomationRepository {
    
    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val ruleDao: AutomationRuleDao = database.automationRuleDao()
    private val executionDao: AutomationExecutionDao = database.automationExecutionDao()
    private val deviceDao: SmartDeviceDao = database.smartDeviceDao()
    
    // Smart Devices
    override suspend fun insertDevice(device: SmartDevice): Result<Long> = withIO {
        Result.success(deviceDao.insert(device))
    }
    
    override suspend fun getDevices(): Result<List<SmartDevice>> = withIO {
        Result.success(deviceDao.getAllDevices())
    }
    
    override suspend fun updateDevice(device: SmartDevice): Result<Unit> = withIO {
        deviceDao.update(device)
        Result.success(Unit)
    }
    
    override suspend fun deleteDevice(id: Long): Result<Unit> = withIO {
        deviceDao.deleteById(id)
        Result.success(Unit)
    }
    
    override fun observeDevices(): Flow<List<SmartDevice>> = deviceDao.observeDevices()
    
    // Automation Rules
    override suspend fun insertRule(rule: AutomationRule): Result<Long> = withIO {
        Result.success(ruleDao.insert(rule))
    }
    
    override suspend fun getRules(): Result<List<AutomationRule>> = withIO {
        Result.success(ruleDao.getAllRules())
    }
    
    override suspend fun updateRule(rule: AutomationRule): Result<Unit> = withIO {
        ruleDao.update(rule)
        Result.success(Unit)
    }
    
    override suspend fun deleteRule(id: Long): Result<Unit> = withIO {
        ruleDao.deleteById(id)
        Result.success(Unit)
    }
    
    override fun observeRules(): Flow<List<AutomationRule>> = ruleDao.observeRules()
    
    // Automation Executions
    override suspend fun insertExecution(execution: AutomationExecution): Result<Long> = withIO {
        Result.success(executionDao.insert(execution))
    }
    
    override suspend fun getExecutionsForRule(ruleId: Long, limit: Int): Result<List<AutomationExecution>> = withIO {
        Result.success(executionDao.getExecutionsForRule(ruleId, limit))
    }
}
