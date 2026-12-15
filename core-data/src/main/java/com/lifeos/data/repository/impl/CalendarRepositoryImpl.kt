package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.CalendarEventDao
import com.lifeos.data.dao.LocationShareDao
import com.lifeos.domain.model.CalendarEvent
import com.lifeos.domain.model.LocationShare
import com.lifeos.domain.repository.CalendarRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalendarRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : CalendarRepository {
    
    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val eventDao: CalendarEventDao = database.calendarEventDao()
    private val shareDao: LocationShareDao = database.locationShareDao()
    
    // Calendar Events
    override suspend fun insertEvent(event: CalendarEvent): Result<Long> = withIO {
        Result.success(eventDao.insert(event))
    }
    
    override suspend fun getEvents(start: Instant, end: Instant): Result<List<CalendarEvent>> = withIO {
        Result.success(eventDao.getEventsInRange(start.toEpochMilli(), end.toEpochMilli()))
    }
    
    override suspend fun getEventById(id: String): Result<CalendarEvent?> = withIO {
        Result.success(eventDao.getById(id))
    }
    
    override suspend fun updateEvent(event: CalendarEvent): Result<Unit> = withIO {
        eventDao.update(event)
        Result.success(Unit)
    }
    
    override suspend fun deleteEvent(id: String): Result<Unit> = withIO {
        eventDao.deleteById(id)
        Result.success(Unit)
    }
    
    override fun observeEvents(start: Instant, end: Instant): Flow<List<CalendarEvent>> = 
        eventDao.observeAllEvents().map { events ->
            events.filter { event ->
                event.startDateTime.toInstant().toEpochMilli() >= start.toEpochMilli() && event.startDateTime.toInstant().toEpochMilli() <= end.toEpochMilli()
            }
        }
    
    // Location Shares
    override suspend fun insertLocationShare(share: LocationShare): Result<Long> = withIO {
        Result.success(shareDao.insert(share))
    }
    
    override suspend fun getActiveLocationShares(): Result<List<LocationShare>> = withIO {
        Result.success(shareDao.getActiveShares())
    }
}
