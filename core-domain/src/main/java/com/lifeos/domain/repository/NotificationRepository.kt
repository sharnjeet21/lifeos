package com.lifeos.domain.repository

import com.lifeos.common.Result
import com.lifeos.domain.model.NotificationRecord
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {

    suspend fun insert(record: NotificationRecord): Result<Long>

    suspend fun getAll(): Result<List<NotificationRecord>>

    suspend fun getUnread(): Result<List<NotificationRecord>>

    suspend fun markRead(id: String): Result<Unit>

    suspend fun deleteById(id: String): Result<Unit>

    suspend fun deleteAll(): Result<Unit>

    fun observeAll(): Flow<List<NotificationRecord>>
}
