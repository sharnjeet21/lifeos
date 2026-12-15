package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.BackupConfig
import com.lifeos.domain.model.BackupRecord
import com.lifeos.domain.model.BackupManifest
import com.lifeos.domain.model.CloudSyncStatus
import com.lifeos.domain.model.RestoreRecord
import com.lifeos.domain.model.IntegrityCheck
import java.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface BackupConfigDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(config: BackupConfig): Long

    @Query("SELECT * FROM BackupConfig WHERE id = :id")
    suspend fun getById(id: String): BackupConfig?

    @Query("SELECT * FROM BackupConfig WHERE enabled = 1 ORDER BY name")
    suspend fun getEnabled(): List<BackupConfig>

    @Query("SELECT * FROM BackupConfig ORDER BY name")
    fun observeAll(): Flow<List<BackupConfig>>

    @Update
    suspend fun update(config: BackupConfig): Int

    @Delete
    suspend fun delete(config: BackupConfig): Int
}

@Dao
interface BackupRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: BackupRecord): Long

    @Query("SELECT * FROM BackupRecord WHERE id = :id")
    suspend fun getById(id: String): BackupRecord?

    @Query("SELECT * FROM BackupRecord WHERE configId = :configId ORDER BY startTime DESC LIMIT :limit")
    suspend fun getByConfig(configId: String, limit: Int): List<BackupRecord>

    @Query("SELECT * FROM BackupRecord WHERE status = :status ORDER BY startTime DESC")
    suspend fun getByStatus(status: com.lifeos.domain.model.BackupStatus): List<BackupRecord>

    @Query("SELECT * FROM BackupRecord ORDER BY startTime DESC")
    fun observeAll(): Flow<List<BackupRecord>>

    @Update
    suspend fun update(record: BackupRecord): Int

    @Delete
    suspend fun delete(record: BackupRecord): Int
}

@Dao
interface BackupManifestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(manifest: BackupManifest): Long

    @Query("SELECT * FROM BackupManifest WHERE backupId = :backupId")
    suspend fun getByBackupId(backupId: String): BackupManifest?

    @Update
    suspend fun update(manifest: BackupManifest): Int

    @Delete
    suspend fun delete(manifest: BackupManifest): Int
}

@Dao
interface CloudSyncStatusDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(status: CloudSyncStatus): Long

    @Query("SELECT * FROM CloudSyncStatus WHERE configId = :configId")
    suspend fun getByConfigId(configId: String): CloudSyncStatus?

    @Query("SELECT * FROM CloudSyncStatus ORDER BY lastSync DESC")
    fun observeAll(): Flow<List<CloudSyncStatus>>

    @Update
    suspend fun update(status: CloudSyncStatus): Int

    @Delete
    suspend fun delete(status: CloudSyncStatus): Int
}

@Dao
interface RestoreRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: RestoreRecord): Long

    @Query("SELECT * FROM RestoreRecord WHERE id = :id")
    suspend fun getById(id: String): RestoreRecord?

    @Query("SELECT * FROM RestoreRecord WHERE backupId = :backupId ORDER BY startTime DESC")
    suspend fun getByBackupId(backupId: String): List<RestoreRecord>

    @Update
    suspend fun update(record: RestoreRecord): Int

    @Delete
    suspend fun delete(record: RestoreRecord): Int
}

@Dao
interface IntegrityCheckDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(check: IntegrityCheck): Long

    @Query("SELECT * FROM IntegrityCheck WHERE backupId = :backupId ORDER BY startTime DESC LIMIT 1")
    suspend fun getLatestForBackup(backupId: String): IntegrityCheck?

    @Update
    suspend fun update(check: IntegrityCheck): Int

    @Delete
    suspend fun delete(check: IntegrityCheck): Int
}