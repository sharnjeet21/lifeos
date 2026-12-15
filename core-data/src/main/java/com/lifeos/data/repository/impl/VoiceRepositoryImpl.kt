package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.VoiceCommandDao
import com.lifeos.domain.model.VoiceCommand
import com.lifeos.domain.model.VoiceCommandType
import com.lifeos.domain.repository.VoiceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : VoiceRepository {

    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val commandDao: VoiceCommandDao = database.voiceCommandDao()

    override suspend fun getRecentCommands(limit: Int): Result<List<VoiceCommand>> = withIO {
        val commands = commandDao.observeRecentCommands(limit).first()
        Result.success(commands)
    }

    override suspend fun getCommandsInRange(start: Instant, end: Instant): Result<List<VoiceCommand>> = withIO {
        val commands = commandDao.getCommandsInRange(start.toEpochMilli(), end.toEpochMilli())
        Result.success(commands)
    }

    override suspend fun getPendingCommands(): Result<List<VoiceCommand>> = withIO {
        val commands = commandDao.getPendingCommands()
        Result.success(commands)
    }

    override suspend fun getCommandsByType(type: VoiceCommandType, limit: Int): Result<List<VoiceCommand>> = withIO {
        val commands = commandDao.getCommandsByType(type, limit)
        Result.success(commands)
    }
}