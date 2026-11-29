package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.ChartAnalysis
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

sealed interface ChartAiResult {
    data class ValidChart(val analysis: ChartAnalysis) : ChartAiResult
    data class NotAChart(val reason: String) : ChartAiResult
}

class ChartAiAnalyzer {

    private val chartSchema = Schema.obj(
        properties = mapOf(
            "isValidTradingChart" to Schema.boolean(
                description = "True if the image shows a financial, stock, crypto, forex, or index candlestick/line trading chart; false otherwise."
            ),
            "notChartMessage" to Schema.string(
                description = "If isValidTradingChart is false, explain politely why the screenshot cannot be analyzed as a trading chart."
            ),
            "assetLabel" to Schema.string(
                description = "Ticker, market name, and timeframe if visible on the chart (e.g. 'NIFTY 50 · 5m', 'BTC/USDT · 1m', or 'Chart Snapshot')."
            ),
            "direction5Min" to Schema.enumeration(
                values = listOf("UP", "DOWN"),
                description = "Most likely educational directional bias for the next 5 minutes based strictly on the visible chart structure: UP or DOWN."
            ),
            "confidencePercent" to Schema.integer(
                description = "Pattern clarity confidence score from 45 to 95."
            ),
            "patternName" to Schema.string(
                description = "Specific candlestick or chart pattern currently forming (e.g. 'Bullish Engulfing', 'Bull Flag Breakout', 'Double Top', 'Descending Triangle')."
            ),
            "patternCategory" to Schema.string(
                description = "Short category like 'Bullish Reversal', 'Bullish Continuation', 'Bearish Reversal', or 'Bearish Continuation'."
            ),
            "expectedTrendSummary" to Schema.string(
                description = "1-2 concise sentences stating which direction the market should move because this pattern is forming."
            ),
            "whyExplanation" to Schema.string(
                description = "Clear step-by-step educational explanation of WHY the market should go UP or DOWN in the next 5 minutes, explaining candle psychology, buyers vs sellers, trend structure, and confirmation signals so the user learns technical analysis."
            ),
            "keyLevelsToWatch" to Schema.string(
                description = "Visible support, resistance, neckline, or breakout confirmation levels to watch on the chart."
            ),
            "riskWarning" to Schema.string(
                description = "Short educational risk/invalidation condition (where the pattern setup fails) plus a reminder that this is for learning only."
            )
        ),
        optionalProperties = listOf("notChartMessage")
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = chartSchema
            }
        )
    }

    suspend fun analyzeChart(
        bitmap: Bitmap,
        language: String,
        userId: String
    ): ChartAiResult {
        val scaledBitmap = scaleBitmapForInference(bitmap, maxDimension = 1440)
        val languageInstruction = if (language == UserProfile.LANG_HINGLISH) {
            """
            Write 'notChartMessage', 'expectedTrendSummary', 'whyExplanation', 'keyLevelsToWatch', and 'riskWarning' in clear, friendly, easy-to-read Hinglish (Hindi words written in Latin/English script mixed with clear trading terms like Support, Resistance, Breakout, Buyers, Sellers).
            Example tone: "Next 5 minutes me market UP ja sakta hai kyunki yahan Bullish Engulfing pattern ban raha hai..."
            Keep 'patternName' and 'patternCategory' in standard English technical terminology so the learner memorizes real pattern names.
            """.trimIndent()
        } else {
            """
            Write all text fields in crisp, beginner-friendly English so the user can easily learn why the pattern predicts an UP or DOWN move.
            """.trimIndent()
        }

        val prompt = """
            You are an expert technical analysis mentor teaching retail traders how to read candlestick and price-action trading charts.
            Carefully inspect the uploaded screenshot.
            1. First check if it is actually a trading/price chart (candlestick, bar, line, or TradingView/broker chart). If not, set isValidTradingChart = false and explain briefly.
            2. Identify the primary chart or candlestick pattern forming right now (at the rightmost/latest candles).
            3. Decide the educational next 5-minute directional bias: UP or DOWN (`direction5Min`).
            4. Explain clearly which direction the market should move because of this pattern (`expectedTrendSummary`).
            5. In `whyExplanation`, teach the user step-by-step WHY the market is expected to go UP or DOWN in the next 5 minutes (mention candle wicks/bodies, momentum, buyer vs seller pressure, support/resistance, or volume/breakout clues visible in the image).
            6. Provide `keyLevelsToWatch` and `riskWarning` (invalidation point + educational disclaimer).

            $languageInstruction
        """.trimIndent()

        return try {
            val response = withTimeout(60_000L) {
                model.generateContent(
                    content {
                        image(scaledBitmap)
                        text(prompt)
                    }
                )
            }
            val jsonText = response.text
                ?: throw IllegalStateException("AI returned an empty response. Please try another chart screenshot.")
            parseResponse(jsonText, language, userId)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Chart analysis timed out", e)
            throw IllegalStateException("Analysis timed out after 60 seconds. Please check your connection and try again.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Chart AI analysis failed", e)
            throw e
        }
    }

    private fun parseResponse(jsonString: String, language: String, userId: String): ChartAiResult {
        val json = JSONObject(jsonString)
        val isValidChart = json.optBoolean("isValidTradingChart", true)
        if (!isValidChart) {
            val msg = json.optString("notChartMessage").ifBlank {
                if (language == UserProfile.LANG_HINGLISH) {
                    "Yeh trading chart screenshot nahi lag raha. Kripya candlestick ya price chart ka clear screenshot upload karein."
                } else {
                    "This image does not look like a trading chart. Please upload a clear candlestick or price chart screenshot."
                }
            }
            return ChartAiResult.NotAChart(msg)
        }

        val directionRaw = json.optString("direction5Min", "UP").uppercase()
        val direction = if (directionRaw == ChartAnalysis.DIRECTION_DOWN) {
            ChartAnalysis.DIRECTION_DOWN
        } else {
            ChartAnalysis.DIRECTION_UP
        }

        val analysis = ChartAnalysis(
            userId = userId,
            assetLabel = json.optString("assetLabel", "Chart Snapshot").ifBlank { "Chart Snapshot" },
            patternName = json.optString("patternName", "Price Action Setup").ifBlank { "Price Action Setup" },
            patternCategory = json.optString("patternCategory", "Technical Pattern").ifBlank { "Technical Pattern" },
            direction5Min = direction,
            confidencePercent = json.optInt("confidencePercent", 72).coerceIn(1, 100).toLong(),
            expectedTrendSummary = json.optString("expectedTrendSummary", "").ifBlank {
                "Pattern indicates a ${direction.lowercase()} bias."
            },
            whyExplanation = json.optString("whyExplanation", "").ifBlank {
                "Analyze recent candle closes and nearby support/resistance levels."
            },
            keyLevelsToWatch = json.optString("keyLevelsToWatch", ""),
            riskWarning = json.optString("riskWarning", "Educational analysis only. Always confirm with risk management."),
            language = language
        )
        return ChartAiResult.ValidChart(analysis)
    }

    private fun scaleBitmapForInference(source: Bitmap, maxDimension: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= maxDimension && height <= maxDimension) return source
        val ratio = width.toFloat() / height.toFloat()
        val targetWidth: Int
        val targetHeight: Int
        if (width >= height) {
            targetWidth = maxDimension
            targetHeight = (maxDimension / ratio).toInt().coerceAtLeast(1)
        } else {
            targetHeight = maxDimension
            targetWidth = (maxDimension * ratio).toInt().coerceAtLeast(1)
        }
        return Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true)
    }

    private companion object {
        const val TAG = "ChartAiAnalyzer"
    }
}
