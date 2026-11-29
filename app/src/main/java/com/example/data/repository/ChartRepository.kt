package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.ChartAnalysis
import com.example.data.model.UserProfile
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ChartRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google first.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> {
        val docRef = db.collection("users").document(userId)
        return docRef.snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                }
                throw error
            }
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String?,
        defaultLanguage: String = UserProfile.LANG_HINGLISH
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        return try {
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Trader" }.take(80)
                val safeEmail = email?.trim()?.takeIf { it.isNotBlank() }?.take(120)
                val trialEndsAt = System.currentTimeMillis() + UserProfile.TRIAL_DURATION_MILLIS
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    if (safeEmail != null) put("email", safeEmail)
                    put("planStatus", UserProfile.PLAN_TRIAL)
                    put("trialStartedAt", FieldValue.serverTimestamp())
                    put("trialEndsAtMillis", trialEndsAt)
                    put("preferredLanguage", defaultLanguage)
                    put("analysesCount", 0L)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredLanguage(language: String): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        return try {
            docRef.update(
                mapOf(
                    "preferredLanguage" to language,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun activateProPlan(): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        return try {
            docRef.update(
                mapOf(
                    "planStatus" to UserProfile.PLAN_PRO_MONTHLY,
                    "proActivatedAtMillis" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeAnalyses(userId: String): Flow<List<ChartAnalysis>> {
        val colRef = db.collection("users").document(userId).collection("analyses")
        return colRef
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ChartAnalysis::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
                }
                throw error
            }
    }

    suspend fun saveAnalysis(analysis: ChartAnalysis): Result<String> {
        val uid = requireUserId()
        val userDocRef = db.collection("users").document(uid)
        val analysisDocRef = userDocRef.collection("analyses").document()
        return try {
            val payload = mapOf(
                "userId" to uid,
                "assetLabel" to analysis.assetLabel.trim().ifBlank { "Trading Chart" }.take(80),
                "patternName" to analysis.patternName.trim().ifBlank { "Price Action Pattern" }.take(100),
                "patternCategory" to analysis.patternCategory.trim().ifBlank { "Technical Pattern" }.take(60),
                "direction5Min" to if (analysis.direction5Min == ChartAnalysis.DIRECTION_DOWN) {
                    ChartAnalysis.DIRECTION_DOWN
                } else {
                    ChartAnalysis.DIRECTION_UP
                },
                "confidencePercent" to analysis.confidencePercent.coerceIn(1L, 100L),
                "expectedTrendSummary" to analysis.expectedTrendSummary.trim().take(350),
                "whyExplanation" to analysis.whyExplanation.trim().take(3000),
                "keyLevelsToWatch" to analysis.keyLevelsToWatch.trim().take(700),
                "riskWarning" to analysis.riskWarning.trim().take(500),
                "language" to analysis.language,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val batch = db.batch()
            batch.set(analysisDocRef, payload)
            batch.update(
                userDocRef,
                mapOf(
                    "analysesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(analysisDocRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, analysisDocRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnalysis(analysisId: String): Result<Unit> {
        val uid = requireUserId()
        require(analysisId.isNotBlank()) { "Analysis ID must not be blank" }
        val docRef = db.collection("users").document(uid).collection("analyses").document(analysisId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }
}
