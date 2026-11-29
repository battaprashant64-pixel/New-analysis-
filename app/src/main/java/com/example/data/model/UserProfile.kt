package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.ceil

@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val planStatus: String = PLAN_TRIAL,
    @ServerTimestamp val trialStartedAt: Timestamp? = null,
    val trialEndsAtMillis: Long = 0L,
    val proActivatedAtMillis: Long? = null,
    val preferredLanguage: String = LANG_HINGLISH,
    val analysesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val isProActive: Boolean
        get() = planStatus == PLAN_PRO_MONTHLY

    val isTrialActive: Boolean
        get() = planStatus == PLAN_TRIAL && System.currentTimeMillis() < trialEndsAtMillis

    val hasAnalyzerAccess: Boolean
        get() = isProActive || isTrialActive

    val trialDaysRemaining: Int
        get() {
            val remainingMillis = (trialEndsAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
            return ceil(remainingMillis / (24.0 * 60 * 60 * 1000.0)).toInt()
        }

    companion object {
        const val PLAN_TRIAL = "trial"
        const val PLAN_PRO_MONTHLY = "pro_monthly"
        const val PLAN_EXPIRED = "expired"
        const val LANG_HINGLISH = "hinglish"
        const val LANG_ENGLISH = "english"
        const val TRIAL_DURATION_MILLIS = 30L * 24L * 60L * 60L * 1000L
        const val PRO_PRICE_INR = 1299
    }
}
