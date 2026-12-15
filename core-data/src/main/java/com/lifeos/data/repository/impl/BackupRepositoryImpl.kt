package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.BackupConfigDao
import com.lifeos.data.dao.BackupManifestDao
import com.lifeos.data.dao.BackupRecordDao
import com.lifeos.data.dao.IntegrityCheckDao
import com.lifeos.domain.model.BackupConfig
import com.lifeos.domain.model.BackupManifest
import com.lifeos.domain.model.BackupRecord
import com.lifeos.domain.model.BackupStatus
import com.lifeos.domain.model.IntegrityCheck
import com.lifeos.domain.repository.BackupRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : BackupRepository {

    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val configDao: BackupConfigDao = database.backupConfigDao()
    private val recordDao: BackupRecordDao = database.backupRecordDao()
    private val manifestDao: BackupManifestDao = database.backupManifestDao()
    private val integrityDao: IntegrityCheckDao = database.integrityCheckDao()

    override suspend fun getBackupConfigs(): Result<List<BackupConfig>> = withIO {
        Result.success(configDao.getEnabled())
    }

    override suspend fun getRecentBackupRecords(limit: Int): Result<List<BackupRecord>> = withIO {
        val records = recordDao.observeAll().first().take(limit).toList()
        Result.success(records)
    }

    override suspend fun getLastSuccessfulBackup(): Result<BackupRecord?> = withIO {
        val records = recordDao.getByStatus(BackupStatus.COMPLETED)
        Result.success(records.firstOrNull())
    }

    override suspend fun getBackupManifest(configId: String): Result<BackupManifest?> = withIO {
        val configs = configDao.getEnabled()
        val config = configs.find { it.id == configId }
        config?.let { c ->
            val records = recordDao.getByConfig(configId, 1)
            val backupRecord = records.firstOrNull()
            backupRecord?.manifest?.let { manifest ->
                Result.success(manifest)
            } ?: Result.success(null)
        } ?: Result.success(null)
    }

    override suspend fun getIntegrityChecks(limit: Int): Result<List<IntegrityCheck>> = withIO {
        // No direct query for recent integrity checks, return empty for now
        Result.success(emptyList())
    }
}