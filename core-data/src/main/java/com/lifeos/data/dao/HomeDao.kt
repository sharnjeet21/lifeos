package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.Device
import com.lifeos.domain.model.Room
import com.lifeos.domain.model.DeviceGroup
import com.lifeos.domain.model.Scene
import com.lifeos.domain.model.Automation
import com.lifeos.domain.model.EnergyReading
import com.lifeos.domain.model.HomeMode
import com.lifeos.domain.model.MatterNetwork
import java.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(device: Device): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(devices: List<Device>)

    @Query("SELECT * FROM Device WHERE id = :id")
    suspend fun getById(id: String): Device?

    @Query("SELECT * FROM Device WHERE roomId = :roomId ORDER BY name")
    suspend fun getByRoom(roomId: String): List<Device>

    @Query("SELECT * FROM Device WHERE type = :type ORDER BY name")
    suspend fun getByType(type: com.lifeos.domain.model.DeviceType): List<Device>

    @Query("SELECT * FROM Device WHERE favorite = 1 ORDER BY name")
    suspend fun getFavorites(): List<Device>

    @Query("SELECT * FROM Device WHERE online = 1 ORDER BY name")
    fun observeOnline(): Flow<List<Device>>

    @Query("SELECT * FROM Device ORDER BY name")
    fun observeAll(): Flow<List<Device>>

    @Update
    suspend fun update(device: Device): Int

    @Query("UPDATE Device SET state = :state, online = :online, lastSeen = :lastSeen WHERE id = :id")
    suspend fun updateState(id: String, state: com.lifeos.domain.model.DeviceState, online: Boolean, lastSeen: Instant): Int

    @Query("UPDATE Device SET attributes = :attributes WHERE id = :id")
    suspend fun updateAttributes(id: String, attributes: Map<String, String>): Int

    @Delete
    suspend fun delete(device: Device): Int
}

@Dao
interface RoomDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(room: Room): Long

    @Query("SELECT * FROM Room WHERE id = :id")
    suspend fun getById(id: String): Room?

    @Query("SELECT * FROM Room ORDER BY floor, `order`")
    fun observeAll(): Flow<List<Room>>

    @Update
    suspend fun update(room: Room): Int

    @Delete
    suspend fun delete(room: Room): Int
}

@Dao
interface DeviceGroupDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(group: DeviceGroup): Long

    @Query("SELECT * FROM DeviceGroup WHERE id = :id")
    suspend fun getById(id: String): DeviceGroup?

    @Query("SELECT * FROM DeviceGroup WHERE roomId = :roomId ORDER BY name")
    suspend fun getByRoom(roomId: String): List<DeviceGroup>

    @Query("SELECT * FROM DeviceGroup ORDER BY name")
    fun observeAll(): Flow<List<DeviceGroup>>

    @Update
    suspend fun update(group: DeviceGroup): Int

    @Delete
    suspend fun delete(group: DeviceGroup): Int
}

@Dao
interface SceneDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(scene: Scene): Long

    @Query("SELECT * FROM Scene WHERE id = :id")
    suspend fun getById(id: String): Scene?

    @Query("SELECT * FROM Scene WHERE roomId = :roomId ORDER BY name")
    suspend fun getByRoom(roomId: String): List<Scene>

    @Query("SELECT * FROM Scene WHERE favorite = 1 ORDER BY name")
    suspend fun getFavorites(): List<Scene>

    @Query("SELECT * FROM Scene ORDER BY name")
    fun observeAll(): Flow<List<Scene>>

    @Update
    suspend fun update(scene: Scene): Int

    @Delete
    suspend fun delete(scene: Scene): Int
}

@Dao
interface AutomationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(automation: Automation): Long

    @Query("SELECT * FROM Automation WHERE id = :id")
    suspend fun getById(id: String): Automation?

    @Query("SELECT * FROM Automation WHERE enabled = 1 ORDER BY name")
    suspend fun getEnabled(): List<Automation>

    @Query("SELECT * FROM Automation ORDER BY name")
    fun observeAll(): Flow<List<Automation>>

    @Update
    suspend fun update(automation: Automation): Int

    @Query("UPDATE Automation SET lastTriggered = :lastTriggered, triggerCount = triggerCount + 1 WHERE id = :id")
    suspend fun recordTrigger(id: String, lastTriggered: Instant): Int

    @Delete
    suspend fun delete(automation: Automation): Int
}

@Dao
interface EnergyReadingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reading: EnergyReading): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(readings: List<EnergyReading>)

    @Query("SELECT * FROM EnergyReading WHERE deviceId = :deviceId AND timestamp BETWEEN :start AND :end ORDER BY timestamp")
    suspend fun getForDeviceInRange(deviceId: String, start: Instant, end: Instant): List<EnergyReading>

    @Query("SELECT * FROM EnergyReading WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp")
    suspend fun getInRange(start: Instant, end: Instant): List<EnergyReading>

    @Query("SELECT SUM(energyKwh) FROM EnergyReading WHERE timestamp BETWEEN :start AND :end")
    suspend fun getTotalEnergyInRange(start: Instant, end: Instant): Double?

    @Query("SELECT deviceId, SUM(energyKwh) as total FROM EnergyReading WHERE timestamp BETWEEN :start AND :end GROUP BY deviceId")
    suspend fun getEnergyByDeviceInRange(start: Instant, end: Instant): List<DeviceEnergyTotal>

data class DeviceEnergyTotal(
    val deviceId: String,
    val total: Double
)
}

@Dao
interface HomeModeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mode: HomeMode): Long

    @Query("SELECT * FROM HomeMode WHERE id = :id")
    suspend fun getById(id: String): HomeMode?

    @Query("SELECT * FROM HomeMode ORDER BY name")
    fun observeAll(): Flow<List<HomeMode>>

    @Update
    suspend fun update(mode: HomeMode): Int

    @Delete
    suspend fun delete(mode: HomeMode): Int
}

@Dao
interface MatterNetworkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(network: MatterNetwork): Long

    @Query("SELECT * FROM MatterNetwork WHERE fabricId = :fabricId")
    suspend fun getByFabricId(fabricId: String): MatterNetwork?

    @Query("SELECT * FROM MatterNetwork ORDER BY commissioned DESC")
    fun observeAll(): Flow<List<MatterNetwork>>

    @Update
    suspend fun update(network: MatterNetwork): Int

    @Delete
    suspend fun delete(network: MatterNetwork): Int
}