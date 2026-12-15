package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.FocusSessionDao
import com.lifeos.data.dao.FocusBlockDao
import com.lifeos.data.dao.FocusStateDao
import com.lifeos.data.dao.BreakReminderDao
import com.lifeos.data.dao.FocusSettingsDao
import com.lifeos.domain.model.FocusSession
import com.lifeos.domain.model.FocusBlock
import com.lifeos.domain.model.FocusSettings
import com.lifeos.domain.model.FocusState
import com.lifeos.domain.model.BreakReminder
import com.lifeos.domain.model.FocusType
import com.lifeos.domain.repository.FocusRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FocusRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : FocusRepository {
    
    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val sessionDao: FocusSessionDao = database.focusSessionDao()
    private val blockDao: FocusBlockDao = database.focusBlockDao()
    private val focusStateDao: FocusStateDao = database.focusStateDao()
    private val breakReminderDao: BreakReminderDao = database.breakReminderDao()
    private val settingsDao: FocusSettingsDao = database.focusSettingsDao()
    
    // Focus Sessions
    override suspend fun insertSession(session: FocusSession): Result<Long> = withIO {
        Result.success(sessionDao.insert(session))
    }
    
    override suspend fun getSessions(start: Instant, end: Instant): Result<List<FocusSession>> = withIO {
        Result.success(sessionDao.getSessionsInRange(start.toEpochMilli(), end.toEpochMilli()))
    }
    
    override suspend fun getActiveSession(): Result<FocusSession?> = withIO {
        Result.success(sessionDao.getActiveSession())
    }
    
    override fun observeSessions(): Flow<List<FocusSession>> = sessionDao.observeActiveSession()
        .map { session -> listOfNotNull(session) }
    
    // Focus Settings
    override suspend fun getFocusSettings(): Result<FocusSettings> = withIO {
        val settings = settingsDao.getSettings() ?: FocusSettings(id = "1")
        Result.success(settings)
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
    
    // Focus State
    override fun observeFocusState(): Flow<FocusState> = flow {
        val state = focusStateDao.getState()
        if (state != null) emit(state)
    }
    
    override suspend fun updateFocusState(state: FocusState): Result<Unit> = withIO {
        focusStateDao.update(state)
        Result.success(Unit)
    }
    
    // Focus Blocks
    override suspend fun getBlocksInRange(start: Long, end: Long): Result<List<FocusBlock>> = withIO {
        Result.success(blockDao.getBlocksInRange(start, end))
    }
    
    // Focus Timer methods - delegate to FocusTimerEngine
    override suspend fun startSession(type: FocusType, taskName: String?, durationMinutes: Int?): Result<Unit> = withIO {
        // This is handled by FocusTimerEngine
        Result.success(Unit)
    }
    
    override suspend fun startBreak(isLongBreak: Boolean): Result<Unit> = withIO {
        // This is handled by FocusTimerEngine
        Result.success(Unit)
    }
    
    override fun pauseSession(): Result<Unit> {
        // This is handled by FocusTimerEngine
        return Result.success(Unit)
    }
    
    override suspend fun stopSession(wasInterrupted: Boolean, interruptionReason: String?): Result<Unit> = withIO {
        // This is handled by FocusTimerEngine
        Result.success(Unit)
    }
    
    override suspend fun skipPhase(): Result<Unit> = withIO {
        // This is handled by FocusTimerEngine
        Result.success(Unit)
    }
}
