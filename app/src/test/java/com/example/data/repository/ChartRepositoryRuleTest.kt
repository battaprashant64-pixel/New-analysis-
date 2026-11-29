package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.ChartAnalysis
import com.example.data.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class ChartRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun ensureUserProfile_authenticatedOwner_createsTrialProfile() = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = ChartRepository(firestore)

        val result = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.ensureUserProfile("Alice Trader", ALICE_EMAIL)
        }
        assertTrue(result.isSuccess)

        val profile = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeUserProfile(uid).first { it != null }
        }
        assertNotNull(profile)
        assertEquals(uid, profile!!.userId)
        assertEquals(UserProfile.PLAN_TRIAL, profile.planStatus)
        assertTrue(profile.isTrialActive)
    }

    @Test
    fun saveAndObserveAnalysis_authenticatedOwner_persistsAndIncrementsCount() = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = ChartRepository(firestore)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.ensureUserProfile("Alice Trader", ALICE_EMAIL).getOrThrow()
        }

        val sample = ChartAnalysis(
            userId = uid,
            assetLabel = "BANKNIFTY · 5m",
            patternName = "Bullish Engulfing",
            patternCategory = "Bullish Reversal",
            direction5Min = ChartAnalysis.DIRECTION_UP,
            confidencePercent = 82L,
            expectedTrendSummary = "Market should push upward for next 5 minutes.",
            whyExplanation = "Strong green candle engulfed prior red candle right at support.",
            keyLevelsToWatch = "Support 51,200 | Resistance 51,380",
            riskWarning = "Educational only.",
            language = UserProfile.LANG_HINGLISH
        )

        val savedId = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveAnalysis(sample).getOrThrow()
        }
        assertTrue(savedId.isNotBlank())

        val analyses = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeAnalyses(uid).first { list -> list.any { it.id == savedId } }
        }
        assertTrue(analyses.any { it.id == savedId && it.patternName == "Bullish Engulfing" })
    }

    @Test
    fun activateProPlan_authenticatedOwner_updatesPlanToProMonthly() = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = ChartRepository(firestore)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.ensureUserProfile("Alice Trader", ALICE_EMAIL).getOrThrow()
            repository.activateProPlan().getOrThrow()
        }

        val profile = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeUserProfile(uid).first { it?.planStatus == UserProfile.PLAN_PRO_MONTHLY }
        }
        assertEquals(UserProfile.PLAN_PRO_MONTHLY, profile?.planStatus)
    }

    @Test
    fun observeAnalyses_crossUserAccess_failsWithPermissionDenied() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val repository = ChartRepository(firestore)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.ensureUserProfile("Alice", ALICE_EMAIL).getOrThrow()
        }

        signInTestUser(BOB_EMAIL)
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repository.observeAnalyses(aliceUid).first()
            }
            fail("Expected PERMISSION_DENIED for cross-user read")
        } catch (e: Exception) {
            val firestoreEx = e.unwrapFirestoreException()
            assertNotNull("Expected nested FirebaseFirestoreException, got $e", firestoreEx)
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreEx!!.code)
        }
    }

    @Test
    fun observeAnalyses_unauthenticatedCaller_failsWithPermissionDenied() = runBlocking {
        auth.signOut()
        val repository = ChartRepository(firestore)
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repository.observeAnalyses("some_user_123").first()
            }
            fail("Expected PERMISSION_DENIED for unauthenticated read")
        } catch (e: Exception) {
            val firestoreEx = e.unwrapFirestoreException()
            assertNotNull("Expected nested FirebaseFirestoreException, got $e", firestoreEx)
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreEx!!.code)
        }
    }

    private companion object {
        const val ALICE_EMAIL = "alice_rule_test@chartguru.test"
        const val BOB_EMAIL = "bob_rule_test@chartguru.test"
        const val DEFAULT_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 5000L
    }
}
