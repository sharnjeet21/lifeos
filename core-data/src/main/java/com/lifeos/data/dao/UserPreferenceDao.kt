package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lifeos.domain.model.UserPreference
import com.lifeos.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

@Dao
interface UserPreferenceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(preference: UserPreference): Long
    
    @Query("SELECT * FROM UserPreference")
    suspend fun getAll(): List<UserPreference>
    
    @Query("SELECT value FROM UserPreference WHERE id = :key")
    suspend fun getString(key: String): String?
    
    @Query("SELECT value FROM UserPreference WHERE id = :key")
    suspend fun getBoolean(key: String): String? // 0 or 1
    
    @Query("SELECT value FROM UserPreference WHERE id = :key")
    suspend fun getInt(key: String): String?
    
    @Query("SELECT value FROM UserPreference WHERE id = :key")
    suspend fun getLong(key: String): String?
    
    @Query("SELECT value FROM UserPreference WHERE id = :key")
    suspend fun getFloat(key: String): String?
    
    @Update
    suspend fun update(preference: UserPreference): Int
    
    @Query("DELETE FROM UserPreference WHERE id = :key")
    suspend fun delete(key: String): Int
}

@Dao
interface AppSettingsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(settings: AppSettings): Long
    
    @Query("SELECT * FROM AppSettings WHERE id = 1")
    suspend fun getSettings(): AppSettings?
    
    @Query("SELECT * FROM AppSettings WHERE id = 1")
    fun observeSettings(): Flow<AppSettings?>
}
