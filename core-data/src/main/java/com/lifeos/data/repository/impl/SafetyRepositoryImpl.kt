package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.SafetyContactDao
import com.lifeos.data.dao.SafetyEventDao
import com.lifeos.data.dao.SOSConfigurationDao
import com.lifeos.data.dao.EmergencyInfoDao
import com.lifeos.data.dao.FallDetectionConfigDao
import com.lifeos.data.dao.FocusStateDao
import com.lifeos.data.dao.BreakReminderDao
import com.lifeos.domain.model.SafetyContact
import com.lifeos.domain.model.SafetyEvent
import com.lifeos.domain.model.SOSConfiguration
import com.lifeos.domain.model.EmergencyInfo
import com.lifeos.domain.model.FallDetectionConfig
import com.lifeos.domain.model.FocusState
import com.lifeos.domain.model.BreakReminder
import com.lifeos.domain.repository.SafetyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SafetyRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : SafetyRepository {
    
    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val contactDao: SafetyContactDao = database.safetyContactDao()
    private val eventDao: SafetyEventDao = database.safetyEventDao()
    private val sosConfigDao: SOSConfigurationDao = database.sosConfigurationDao()
    private val emergencyInfoDao: EmergencyInfoDao = database.emergencyInfoDao()
    private val fallConfigDao: FallDetectionConfigDao = database.fallDetectionConfigDao()
    private val focusStateDao: FocusStateDao = database.focusStateDao()
    private val breakReminderDao: BreakReminderDao = database.breakReminderDao()
    
    // Contacts
    override suspend fun insertEmergencyContact(contact: SafetyContact): Result<Long> = withIO {
        Result.success(contactDao.insert(contact))
    }
    
    override suspend fun getEmergencyContacts(): Result<List<SafetyContact>> = withIO {
        Result.success(contactDao.getAllContacts())
    }
    
    override suspend fun updateEmergencyContact(contact: SafetyContact): Result<Unit> = withIO {
        contactDao.update(contact)
        Result.success(Unit)
    }
    
    override suspend fun deleteEmergencyContact(id: Long): Result<Unit> = withIO {
        contactDao.deleteById(id)
        Result.success(Unit)
    }
    
    // Safety Events
    override suspend fun insertSafetyEvent(event: SafetyEvent): Result<Long> = withIO {
        Result.success(eventDao.insert(event))
    }
    
    override suspend fun getSafetyEvents(start: Instant, end: Instant): Result<List<SafetyEvent>> = withIO {
        Result.success(eventDao.getEventsInRange(start.toEpochMilli(), end.toEpochMilli()))
    }
    
    // Break Reminders
    override suspend fun insertBreakReminder(reminder: BreakReminder): Result<Long> = withIO {
        Result.success(breakReminderDao.insert(reminder))
    }
    
    override suspend fun getActiveBreakReminders(): Result<List<BreakReminder>> = withIO {
        Result.success(breakReminderDao.getActiveReminders())
    }
    
    override suspend fun updateBreakReminder(reminder: BreakReminder): Result<Unit> = withIO {
        breakReminderDao.update(reminder)
        Result.success(Unit)
    }
    
    override suspend fun deleteBreakReminder(id: Long): Result<Unit> = withIO {
        breakReminderDao.deleteById(id)
        Result.success(Unit)
    }
    
    // SOS Configuration
    override suspend fun insertSOSConfiguration(config: SOSConfiguration): Result<Unit> = withIO {
        sosConfigDao.insert(config)
        Result.success(Unit)
    }
    
    override suspend fun getSOSConfiguration(): Result<SOSConfiguration> = withIO {
        sosConfigDao.getConfig()?.let { Result.success(it) } 
            ?: Result.failure(IllegalStateException("SOS Configuration not found"))
    }
    
    // Fall Detection Config
    override suspend fun insertFallDetectionConfig(config: FallDetectionConfig): Result<Unit> = withIO {
        fallConfigDao.insert(config)
        Result.success(Unit)
    }
    
    override suspend fun getFallDetectionConfig(): Result<FallDetectionConfig> = withIO {
        fallConfigDao.getConfig()?.let { Result.success(it) } 
            ?: Result.failure(IllegalStateException("Fall Detection Config not found"))
    }
    
    // Focus State
    override fun observeFocusState(): Flow<FocusState> = flow {
        val state = focusStateDao.getState()
        if (state != null) emit(state)
    }
    
    override suspend fun updateFocusState(state: FocusState): Result<Unit> = withIO {
        focusStateDao.update(state)
        Result.success(Unit)
    }
}
