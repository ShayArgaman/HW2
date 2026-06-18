package com.example.hw1.data

import android.content.Context
import com.example.hw1.R
import com.example.hw1.model.ScoreRecord
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persists the top scores in SharedPreferences as a JSON array. The list is always
 * kept sorted by score (descending) and trimmed to [maxScores].
 */
class ScoreRepository(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val maxScores = appContext.resources.getInteger(R.integer.max_high_scores)

    fun getTopScores(): List<ScoreRecord> {
        val raw = prefs.getString(KEY_SCORES, null) ?: return emptyList()
        val array = JSONArray(raw)
        val records = ArrayList<ScoreRecord>(array.length())
        for (index in 0 until array.length()) {
            records.add(fromJson(array.getJSONObject(index)))
        }
        return records.sortedByDescending { it.score }.take(maxScores)
    }

    fun isHighScore(score: Int): Boolean {
        if (score <= MIN_QUALIFYING_SCORE) return false
        val scores = getTopScores()
        return scores.size < maxScores || score > scores.last().score
    }

    fun addScore(record: ScoreRecord): List<ScoreRecord> {
        val updated = (getTopScores() + record)
            .sortedByDescending { it.score }
            .take(maxScores)
        save(updated)
        return updated
    }

    private fun save(scores: List<ScoreRecord>) {
        val array = JSONArray()
        scores.forEach { array.put(toJson(it)) }
        prefs.edit().putString(KEY_SCORES, array.toString()).apply()
    }

    private fun toJson(record: ScoreRecord): JSONObject = JSONObject().apply {
        put(FIELD_NAME, record.playerName)
        put(FIELD_SCORE, record.score)
        put(FIELD_TIMESTAMP, record.timestamp)
        put(FIELD_LATITUDE, record.latitude)
        put(FIELD_LONGITUDE, record.longitude)
        put(FIELD_HAS_LOCATION, record.hasLocation)
    }

    private fun fromJson(obj: JSONObject): ScoreRecord = ScoreRecord(
        playerName = obj.optString(FIELD_NAME),
        score = obj.optInt(FIELD_SCORE),
        timestamp = obj.optLong(FIELD_TIMESTAMP),
        latitude = obj.optDouble(FIELD_LATITUDE),
        longitude = obj.optDouble(FIELD_LONGITUDE),
        hasLocation = obj.optBoolean(FIELD_HAS_LOCATION, false)
    )

    companion object {
        private const val PREFS_NAME = "endless_car_scores"
        private const val KEY_SCORES = "top_scores"
        private const val MIN_QUALIFYING_SCORE = 0

        private const val FIELD_NAME = "name"
        private const val FIELD_SCORE = "score"
        private const val FIELD_TIMESTAMP = "timestamp"
        private const val FIELD_LATITUDE = "lat"
        private const val FIELD_LONGITUDE = "lng"
        private const val FIELD_HAS_LOCATION = "hasLocation"
    }
}
