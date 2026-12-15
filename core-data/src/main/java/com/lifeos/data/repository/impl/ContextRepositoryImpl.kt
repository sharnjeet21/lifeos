package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.ContextEventDao
import com.lifeos.data.dao.GeofenceRegionDao
import com.lifeos.domain.model.ContextEvent
import com.lifeos.domain.model.GeofenceRegion
import com.lifeos.domain.repository.ContextRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContextRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : ContextRepository {
    
    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val dao: ContextEventDao = database.contextEventDao()
    private val geofenceDao: GeofenceRegionDao = database.geofenceRegionDao()
    
    // Current context state
    private val _currentContext = MutableStateFlow<ContextEvent>(ContextEvent.unknown())
    override fun observeCurrentContext(): Flow<ContextEvent> = _currentContext
    
    override suspend fun insertContextEvent(event: ContextEvent): Result<Long> = withIO {
        Result.success(dao.insert(event))
    }
    
    override suspend fun getRecentContextEvents(limit: Int): Result<List<ContextEvent>> = withIO {
        Result.success(dao.getRecentEvents(limit))
    }
    
    override fun observeContextHistory(): Flow<List<ContextEvent>> = dao.observeRecentEvents(Int.MAX_VALUE)
    
    // Geofences
    override suspend fun insertGeofence(region: GeofenceRegion): Result<Long> = withIO {
        Result.success(geofenceDao.insert(region))
    }
    
    override suspend fun getActiveGeofences(): Result<List<GeofenceRegion>> = withIO {
        Result.success(geofenceDao.getActiveRegions())
    }
    
    override suspend fun deleteGeofence(id: Long): Result<Unit> = withIO {
        geofenceDao.deleteById(id)
        Result.success(Unit)
    }
}
