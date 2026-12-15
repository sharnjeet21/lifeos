package com.lifeos.ml

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class VectorMathUnitTest {

    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        if (a.size != b.size) return 0f
        var dot = 0f
        var normA = 0f
        var normB = 0f
        for (i in a.indices) {
            dot += a[i] * b[i]
            normA += a[i] * a[i]
            normB += b[i] * b[i]
        }
        val denom = sqrt(normA.toDouble()) * sqrt(normB.toDouble())
        return if (denom > 0) (dot / denom).toFloat() else 0f
    }

    @Test
    fun testIdenticalVectors_returnOne() {
        val v1 = floatArrayOf(1.0f, 2.0f, 3.0f)
        val v2 = floatArrayOf(1.0f, 2.0f, 3.0f)
        val sim = cosineSimilarity(v1, v2)
        assertEquals(1.0f, sim, 0.0001f)
    }

    @Test
    fun testOrthogonalVectors_returnZero() {
        val v1 = floatArrayOf(1.0f, 0.0f)
        val v2 = floatArrayOf(0.0f, 1.0f)
        val sim = cosineSimilarity(v1, v2)
        assertEquals(0.0f, sim, 0.0001f)
    }

    @Test
    fun testOppositeVectors_returnNegativeOne() {
        val v1 = floatArrayOf(1.0f, 0.0f)
        val v2 = floatArrayOf(-1.0f, 0.0f)
        val sim = cosineSimilarity(v1, v2)
        assertEquals(-1.0f, sim, 0.0001f)
    }

    @Test
    fun testDifferentLengths_returnZero() {
        val v1 = floatArrayOf(1.0f, 2.0f)
        val v2 = floatArrayOf(1.0f, 2.0f, 3.0f)
        val sim = cosineSimilarity(v1, v2)
        assertEquals(0.0f, sim, 0.0001f)
    }
}
