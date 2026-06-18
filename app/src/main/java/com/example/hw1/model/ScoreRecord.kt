package com.example.hw1.model

data class ScoreRecord(
    val playerName: String,
    val score: Int,
    val timestamp: Long,
    val latitude: Double,
    val longitude: Double,
    val hasLocation: Boolean
) {
    companion object {
        const val NO_COORDINATE = 0.0
    }
}
