package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.DeviceDao
import com.lifeos.data.dao.RoomDao
import com.lifeos.data.dao.SceneDao
import com.lifeos.data.dao.EnergyReadingDao
import com.lifeos.data.dao.HomeModeDao
import com.lifeos.domain.model.Device
import com.lifeos.domain.model.Room
import com.lifeos.domain.model.Scene
import com.lifeos.domain.model.EnergyPeriod
import com.lifeos.domain.model.EnergySummary
import com.lifeos.domain.model.HomeMode
import com.lifeos.domain.repository.HomeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : HomeRepository {

    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val deviceDao: DeviceDao = database.deviceDao()
    private val roomDao: RoomDao = database.roomDao()
    private val sceneDao: SceneDao = database.sceneDao()
    private val energyDao: EnergyReadingDao = database.energyReadingDao()
    private val modeDao: HomeModeDao = database.homeModeDao()

    override suspend fun getOnlineDevices(): Result<List<Device>> = withIO {
        val all = deviceDao.observeAll().first()
        Result.success(all.filter { it.online })
    }

    override suspend fun getDevicesByRoom(roomId: String): Result<List<Device>> = withIO {
        Result.success(deviceDao.getByRoom(roomId))
    }

    override suspend fun getAllRooms(): Result<List<Room>> = withIO {
        Result.success(roomDao.observeAll().first())
    }

    override suspend fun getActiveScenes(): Result<List<Scene>> = withIO {
        Result.success(sceneDao.getFavorites())
    }

    override suspend fun getEnergySummary(period: EnergyPeriod): Result<EnergySummary?> = withIO {
        val now = Instant.now()
        val start = when (period) {
            EnergyPeriod.HOURLY -> now.minusSeconds(3600L)
            EnergyPeriod.DAILY -> now.minusSeconds(24 * 3600L)
            EnergyPeriod.WEEKLY -> now.minusSeconds(7 * 24 * 3600L)
            EnergyPeriod.MONTHLY -> now.minusSeconds(30 * 24 * 3600L)
            EnergyPeriod.YEARLY -> now.minusSeconds(365 * 24 * 3600L)
        }
        val totalKwh = energyDao.getTotalEnergyInRange(start, now) ?: 0.0
        val byDevice = energyDao.getEnergyByDeviceInRange(start, now)
        // Estimate peak/avg from available data (no dedicated DAO methods yet)
        val peakPower = 0.0
        val avgPower = if (totalKwh > 0) {
            val hours = (now.toEpochMilli() - start.toEpochMilli()) / (1000.0 * 3600.0)
            (totalKwh * 1000) / hours // watts
        } else 0.0

        Result.success(EnergySummary(
            period = period,
            totalEnergyKwh = totalKwh,
            totalCost = totalKwh * 0.12,
            byDevice = byDevice.associate { it.deviceId to it.total },
            byRoom = emptyMap(),
            peakPowerWatts = peakPower,
            averagePowerWatts = avgPower
        ))
    }

    override suspend fun getCurrentHomeMode(): Result<HomeMode?> = withIO {
        val modes = modeDao.observeAll().first()
        Result.success(modes.firstOrNull())
    }
}