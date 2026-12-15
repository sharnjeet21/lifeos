package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.MeditationEntryDao
import com.lifeos.data.dao.MeditationSessionDao
import com.lifeos.data.dao.MeditationStreakDao
import com.lifeos.domain.model.MeditationEntry
import com.lifeos.domain.model.MeditationSession
import com.lifeos.domain.model.MeditationStreak
import com.lifeos.domain.repository.MeditationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MeditationRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : MeditationRepository {

    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val entryDao: MeditationEntryDao = database.meditationEntryDao()
    private val sessionDao: MeditationSessionDao = database.meditationSessionDao()
    private val streakDao: MeditationStreakDao = database.meditationStreakDao()

    override suspend fun getRecentSessions(limit: Int): Result<List<MeditationEntry>> = withIO {
        val today = LocalDate.now()
        val weekAgo = today.minusDays(7)
        Result.success(entryDao.getEntriesInRange(weekAgo, today).take(limit).toList())
    }

    override suspend fun getSessionsInRange(start: Instant, end: Instant): Result<List<MeditationEntry>> = withIO {
        val startDate = start.atZone(ZoneId.systemDefault()).toLocalDate()
        val endDate = end.atZone(ZoneId.systemDefault()).toLocalDate()
        Result.success(entryDao.getEntriesInRange(startDate, endDate))
    }

    override suspend fun getCurrentStreak(): Result<MeditationStreak?> = withIO {
        Result.success(streakDao.getStreak())
    }

    override suspend fun getTotalMinutesThisWeek(): Result<Int> = withIO {
        val today = LocalDate.now()
        val weekAgo = today.minusDays(7)
        val entries = entryDao.getEntriesInRange(weekAgo, today)
        val totalMinutes = entries.sumOf { it.durationMinutes }
        Result.success(totalMinutes)
    }

    override suspend fun getFavoriteSessions(): Result<List<MeditationSession>> = withIO {
        Result.success(sessionDao.getFavorites())
    }
}