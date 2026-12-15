package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.LifeLogEntryDao
import com.lifeos.data.dao.MemoryDao
import com.lifeos.data.dao.ReflectionDao
import com.lifeos.domain.model.LifeLogEntry
import com.lifeos.domain.model.LifeLogType
import com.lifeos.domain.model.Memory
import com.lifeos.domain.model.Reflection
import com.lifeos.domain.repository.LifeLogRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LifeLogRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : LifeLogRepository {
    
    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val entryDao: LifeLogEntryDao = database.lifeLogEntryDao()
    private val memoryDao: MemoryDao = database.memoryDao()
    private val reflectionDao: ReflectionDao = database.reflectionDao()
    
    override suspend fun insertEntry(entry: LifeLogEntry): Result<Long> = withIO {
        Result.success(entryDao.insert(entry))
    }
    
    override suspend fun getEntries(start: Instant, end: Instant): Result<List<LifeLogEntry>> = withIO {
        Result.success(entryDao.getEntriesInRange(start.toEpochMilli(), end.toEpochMilli()))
    }
    
    override suspend fun getEntriesByType(type: LifeLogType, start: Instant, end: Instant): Result<List<LifeLogEntry>> = withIO {
        Result.success(entryDao.getEntriesByType(type.name, Int.MAX_VALUE))
    }
    
    override fun observeEntries(): Flow<List<LifeLogEntry>> = entryDao.observeRecentEntries(Int.MAX_VALUE)
    
    override suspend fun insertMemory(memory: Memory): Result<Long> = withIO {
        Result.success(memoryDao.insert(memory))
    }
    
    override suspend fun getMemories(start: Instant, end: Instant): Result<List<Memory>> = withIO {
        Result.success(memoryDao.getRecentMemories(Int.MAX_VALUE))
    }
    
    override suspend fun insertReflection(reflection: Reflection): Result<Long> = withIO {
        Result.success(reflectionDao.insert(reflection))
    }
    
    override suspend fun getReflections(start: Instant, end: Instant): Result<List<Reflection>> = withIO {
        Result.success(reflectionDao.getRecentReflections(Int.MAX_VALUE))
    }
}
