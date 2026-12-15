package com.lifeos.domain.model

/**
 * Factors contributing to a relationship score
 */
data class ScoreFactors(
    val frequencyScore: Float = 0f,
    val recencyScore: Float = 0f,
    val durationScore: Float = 0f,
    val qualityScore: Float = 0f,
    val varietyScore: Float = 0f,
    val initiationBalance: Float = 0f,
    val emotionalDepth: Float = 0f
)
