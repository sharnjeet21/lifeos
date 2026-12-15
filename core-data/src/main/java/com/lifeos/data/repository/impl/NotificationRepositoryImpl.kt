package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.NotificationRecordDao
import com.lifeos.domain.model.NotificationRecord
import com.lifeos.domain.repository.NotificationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : NotificationRepository {

    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val notificationDao: NotificationRecordDao = database.notificationRecordDao()

    override suspend fun insert(record: NotificationRecord): Result<Long> = withIO {
        Result.success(notificationDao.insert(record))
    }

    override suspend fun getAll(): Result<List<NotificationRecord>> = withIO {
        Result.success(notificationDao.getAll())
    }

    override suspend fun getUnread(): Result<List<NotificationRecord>> = withIO {
        Result.success(notificationDao.getUnread())
    }

    override suspend fun markRead(id: String): Result<Unit> = withIO {
        val record = notificationDao.getById(id) ?: return@withIO Result.success(Unit)
        notificationDao.update(record.copy(isRead = true))
        Result.success(Unit)
    }

    override suspend fun deleteById(id: String): Result<Unit> = withIO {
        notificationDao.deleteById(id)
        Result.success(Unit)
    }

    override suspend fun deleteAll(): Result<Unit> = withIO {
        notificationDao.deleteAll()
        Result.success(Unit)
    }

    override fun observeAll(): Flow<List<NotificationRecord>> = notificationDao.observeAll()
}
