package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.HealthVitalDao
import com.lifeos.data.dao.SleepSessionDao
import com.lifeos.data.dao.WorkoutSessionDao
import com.lifeos.domain.model.HealthMetricType
import com.lifeos.domain.model.HealthVital
import com.lifeos.domain.model.SleepSession
import com.lifeos.domain.model.WorkoutSession
import com.lifeos.domain.repository.HealthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : HealthRepository {
    
    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val vitalDao: HealthVitalDao = database.healthVitalDao()
    private val sleepDao: SleepSessionDao = database.sleepSessionDao()
    private val workoutDao: WorkoutSessionDao = database.workoutSessionDao()
    
    override suspend fun insertHealthVital(vital: HealthVital): Result<Long> = withIO {
        Result.success(vitalDao.insert(vital))
    }
    
    override suspend fun getVitalsByType(type: HealthMetricType, start: Instant, end: Instant): Result<List<HealthVital>> = withIO {
        Result.success(vitalDao.getVitalsByTypeAndRange(type.name, start.toEpochMilli(), end.toEpochMilli()))
    }
    
    override suspend fun getLatestVital(type: HealthMetricType): Result<HealthVital?> = withIO {
        Result.success(vitalDao.getLatestVital(type.name))
    }
    
    override fun observeVitals(type: HealthMetricType): Flow<List<HealthVital>> = vitalDao.observeVitals(type.name, Int.MAX_VALUE)
    
    override suspend fun insertSleepSession(session: SleepSession): Result<Long> = withIO {
        Result.success(sleepDao.insert(session))
    }
    
    override suspend fun getSleepSessions(start: Instant, end: Instant): Result<List<SleepSession>> = withIO {
        Result.success(sleepDao.getSessionsInRange(start.toEpochMilli(), end.toEpochMilli()))
    }
    
    override suspend fun insertWorkoutSession(session: WorkoutSession): Result<Long> = withIO {
        Result.success(workoutDao.insert(session))
    }
    
    override suspend fun getWorkoutSessions(start: Instant, end: Instant): Result<List<WorkoutSession>> = withIO {
        Result.success(workoutDao.getSessionsInRange(start.toEpochMilli(), end.toEpochMilli()))
    }
}
