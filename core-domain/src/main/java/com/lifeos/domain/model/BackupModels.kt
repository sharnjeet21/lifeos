package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

import java.time.Instant
import java.util.UUID

/**
 * Backup configuration
 */
@Entity(tableName = "BackupConfig")
data class BackupConfig(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val enabled: Boolean = true,
    val schedule: BackupSchedule = BackupSchedule(),
    val encryption: EncryptionConfig = EncryptionConfig(),
    val storage: StorageConfig = StorageConfig(),
    val includes: BackupIncludes = BackupIncludes(),
    val retention: RetentionPolicy = RetentionPolicy(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

data class BackupSchedule(
    val type: ScheduleType = ScheduleType.DAILY,
    val time: String = "02:00",              // HH:mm
    val timezone: String = java.time.ZoneId.systemDefault().id,
    val daysOfWeek: Set<java.time.DayOfWeek> = java.time.DayOfWeek.values().toSet(),
    val dayOfMonth: Int = 1,
    val onlyOnWifi: Boolean = true,
    val onlyWhenCharging: Boolean = false,
    val minBatteryPercent: Int = 20
)

enum class ScheduleType(
    val displayName: String,
    val icon: String
) {
    MANUAL("Manual", "👆"),
    HOURLY("Hourly", "⏰"),
    DAILY("Daily", "📅"),
    WEEKLY("Weekly", "📅"),
    MONTHLY("Monthly", "📅");
}

data class EncryptionConfig(
    val enabled: Boolean = true,
    val algorithm: EncryptionAlgorithm = EncryptionAlgorithm.AES_256_GCM,
    val keyDerivation: KeyDerivation = KeyDerivation.ARGON2ID,
    val password: String? = null,           // User-provided password (not stored)
    val keyId: String? = null               // Key identifier
)

enum class EncryptionAlgorithm(
    val displayName: String
) {
    AES_256_GCM("AES-256-GCM"),
    CHACHA20_POLY1305("ChaCha20-Poly1305");
}

enum class KeyDerivation(
    val displayName: String,
    val iterations: Int,
    val memoryKb: Int,
    val parallelism: Int
) {
    ARGON2ID("Argon2id", 3, 65536, 4),
    PBKDF2_HMAC_SHA256("PBKDF2-HMAC-SHA256", 100000, 0, 1);
}

enum class CloudProvider(
    val displayName: String
) {
    GOOGLE_DRIVE("Google Drive"),
    DROPBOX("Dropbox"),
    ONEDRIVE("OneDrive"),
    S3_COMPATIBLE("S3 Compatible"),
    WEBDAV("WebDAV"),
    CUSTOM("Custom");
}

data class StorageConfig(
    val type: StorageType = StorageType.LOCAL,
    val localPath: String? = null,
    val cloudProvider: CloudProvider? = null,
    val cloudPath: String? = null,
    val encryptBeforeUpload: Boolean = true,
    val compressionEnabled: Boolean = true,
    val maxConcurrentUploads: Int = 3
)

enum class StorageType(
    val displayName: String,
    val icon: String
) {
    LOCAL("Local", "📱"),
    CLOUD("Cloud", "☁️"),
    HYBRID("Hybrid", "📱☁️");
}

data class BackupIncludes(
    val databases: Boolean = true,
    val preferences: Boolean = true,
    val media: Boolean = true,
    val logs: Boolean = false,
    val customPaths: List<String> = emptyList(),
    val excludePatterns: List<String> = emptyList()
)

data class RetentionPolicy(
    val keepDaily: Int = 7,
    val keepWeekly: Int = 4,
    val keepMonthly: Int = 6,
    val keepYearly: Int = 2,
    val maxTotalBackups: Int = 50,
    val maxTotalSizeMb: Long = 5120
)

/**
 * Backup record
 */
@Entity(tableName = "BackupRecord")
data class BackupRecord(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val configId: String,
    val configName: String,
    val startTime: Instant = Instant.now(),
    val endTime: Instant? = null,
    val status: BackupStatus = BackupStatus.IN_PROGRESS,
    val totalSizeBytes: Long = 0,
    val compressedSizeBytes: Long = 0,
    val fileCount: Int = 0,
    val errorMessage: String? = null,
    val storagePath: String? = null,
    val checksum: String? = null,
    val manifest: BackupManifest? = null
)

enum class BackupStatus(
    val displayName: String,
    val icon: String
) {
    IN_PROGRESS("In Progress", "🔄"),
    COMPLETED("Completed", "✅"),
    FAILED("Failed", "❌"),
    PARTIAL("Partial", "⚠️"),
    CANCELLED("Cancelled", "🚫"),
    VERIFYING("Verifying", "🔍"),
    ERROR("Error", "❌"),
    PAUSED("Paused", "⏸️");
}

/**
 * Restore operation
 */
@Entity(tableName = "RestoreRecord")
data class RestoreRecord(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val backupId: String,
    val startTime: Instant = Instant.now(),
    val endTime: Instant? = null,
    val status: RestoreStatus = RestoreStatus.IN_PROGRESS,
    val type: RestoreType = RestoreType.FULL,
    val selectedItems: List<String> = emptyList(),
    val restoredCount: Int = 0,
    val errorMessage: String? = null
)

enum class RestoreStatus(
    val displayName: String,
    val icon: String
) {
    IN_PROGRESS("In Progress", "🔄"),
    COMPLETED("Completed", "✅"),
    FAILED("Failed", "❌"),
    PARTIAL("Partial", "⚠️"),
    CANCELLED("Cancelled", "🚫");
}

enum class RestoreType(
    val displayName: String,
    val icon: String
) {
    FULL("Full Restore", "📦"),
    SELECTIVE("Selective", "☑️"),
    MERGE("Merge", "🔀");
}

/**
 * Backup integrity verification
 */
@Entity(tableName = "IntegrityCheck")
data class IntegrityCheck(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val backupId: String,
    val startTime: Instant = Instant.now(),
    val endTime: Instant? = null,
    val status: IntegrityStatus = IntegrityStatus.IN_PROGRESS,
    val checkedFiles: Int = 0,
    val totalFiles: Int = 0,
    val corruptedFiles: List<String> = emptyList(),
    val errorMessage: String? = null
)

enum class IntegrityStatus(
    val displayName: String,
    val icon: String
) {
    IN_PROGRESS("In Progress", "🔄"),
    PASSED("Passed", "✅"),
    FAILED("Failed", "❌"),
    CORRUPTED("Corrupted", "⚠️");
}

/**
 * Backup manifest (list of files in backup)
 */
@Entity(tableName = "BackupManifest")
data class BackupManifest(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val backupId: String,
    val createdAt: Instant = Instant.now(),
    val version: Int = 1,
    val files: List<ManifestFile> = emptyList(),
    val totalSizeBytes: Long = 0,
    val compressedSizeBytes: Long = 0,
    val fileCount: Int = 0,
    val checksum: String = ""
)

data class ManifestFile(
    val path: String,
    val sizeBytes: Long,
    val compressedSizeBytes: Long,
    val checksum: String,
    val modifiedAt: Instant,
    val isEncrypted: Boolean = false
)

/**
 * Cloud sync configuration
 */
data class CloudSyncConfig(
    val provider: CloudProvider,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresAt: Instant? = null,
    val folderId: String? = null,
    val lastSyncAt: Instant? = null,
    val syncEnabled: Boolean = true,
    val autoSync: Boolean = false,
    val syncIntervalHours: Int = 24
)

/**
 * Cloud sync state
 */
enum class SyncState {
    IDLE,
    SYNCING,
    ERROR,
    PAUSED
}
enum class BackupType {
    FULL,
    INCREMENTAL,
    DIFFERENTIAL
}
