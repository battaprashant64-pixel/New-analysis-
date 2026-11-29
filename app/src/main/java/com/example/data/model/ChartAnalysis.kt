package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class ChartAnalysis(
    @DocumentId val id: String = "",
    val userId: String = "",
    val assetLabel: String = "",
    val patternName: String = "",
    val patternCategory: String = "",
    val direction5Min: String = DIRECTION_UP,
    val confidencePercent: Long = 70L,
    val expectedTrendSummary: String = "",
    val whyExplanation: String = "",
    val keyLevelsToWatch: String = "",
    val riskWarning: String = "",
    val language: String = UserProfile.LANG_HINGLISH,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val isBullish: Boolean
        get() = direction5Min.equals(DIRECTION_UP, ignoreCase = true)

    companion object {
        const val DIRECTION_UP = "UP"
        const val DIRECTION_DOWN = "DOWN"
    }
}

data class PatternGuideItem(
    val id: String,
    val name: String,
    val category: String,
    val expectedDirection: String,
    val shortSignal: String,
    val hinglishExplanation: String,
    val englishExplanation: String,
    val keyConfirmationTip: String,
    val candles: List<GuideCandle>,
)

data class GuideCandle(
    val open: Float,
    val high: Float,
    val low: Float,
    val close: Float,
)
