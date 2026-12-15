package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.SafetyContact
import kotlinx.coroutines.flow.Flow

@Dao
interface SafetyContactDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(contact: SafetyContact): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(contacts: List<SafetyContact>)
    
    @Query("SELECT * FROM SafetyContact ORDER BY isPrimary DESC, name ASC")
    suspend fun getAllContacts(): List<SafetyContact>
    
    @Query("SELECT * FROM SafetyContact WHERE isPrimary = 1 ORDER BY name ASC")
    suspend fun getPrimaryContacts(): List<SafetyContact>
    
    @Query("SELECT * FROM SafetyContact WHERE canReceiveSOS = 1 ORDER BY isPrimary DESC")
    suspend fun getSOSContacts(): List<SafetyContact>
    
    @Query("SELECT * FROM SafetyContact ORDER BY isPrimary DESC, name ASC")
    fun observeContacts(): Flow<List<SafetyContact>>
    
    @Update
    suspend fun update(contact: SafetyContact): Int
    
    @Delete
    suspend fun delete(contact: SafetyContact): Int
    
    @Query("DELETE FROM SafetyContact WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
