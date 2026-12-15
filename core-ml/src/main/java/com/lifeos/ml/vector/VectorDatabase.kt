package com.lifeos.ml.vector

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import com.lifeos.common.Result
import com.lifeos.domain.model.AIVectorEntry
import com.lifeos.domain.model.VectorSourceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Instant
import java.util.concurrent.atomic.AtomicReference

/**
 * Vector database implementation using SQLite with sqlite-vec extension
 * Provides efficient vector similarity search for RAG
 */
class VectorDatabase(private val context: Context) {
    private var database: SQLiteDatabase? = null
    private val isInitialized = AtomicReference(false)
    private val TAG = "VectorDatabase"
    private val EMBEDDING_DIM = 384

    companion object {
        private const val DB_NAME = "lifeos_vectors.db"
        private const val DB_VERSION = 1
        private const val TABLE_NAME = "vector_entries"
        private const val VEC_TABLE_NAME = "vec_entries"

        fun floatArrayToByteArray(array: FloatArray): ByteArray {
            val buffer = ByteBuffer.allocate(array.size * 4).order(ByteOrder.nativeOrder())
            buffer.asFloatBuffer().put(array)
            return buffer.array()
        }
    }

    suspend fun initialize(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val helper = VectorDatabaseHelper(context)
            database = helper.writableDatabase

            // Enable sqlite-vec extension if available
            try {
                database?.execSQL("SELECT load_extension('vec0')")
                Log.i(TAG, "sqlite-vec extension loaded successfully")
            } catch (e: Exception) {
                Log.w(TAG, "sqlite-vec extension not available, using fallback: ${e.message}")
            }

            // Create tables
            createTables()

            isInitialized.set(true)
            Log.i(TAG, "Vector database initialized")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize vector database", e)
            Result.failure(e)
        }
    }

    private fun createTables() {
        database?.execSQL("""
            CREATE TABLE IF NOT EXISTS $TABLE_NAME (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                sourceType TEXT NOT NULL,
                sourceId TEXT NOT NULL,
                content TEXT NOT NULL,
                contentHash TEXT NOT NULL,
                embedding BLOB NOT NULL,
                timestamp INTEGER NOT NULL,
                metadata TEXT
            )
        """.trimIndent())

        database?.execSQL("""
            CREATE INDEX IF NOT EXISTS idx_${TABLE_NAME}_source ON $TABLE_NAME(sourceType, sourceId)
        """.trimIndent())

        database?.execSQL("""
            CREATE INDEX IF NOT EXISTS idx_${TABLE_NAME}_timestamp ON $TABLE_NAME(timestamp DESC)
        """.trimIndent())

        // Create virtual table for vector search (if sqlite-vec available)
        try {
            database?.execSQL("""
                CREATE VIRTUAL TABLE IF NOT EXISTS $VEC_TABLE_NAME USING vec0(
                    embedding FLOAT[$EMBEDDING_DIM],
                    rowid INTEGER
                )
            """.trimIndent())
            Log.i(TAG, "Vector search virtual table created")
        } catch (e: Exception) {
            Log.w(TAG, "Could not create vec0 virtual table: ${e.message}")
        }
    }

    suspend fun insert(entry: AIVectorEntry): Result<Long> = withContext(Dispatchers.IO) {
        try {
            if (!isInitialized.get()) {
                return@withContext Result.failure(IllegalStateException("Vector DB not initialized"))
            }

            database?.beginTransaction()
            try {
                val contentValues = android.content.ContentValues().apply {
                    put("sourceType", entry.sourceType.name)
                    put("sourceId", entry.sourceId)
                    put("content", entry.content)
                    put("contentHash", entry.contentHash)
                    put("embedding", floatArrayToByteArray(entry.embedding))
                    put("timestamp", entry.timestamp.toEpochMilli())
                    put("metadata", entry.metadata.toJson())
                }

                val rowId = database?.insert(TABLE_NAME, null, contentValues) ?: -1L

                // Also insert into vector table if available
                if (rowId > 0) {
                    try {
                        val vecValues = android.content.ContentValues().apply {
                            put("rowid", rowId)
                            put("embedding", floatArrayToByteArray(entry.embedding))
                        }
                        database?.insert(VEC_TABLE_NAME, null, vecValues)
                    } catch (e: Exception) {
                        Log.w(TAG, "Could not insert into vec table: ${e.message}")
                    }
                }

                database?.setTransactionSuccessful()
                Result.success(rowId)
            } finally {
                database?.endTransaction()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to insert vector entry", e)
            Result.failure(e)
        }
    }

    suspend fun insertAll(entries: List<AIVectorEntry>): Result<Int> = withContext(Dispatchers.IO) {
        try {
            if (!isInitialized.get()) {
                return@withContext Result.failure(IllegalStateException("Vector DB not initialized"))
            }

            var inserted = 0
            database?.beginTransaction()
            try {
                for (entry in entries) {
                    val contentValues = android.content.ContentValues().apply {
                        put("sourceType", entry.sourceType.name)
                        put("sourceId", entry.sourceId)
                        put("content", entry.content)
                        put("contentHash", entry.contentHash)
                        put("embedding", floatArrayToByteArray(entry.embedding))
                        put("timestamp", entry.timestamp.toEpochMilli())
                        put("metadata", entry.metadata.toJson())
                    }

                    val rowId = database?.insert(TABLE_NAME, null, contentValues) ?: -1L
                    if (rowId > 0) {
                        inserted++
                        try {
                            val vecValues = android.content.ContentValues().apply {
                                put("rowid", rowId)
                                put("embedding", floatArrayToByteArray(entry.embedding))
                            }
                            database?.insert(VEC_TABLE_NAME, null, vecValues)
                        } catch (e: Exception) {
                            // Ignore vec table errors
                        }
                    }
                }
                database?.setTransactionSuccessful()
                Result.success(inserted)
            } finally {
                database?.endTransaction()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to insert vector entries", e)
            Result.failure(e)
        }
    }

    suspend fun searchSimilar(
        queryEmbedding: FloatArray,
        topK: Int = 10,
        sourceType: VectorSourceType? = null
    ): Result<List<AIVectorEntry>> = withContext(Dispatchers.IO) {
        try {
            if (!isInitialized.get()) {
                return@withContext Result.failure(IllegalStateException("Vector DB not initialized"))
            }

            // Try using sqlite-vec for efficient similarity search
            val results = try {
                searchWithVecExtension(queryEmbedding, topK, sourceType)
            } catch (e: Exception) {
                Log.w(TAG, "vec0 search failed, falling back to brute force: ${e.message}")
                searchBruteForce(queryEmbedding, topK, sourceType)
            }

            Result.success(results)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to search similar vectors", e)
            Result.failure(e)
        }
    }

    private fun searchWithVecExtension(
        queryEmbedding: FloatArray,
        topK: Int,
        sourceType: VectorSourceType?
    ): List<AIVectorEntry> {
        val queryBlob = floatArrayToByteArray(queryEmbedding)

        val sql = if (sourceType != null) {
            """
                SELECT v.id, v.sourceType, v.sourceId, v.content, v.contentHash, v.embedding, v.timestamp, v.metadata,
                       vec_distance_cosine(vec.embedding, ?) as distance
                FROM $TABLE_NAME v
                JOIN $VEC_TABLE_NAME vec ON v.id = vec.rowid
                WHERE v.sourceType = ?
                ORDER BY distance ASC
                LIMIT ?
            """.trimIndent()
        } else {
            """
                SELECT v.id, v.sourceType, v.sourceId, v.content, v.contentHash, v.embedding, v.timestamp, v.metadata,
                       vec_distance_cosine(vec.embedding, ?) as distance
                FROM $TABLE_NAME v
                JOIN $VEC_TABLE_NAME vec ON v.id = vec.rowid
                ORDER BY distance ASC
                LIMIT ?
            """.trimIndent()
        }

        // Embed the query embedding as a hex BLOB literal (rawQuery cannot bind blobs via String[]).
        // Hex-encoded bytes contain only [0-9a-f], so this is safe from SQL injection.
        val queryHex = queryBlob.joinToString("") { "%02x".format(it) }

        val blobSql = sql.replaceFirst("\\?", "X'$queryHex'")

        val cursor = if (sourceType != null) {
            database?.rawQuery(blobSql, arrayOf(sourceType.name, topK.toString()))
        } else {
            database?.rawQuery(blobSql, arrayOf(topK.toString()))
        }

        return parseCursor(cursor!!)
    }

    private fun searchBruteForce(
        queryEmbedding: FloatArray,
        topK: Int,
        sourceType: VectorSourceType?
    ): List<AIVectorEntry> {
        val sql = if (sourceType != null) {
            "SELECT id, sourceType, sourceId, content, contentHash, embedding, timestamp, metadata FROM $TABLE_NAME WHERE sourceType = ? ORDER BY timestamp DESC"
        } else {
            "SELECT id, sourceType, sourceId, content, contentHash, embedding, timestamp, metadata FROM $TABLE_NAME ORDER BY timestamp DESC"
        }

        val cursor = if (sourceType != null) {
            database?.rawQuery(sql, arrayOf(sourceType.name))
        } else {
            database?.rawQuery(sql, null)
        }

        val allEntries = parseCursor(cursor!!)

        // Compute cosine similarity for all entries
        return allEntries.map { entry ->
            val similarity = cosineSimilarity(queryEmbedding, entry.embedding)
            entry.copy(similarity = similarity)
        }.sortedByDescending { it.similarity }
            .take(topK)
    }

    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        require(a.size == b.size) { "Vectors must have same dimension" }

        var dotProduct = 0.0
        var normA = 0.0
        var normB = 0.0

        for (i in a.indices) {
            dotProduct += (a[i] * b[i]).toDouble()
            normA += (a[i] * a[i]).toDouble()
            normB += (b[i] * b[i]).toDouble()
        }

        val denominator = Math.sqrt(normA * normB)
        return if (denominator > 0) (dotProduct / denominator).toFloat() else 0f
    }

    private fun parseCursor(cursor: android.database.Cursor): List<AIVectorEntry> {
        val entries = mutableListOf<AIVectorEntry>()

        val idIndex = cursor.getColumnIndexOrThrow("id")
        val sourceTypeIndex = cursor.getColumnIndexOrThrow("sourceType")
        val sourceIdIndex = cursor.getColumnIndexOrThrow("sourceId")
        val contentIndex = cursor.getColumnIndexOrThrow("content")
        val contentHashIndex = cursor.getColumnIndexOrThrow("contentHash")
        val embeddingIndex = cursor.getColumnIndexOrThrow("embedding")
        val timestampIndex = cursor.getColumnIndexOrThrow("timestamp")
        val metadataIndex = cursor.getColumnIndexOrThrow("metadata")

        while (cursor.moveToNext()) {
            val embeddingBlob = cursor.getBlob(embeddingIndex)
            val embedding = FloatArray(embeddingBlob.size / 4)
            ByteBuffer.wrap(embeddingBlob).order(ByteOrder.nativeOrder()).asFloatBuffer().get(embedding)

            val metadataStr = cursor.getString(metadataIndex)
            val metadataMap = if (metadataStr.isNotEmpty()) {
                parseMetadata(metadataStr)
            } else {
                emptyMap<String, String>()
            }

            val entry = AIVectorEntry(
                id = cursor.getLong(idIndex),
                sourceType = VectorSourceType.valueOf(cursor.getString(sourceTypeIndex)),
                sourceId = cursor.getString(sourceIdIndex),
                content = cursor.getString(contentIndex),
                contentHash = cursor.getString(contentHashIndex),
                embedding = embedding,
                timestamp = Instant.ofEpochMilli(cursor.getLong(timestampIndex)),
                metadata = metadataMap
            )
            entries.add(entry)
        }

        cursor.close()
        return entries
    }

    private fun parseMetadata(json: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        try {
            // Simple JSON parser for flat string maps
            val content = json.trim()
            if (content.startsWith("{") && content.endsWith("}")) {
                val pairs = content.substring(1, content.length - 1).split(",")
                for (pair in pairs) {
                    val kv = pair.split(":", limit = 2)
                    if (kv.size == 2) {
                        val key = kv[0].trim().replace("\"", "")
                        val value = kv[1].trim().replace("\"", "")
                        map[key] = value
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore parsing errors
        }
        return map
    }

    suspend fun deleteBySource(sourceType: VectorSourceType, sourceId: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            if (!isInitialized.get()) {
                return@withContext Result.failure(IllegalStateException("Vector DB not initialized"))
            }

            // Get rowids first to delete from vec table
            val cursor = database?.rawQuery(
                "SELECT id FROM $TABLE_NAME WHERE sourceType = ? AND sourceId = ?",
                arrayOf(sourceType.name, sourceId)
            )

            val rowIds = mutableListOf<Long>()
            cursor?.use {
                while (it.moveToNext()) {
                    rowIds.add(it.getLong(0))
                }
            }

            // Delete from vec table
            for (rowId in rowIds) {
                try {
                    database?.delete(VEC_TABLE_NAME, "rowid = ?", arrayOf(rowId.toString()))
                } catch (e: Exception) {
                    // Ignore
                }
            }

            // Delete from main table
            val deleted = database?.delete(
                TABLE_NAME,
                "sourceType = ? AND sourceId = ?",
                arrayOf(sourceType.name, sourceId)
            ) ?: 0

            Result.success(deleted)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete vectors by source", e)
            Result.failure(e)
        }
    }

    suspend fun getRecentEntries(limit: Int = 100): Result<List<AIVectorEntry>> = withContext(Dispatchers.IO) {
        try {
            if (!isInitialized.get()) {
                return@withContext Result.failure(IllegalStateException("Vector DB not initialized"))
            }

            val cursor = database?.rawQuery(
                "SELECT id, sourceType, sourceId, content, contentHash, embedding, timestamp, metadata FROM $TABLE_NAME ORDER BY timestamp DESC LIMIT ?",
                arrayOf(limit.toString())
            )

            val entries = parseCursor(cursor!!)
            Result.success(entries)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get recent entries", e)
            Result.failure(e)
        }
    }

    suspend fun getEntryCount(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            if (!isInitialized.get()) {
                return@withContext Result.failure(IllegalStateException("Vector DB not initialized"))
            }

            val cursor = database?.rawQuery("SELECT COUNT(*) FROM $TABLE_NAME", null)
            cursor?.moveToFirst()
            val count = cursor?.getInt(0) ?: 0
            cursor?.close()
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun close() {
        database?.close()
        database = null
        isInitialized.set(false)
    }

    fun isReady(): Boolean = isInitialized.get()

    private class VectorDatabaseHelper(context: Context) : SQLiteOpenHelper(
        context, DB_NAME, null, DB_VERSION
    ) {
        override fun onCreate(db: SQLiteDatabase) {
            // Tables created in initialize()
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            // Handle upgrades
        }
    }

    private fun Map<String, String>.toJson(): String {
        return "{" + this.map { "\"${it.key}\":\"${it.value}\"" }.joinToString(",") + "}"
    }
}