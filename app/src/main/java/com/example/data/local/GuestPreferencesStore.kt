package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ChartAnalysis
import com.example.data.model.UserProfile
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.math.ceil

private val Context.guestDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "chartguru_guest_prefs"
)

data class GuestSessionInfo(
    val trialStartedAtMillis: Long,
    val trialEndsAtMillis: Long,
    val preferredLanguage: String,
) {
    val isTrialActive: Boolean
        get() = System.currentTimeMillis() < trialEndsAtMillis

    val daysRemaining: Int
        get() {
            val remaining = (trialEndsAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
            return ceil(remaining / (24.0 * 60 * 60 * 1000.0)).toInt()
        }
}

class GuestPreferencesStore(context: Context) {

    private val dataStore = context.applicationContext.guestDataStore

    val guestSessionFlow: Flow<GuestSessionInfo> = dataStore.data.map { prefs ->
        val now = System.currentTimeMillis()
        val started = prefs[KEY_GUEST_TRIAL_START] ?: now
        val ends = started + GUEST_TRIAL_DURATION_MILLIS
        val lang = prefs[KEY_PREFERRED_LANGUAGE] ?: UserProfile.LANG_HINGLISH
        GuestSessionInfo(
            trialStartedAtMillis = started,
            trialEndsAtMillis = ends,
            preferredLanguage = lang
        )
    }

    val guestAnalysesFlow: Flow<List<ChartAnalysis>> = dataStore.data.map { prefs ->
        val raw = prefs[KEY_GUEST_ANALYSES_JSON] ?: "[]"
        parseAnalysesJson(raw)
    }

    suspend fun ensureGuestTrialInitialized() {
        dataStore.edit { prefs ->
            if (!prefs.contains(KEY_GUEST_TRIAL_START)) {
                prefs[KEY_GUEST_TRIAL_START] = System.currentTimeMillis()
            }
        }
    }

    suspend fun setPreferredLanguage(language: String) {
        dataStore.edit { prefs ->
            prefs[KEY_PREFERRED_LANGUAGE] = language
        }
    }

    suspend fun saveGuestAnalysis(analysis: ChartAnalysis): String {
        val id = analysis.id.ifBlank { "guest_${UUID.randomUUID().toString().take(12)}" }
        val nowMillis = System.currentTimeMillis()
        val record = analysis.copy(
            id = id,
            userId = "guest",
            createdAt = Timestamp(nowMillis / 1000L, 0)
        )
        dataStore.edit { prefs ->
            val current = parseAnalysesJson(prefs[KEY_GUEST_ANALYSES_JSON] ?: "[]").toMutableList()
            current.add(0, record)
            val trimmed = current.take(40)
            prefs[KEY_GUEST_ANALYSES_JSON] = serializeAnalysesJson(trimmed)
        }
        return id
    }

    suspend fun deleteGuestAnalysis(analysisId: String) {
        dataStore.edit { prefs ->
            val current = parseAnalysesJson(prefs[KEY_GUEST_ANALYSES_JSON] ?: "[]")
            val updated = current.filterNot { it.id == analysisId }
            prefs[KEY_GUEST_ANALYSES_JSON] = serializeAnalysesJson(updated)
        }
    }

    private fun parseAnalysesJson(raw: String): List<ChartAnalysis> {
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val createdSec = obj.optLong("createdSec", System.currentTimeMillis() / 1000L)
                    add(
                        ChartAnalysis(
                            id = obj.optString("id", ""),
                            userId = "guest",
                            assetLabel = obj.optString("assetLabel", "Chart Snapshot"),
                            patternName = obj.optString("patternName", "Price Action Setup"),
                            patternCategory = obj.optString("patternCategory", "Technical Pattern"),
                            direction5Min = obj.optString("direction5Min", ChartAnalysis.DIRECTION_UP),
                            confidencePercent = obj.optLong("confidencePercent", 72L),
                            expectedTrendSummary = obj.optString("expectedTrendSummary", ""),
                            whyExplanation = obj.optString("whyExplanation", ""),
                            keyLevelsToWatch = obj.optString("keyLevelsToWatch", ""),
                            riskWarning = obj.optString("riskWarning", ""),
                            language = obj.optString("language", UserProfile.LANG_HINGLISH),
                            createdAt = Timestamp(createdSec, 0)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeAnalysesJson(items: List<ChartAnalysis>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("assetLabel", item.assetLabel)
                put("patternName", item.patternName)
                put("patternCategory", item.patternCategory)
                put("direction5Min", item.direction5Min)
                put("confidencePercent", item.confidencePercent)
                put("expectedTrendSummary", item.expectedTrendSummary)
                put("whyExplanation", item.whyExplanation)
                put("keyLevelsToWatch", item.keyLevelsToWatch)
                put("riskWarning", item.riskWarning)
                put("language", item.language)
                put("createdSec", item.createdAt?.seconds ?: (System.currentTimeMillis() / 1000L))
            }
            array.put(obj)
        }
        return array.toString()
    }

    companion object {
        const val GUEST_TRIAL_DAYS = 7
        const val GUEST_TRIAL_DURATION_MILLIS = 7L * 24L * 60L * 60L * 1000L
        private val KEY_GUEST_TRIAL_START = longPreferencesKey("guest_trial_started_at")
        private val KEY_PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
        private val KEY_GUEST_ANALYSES_JSON = stringPreferencesKey("guest_analyses_json")
    }
}
