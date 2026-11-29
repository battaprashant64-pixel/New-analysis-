package com.example.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ChartAiAnalyzer
import com.example.data.ai.ChartAiResult
import com.example.data.local.GuestPreferencesStore
import com.example.data.model.ChartAnalysis
import com.example.data.model.UserProfile
import com.example.data.repository.ChartRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface FirestoreState<out T> {
    data object Loading : FirestoreState<Nothing>
    data class Success<T>(val data: T) : FirestoreState<T>
    data class Error(val message: String) : FirestoreState<Nothing>
}

data class AccessUiState(
    val isGuest: Boolean = true,
    val isProActive: Boolean = false,
    val isTrialActive: Boolean = true,
    val hasAnalyzerAccess: Boolean = true,
    val daysRemaining: Int = GuestPreferencesStore.GUEST_TRIAL_DAYS,
    val totalTrialDays: Int = GuestPreferencesStore.GUEST_TRIAL_DAYS,
    val isLoading: Boolean = false,
)

sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState
    data object Analyzing : AnalysisUiState
    data class Success(val analysis: ChartAnalysis) : AnalysisUiState
    data class NotAChart(val reason: String) : AnalysisUiState
    data class Error(val message: String) : AnalysisUiState
}

class ChartViewModel(
    private val repository: ChartRepository?,
    private val guestStore: GuestPreferencesStore,
    private val analyzer: ChartAiAnalyzer,
    private val currentUserId: String?,
    private val currentUserName: String,
    private val currentUserEmail: String?
) : ViewModel() {

    val isGuest: Boolean = currentUserId == null || repository == null

    val profileState: StateFlow<FirestoreState<UserProfile?>> =
        if (currentUserId != null && repository != null) {
            repository.observeUserProfile(currentUserId)
                .map<UserProfile?, FirestoreState<UserProfile?>> { FirestoreState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing user profile", rootError)
                    emit(FirestoreState.Error(rootError.message ?: "Failed to load membership profile"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = FirestoreState.Loading
                )
        } else {
            flowOf(FirestoreState.Success(null))
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = FirestoreState.Success(null)
                )
        }

    val accessState: StateFlow<AccessUiState> =
        if (currentUserId != null && repository != null) {
            profileState.map { state ->
                when (state) {
                    is FirestoreState.Loading -> AccessUiState(
                        isGuest = false,
                        totalTrialDays = 30,
                        daysRemaining = 30,
                        isLoading = true
                    )
                    is FirestoreState.Success -> {
                        val profile = state.data
                        if (profile == null) {
                            AccessUiState(
                                isGuest = false,
                                isTrialActive = true,
                                hasAnalyzerAccess = true,
                                daysRemaining = 30,
                                totalTrialDays = 30
                            )
                        } else {
                            AccessUiState(
                                isGuest = false,
                                isProActive = profile.isProActive,
                                isTrialActive = profile.isTrialActive,
                                hasAnalyzerAccess = profile.hasAnalyzerAccess,
                                daysRemaining = profile.trialDaysRemaining,
                                totalTrialDays = 30
                            )
                        }
                    }
                    is FirestoreState.Error -> AccessUiState(
                        isGuest = false,
                        isTrialActive = true,
                        hasAnalyzerAccess = true,
                        daysRemaining = 30,
                        totalTrialDays = 30
                    )
                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = AccessUiState(isGuest = false, totalTrialDays = 30, daysRemaining = 30, isLoading = true)
            )
        } else {
            guestStore.guestSessionFlow.map { session ->
                AccessUiState(
                    isGuest = true,
                    isProActive = false,
                    isTrialActive = session.isTrialActive,
                    hasAnalyzerAccess = session.isTrialActive,
                    daysRemaining = session.daysRemaining,
                    totalTrialDays = GuestPreferencesStore.GUEST_TRIAL_DAYS
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = AccessUiState(isGuest = true)
            )
        }

    val analysesState: StateFlow<FirestoreState<List<ChartAnalysis>>> =
        if (currentUserId != null && repository != null) {
            repository.observeAnalyses(currentUserId)
                .map<List<ChartAnalysis>, FirestoreState<List<ChartAnalysis>>> { FirestoreState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing analyses", rootError)
                    emit(FirestoreState.Error(rootError.message ?: "Failed to load saved analyses"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = FirestoreState.Loading
                )
        } else {
            guestStore.guestAnalysesFlow
                .map<List<ChartAnalysis>, FirestoreState<List<ChartAnalysis>>> { FirestoreState.Success(it) }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = FirestoreState.Loading
                )
        }

    private val _selectedBitmap = MutableStateFlow<Bitmap?>(null)
    val selectedBitmap: StateFlow<Bitmap?> = _selectedBitmap.asStateFlow()

    private val _selectedUri = MutableStateFlow<Uri?>(null)
    val selectedUri: StateFlow<Uri?> = _selectedUri.asStateFlow()

    private val _analysisState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val analysisState: StateFlow<AnalysisUiState> = _analysisState.asStateFlow()

    private val _language = MutableStateFlow(UserProfile.LANG_HINGLISH)
    val language: StateFlow<String> = _language.asStateFlow()

    private val _planActionMessage = MutableStateFlow<String?>(null)
    val planActionMessage: StateFlow<String?> = _planActionMessage.asStateFlow()

    private val _isPlanUpdating = MutableStateFlow(false)
    val isPlanUpdating: StateFlow<Boolean> = _isPlanUpdating.asStateFlow()

    init {
        viewModelScope.launch {
            guestStore.ensureGuestTrialInitialized()
        }
        if (currentUserId != null && repository != null) {
            viewModelScope.launch {
                val result = repository.ensureUserProfile(
                    displayName = currentUserName,
                    email = currentUserEmail,
                    defaultLanguage = _language.value
                )
                result.onFailure { e ->
                    Log.e(TAG, "Failed to ensure user profile", e)
                }
            }
            viewModelScope.launch {
                profileState.collect { state ->
                    if (state is FirestoreState.Success && state.data != null) {
                        _language.value = state.data.preferredLanguage
                    }
                }
            }
        } else {
            viewModelScope.launch {
                guestStore.guestSessionFlow.collect { session ->
                    _language.value = session.preferredLanguage
                }
            }
        }
    }

    fun setChartImage(bitmap: Bitmap, uri: Uri?) {
        _selectedBitmap.value = bitmap
        _selectedUri.value = uri
        _analysisState.value = AnalysisUiState.Idle
    }

    fun reportImageLoadError(message: String) {
        _analysisState.value = AnalysisUiState.Error(message)
    }

    fun clearChartImage() {
        _selectedBitmap.value = null
        _selectedUri.value = null
        _analysisState.value = AnalysisUiState.Idle
    }

    fun setLanguage(newLanguage: String) {
        _language.value = newLanguage
        viewModelScope.launch {
            guestStore.setPreferredLanguage(newLanguage)
            if (currentUserId != null && repository != null) {
                repository.updatePreferredLanguage(newLanguage)
            }
        }
    }

    fun analyzeCurrentChart(onRequireUpgrade: () -> Unit) {
        val bitmap = _selectedBitmap.value ?: return
        val access = accessState.value
        if (!access.hasAnalyzerAccess) {
            onRequireUpgrade()
            return
        }

        val ownerId = currentUserId ?: "guest"
        viewModelScope.launch {
            _analysisState.value = AnalysisUiState.Analyzing
            try {
                when (val result = analyzer.analyzeChart(bitmap, _language.value, ownerId)) {
                    is ChartAiResult.NotAChart -> {
                        _analysisState.value = AnalysisUiState.NotAChart(result.reason)
                    }
                    is ChartAiResult.ValidChart -> {
                        val finalRecord = if (currentUserId != null && repository != null) {
                            repository.saveAnalysis(result.analysis).fold(
                                onSuccess = { docId -> result.analysis.copy(id = docId) },
                                onFailure = { err ->
                                    Log.w(TAG, "Analysis generated but Firestore save failed", err)
                                    result.analysis
                                }
                            )
                        } else {
                            val localId = guestStore.saveGuestAnalysis(result.analysis)
                            result.analysis.copy(id = localId)
                        }
                        _analysisState.value = AnalysisUiState.Success(finalRecord)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "analyzeCurrentChart failed", e)
                _analysisState.value = AnalysisUiState.Error(
                    e.localizedMessage ?: "Failed to analyze chart. Please check your connection and try again."
                )
            }
        }
    }

    fun loadPracticeChart(bullishSetup: Boolean) {
        val bitmap = createSamplePracticeChartBitmap(bullishSetup)
        setChartImage(bitmap, null)
    }

    fun loadAndAnalyzePracticeChart(
        bullishSetup: Boolean,
        onRequireUpgrade: () -> Unit
    ) {
        loadPracticeChart(bullishSetup)
        analyzeCurrentChart(onRequireUpgrade)
    }

    fun deleteAnalysis(analysisId: String) {
        if (analysisId.isBlank()) return
        viewModelScope.launch {
            if (currentUserId != null && repository != null) {
                repository.deleteAnalysis(analysisId)
            } else {
                guestStore.deleteGuestAnalysis(analysisId)
            }
        }
    }

    fun activateProPlan() {
        val repo = repository ?: return
        viewModelScope.launch {
            _isPlanUpdating.value = true
            _planActionMessage.value = null
            val result = repo.activateProPlan()
            _isPlanUpdating.value = false
            result.fold(
                onSuccess = {
                    _planActionMessage.value = "ChartGuru Pro (₹1,299/mo) activated on your account."
                },
                onFailure = { e ->
                    _planActionMessage.value = e.localizedMessage ?: "Could not update plan."
                }
            )
        }
    }

    fun clearPlanMessage() {
        _planActionMessage.value = null
    }

    private fun createSamplePracticeChartBitmap(bullish: Boolean): Bitmap {
        val w = 1080
        val h = 640
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint().apply { color = android.graphics.Color.parseColor("#0B111A") }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val gridPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#1D2C40")
            strokeWidth = 2f
        }
        for (i in 1..5) {
            val y = i * (h / 6f)
            canvas.drawLine(60f, y, w - 130f, y, gridPaint)
        }
        for (i in 1..6) {
            val x = 60f + i * ((w - 200f) / 7f)
            canvas.drawLine(x, 60f, x, h - 60f, gridPaint)
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#9FB0C7")
            textSize = 26f
            typeface = Typeface.MONOSPACE
        }
        val title = if (bullish) "NIFTY 50 · 5m · Practice Chart" else "BANKNIFTY · 5m · Practice Chart"
        canvas.drawText(title, 60f, 44f, textPaint)

        val prices = if (bullish) {
            listOf("24,320", "24,280", "24,240", "24,200", "24,160")
        } else {
            listOf("51,600", "51,520", "51,440", "51,360", "51,280")
        }
        prices.forEachIndexed { idx, label ->
            val y = (idx + 1) * (h / 6f) + 8f
            canvas.drawText(label, w - 120f, y, textPaint)
        }

        data class Candle(val o: Float, val hi: Float, val lo: Float, val c: Float)
        val candles = if (bullish) {
            listOf(
                Candle(0.24f, 0.34f, 0.20f, 0.31f),
                Candle(0.31f, 0.42f, 0.29f, 0.39f),
                Candle(0.39f, 0.56f, 0.37f, 0.54f),
                Candle(0.54f, 0.68f, 0.52f, 0.66f),
                Candle(0.66f, 0.70f, 0.60f, 0.62f),
                Candle(0.62f, 0.65f, 0.55f, 0.58f),
                Candle(0.58f, 0.61f, 0.53f, 0.56f),
                Candle(0.56f, 0.60f, 0.51f, 0.54f),
                Candle(0.54f, 0.57f, 0.49f, 0.51f),
                Candle(0.51f, 0.55f, 0.47f, 0.53f),
                Candle(0.53f, 0.66f, 0.51f, 0.64f),
                Candle(0.64f, 0.80f, 0.62f, 0.78f),
            )
        } else {
            listOf(
                Candle(0.52f, 0.68f, 0.50f, 0.65f),
                Candle(0.65f, 0.80f, 0.63f, 0.78f),
                Candle(0.78f, 0.82f, 0.66f, 0.69f),
                Candle(0.69f, 0.71f, 0.56f, 0.58f),
                Candle(0.58f, 0.64f, 0.55f, 0.62f),
                Candle(0.62f, 0.77f, 0.60f, 0.76f),
                Candle(0.76f, 0.81f, 0.64f, 0.66f),
                Candle(0.66f, 0.68f, 0.54f, 0.56f),
                Candle(0.56f, 0.59f, 0.44f, 0.47f),
                Candle(0.47f, 0.49f, 0.34f, 0.36f),
                Candle(0.36f, 0.39f, 0.24f, 0.26f),
                Candle(0.26f, 0.28f, 0.14f, 0.17f),
            )
        }

        val greenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#00D09C")
            strokeWidth = 5f
        }
        val redPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#FF5A5F")
            strokeWidth = 5f
        }

        val chartLeft = 80f
        val chartRight = w - 150f
        val chartTop = 75f
        val chartBottom = h - 75f
        val chartH = chartBottom - chartTop
        val stepX = (chartRight - chartLeft) / candles.size
        val bodyW = stepX * 0.54f

        candles.forEachIndexed { i, candle ->
            val cx = chartLeft + i * stepX + stepX / 2f
            val yHigh = chartBottom - candle.hi * chartH
            val yLow = chartBottom - candle.lo * chartH
            val yOpen = chartBottom - candle.o * chartH
            val yClose = chartBottom - candle.c * chartH
            val paint = if (candle.c >= candle.o) greenPaint else redPaint
            canvas.drawLine(cx, yHigh, cx, yLow, paint)
            val top = minOf(yOpen, yClose)
            val bottom = maxOf(yOpen, yClose).coerceAtLeast(top + 6f)
            canvas.drawRoundRect(
                cx - bodyW / 2f,
                top,
                cx + bodyW / 2f,
                bottom,
                6f,
                6f,
                paint
            )
        }

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#FFB020")
            strokeWidth = 3f
        }
        val guideY = if (bullish) chartBottom - 0.63f * chartH else chartBottom - 0.55f * chartH
        canvas.drawLine(chartLeft, guideY, chartRight, guideY, linePaint)

        return bmp
    }

    private companion object {
        const val TAG = "ChartViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
