package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.Contact
import com.lifeos.domain.model.Interaction
import com.lifeos.domain.model.RelationshipScore
import com.lifeos.domain.model.SpecialDate
import com.lifeos.domain.model.SocialInsight
import com.lifeos.domain.model.ContactGroup
import java.time.LocalDate
import java.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contact: Contact): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(contacts: List<Contact>)

    @Query("SELECT * FROM Contact WHERE id = :id")
    suspend fun getById(id: String): Contact?

    @Query("SELECT * FROM Contact WHERE systemContactId = :systemId")
    suspend fun getBySystemId(systemId: String): Contact?

    @Query("SELECT * FROM Contact WHERE favorite = 1 ORDER BY displayName")
    suspend fun getFavorites(): List<Contact>

    @Query("SELECT * FROM Contact WHERE hidden = 0 ORDER BY displayName")
    fun observeAll(): Flow<List<Contact>>

    @Query("SELECT * FROM Contact WHERE displayName LIKE '%' || :query || '%' ORDER BY displayName LIMIT :limit")
    suspend fun search(query: String, limit: Int): List<Contact>

    @Query("SELECT * FROM Contact WHERE birthday IS NOT NULL AND strftime('%m-%d', birthday) = strftime('%m-%d', :date) ORDER BY displayName")
    suspend fun getBirthdaysForDate(date: LocalDate): List<Contact>

    @Query("SELECT * FROM Contact WHERE anniversary IS NOT NULL AND strftime('%m-%d', anniversary) = strftime('%m-%d', :date) ORDER BY displayName")
    suspend fun getAnniversariesForDate(date: LocalDate): List<Contact>

    @Query("SELECT * FROM Contact WHERE strengthScore < :threshold AND lastInteraction < :cutoff ORDER BY lastInteraction ASC LIMIT :limit")
    suspend fun getStaleContacts(threshold: Int, cutoff: Instant, limit: Int): List<Contact>

    @Update
    suspend fun update(contact: Contact): Int

    @Query("UPDATE Contact SET strengthScore = :score, lastInteraction = :lastInteraction WHERE id = :id")
    suspend fun updateStrength(id: String, score: Int, lastInteraction: Instant): Int

    @Delete
    suspend fun delete(contact: Contact): Int
}

@Dao
interface InteractionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(interaction: Interaction): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(interactions: List<Interaction>)

    @Query("SELECT * FROM Interaction WHERE contactId = :contactId ORDER BY date DESC LIMIT :limit")
    suspend fun getRecentForContact(contactId: String, limit: Int): List<Interaction>

    @Query("SELECT * FROM Interaction WHERE contactId = :contactId AND date BETWEEN :start AND :end ORDER BY date")
    suspend fun getForContactInRange(contactId: String, start: Instant, end: Instant): List<Interaction>

    @Query("SELECT * FROM Interaction WHERE date BETWEEN :start AND :end ORDER BY date DESC")
    suspend fun getInRange(start: Instant, end: Instant): List<Interaction>

    @Query("SELECT COUNT(*) FROM Interaction WHERE contactId = :contactId AND date >= :since")
    suspend fun countSince(contactId: String, since: Instant): Int

    @Query("SELECT AVG(quality) FROM Interaction WHERE contactId = :contactId AND date >= :since")
    suspend fun getAverageQuality(contactId: String, since: Instant): Double?

    @Update
    suspend fun update(interaction: Interaction): Int

    @Delete
    suspend fun delete(interaction: Interaction): Int
}

@Dao
interface RelationshipScoreDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(score: RelationshipScore): Long

    @Query("SELECT * FROM RelationshipScore WHERE contactId = :contactId")
    suspend fun getByContactId(contactId: String): RelationshipScore?

    @Query("SELECT * FROM RelationshipScore WHERE tier = :tier ORDER BY score DESC")
    suspend fun getByTier(tier: com.lifeos.domain.model.RelationshipTier): List<RelationshipScore>

    @Query("SELECT * FROM RelationshipScore ORDER BY score DESC")
    fun observeAll(): Flow<List<RelationshipScore>>

    @Update
    suspend fun update(score: RelationshipScore): Int
}

@Dao
interface SpecialDateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(date: SpecialDate): Long

    @Query("SELECT * FROM SpecialDate WHERE contactId = :contactId ORDER BY date")
    suspend fun getForContact(contactId: String): List<SpecialDate>

    @Query("SELECT * FROM SpecialDate WHERE date BETWEEN :start AND :end ORDER BY date")
    suspend fun getInRange(start: LocalDate, end: LocalDate): List<SpecialDate>

    @Query("SELECT * FROM SpecialDate WHERE date = :date ORDER BY type")
    suspend fun getForDate(date: LocalDate): List<SpecialDate>

    @Update
    suspend fun update(date: SpecialDate): Int

    @Delete
    suspend fun delete(date: SpecialDate): Int
}

@Dao
interface SocialInsightDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(insight: SocialInsight): Long

    @Query("SELECT * FROM SocialInsight WHERE contactId = :contactId ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getForContact(contactId: String, limit: Int): List<SocialInsight>

    @Query("SELECT * FROM SocialInsight WHERE priority IN (:priorities) ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getByPriority(priorities: List<com.lifeos.domain.model.InsightPriority>, limit: Int): List<SocialInsight>

    @Update
    suspend fun update(insight: SocialInsight): Int

    @Delete
    suspend fun delete(insight: SocialInsight): Int
}

@Dao
interface ContactGroupDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(group: ContactGroup): Long

    @Query("SELECT * FROM ContactGroup WHERE id = :id")
    suspend fun getById(id: String): ContactGroup?

    @Query("SELECT * FROM ContactGroup ORDER BY name")
    fun observeAll(): Flow<List<ContactGroup>>

    @Update
    suspend fun update(group: ContactGroup): Int

    @Delete
    suspend fun delete(group: ContactGroup): Int
}