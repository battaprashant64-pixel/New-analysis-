package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ChartAnalysis
import com.example.data.model.GuideCandle
import com.example.data.model.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldSoft
import com.example.ui.theme.BearCoral
import com.example.ui.theme.BearCoralSoft
import com.example.ui.theme.BullEmerald
import com.example.ui.theme.BullEmeraldSoft
import com.example.ui.theme.CyanInfo
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AnalysisResultSection(
    analysis: ChartAnalysis,
    modifier: Modifier = Modifier
) {
    val isUp = analysis.isBullish
    val accent = if (isUp) BullEmerald else BearCoral
    val softAccent = if (isUp) BullEmeraldSoft else BearCoralSoft
    val isHinglish = analysis.language == UserProfile.LANG_HINGLISH

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. FIRST: Next 5 Minutes Direction Hero Card (UP or DOWN)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("five_min_direction_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.16f),
                                SlateCard
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = softAccent,
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = "Next 5 minutes timeframe",
                                    tint = accent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "NEXT 5 MIN OUTLOOK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                        }

                        Text(
                            text = analysis.assetLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isUp) "MARKET LIKELY UP" else "MARKET LIKELY DOWN",
                                style = MaterialTheme.typography.headlineMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isHinglish) {
                                    if (isUp) "Agle 5 minute me price upar jaane ka bias hai"
                                    else "Agle 5 minute me price niche jaane ka bias hai"
                                } else {
                                    if (isUp) "Bullish momentum favored for the next 5 minutes"
                                    else "Bearish pressure favored for the next 5 minutes"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }

                        Surface(
                            modifier = Modifier.size(64.dp),
                            shape = CircleShape,
                            color = softAccent,
                            border = BorderStroke(1.5.dp, accent)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isUp) {
                                        Icons.AutoMirrored.Filled.TrendingUp
                                    } else {
                                        Icons.AutoMirrored.Filled.TrendingDown
                                    },
                                    contentDescription = if (isUp) "Market UP" else "Market DOWN",
                                    tint = accent,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }

                    // Confidence bar
                    val animatedConfidence by animateFloatAsState(
                        targetValue = (analysis.confidencePercent.coerceIn(1, 100) / 100f),
                        animationSpec = tween(durationMillis = 600),
                        label = "confidence_anim"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isHinglish) "Pattern Clarity Score" else "Pattern Clarity",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = "${analysis.confidencePercent}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent
                            )
                        }
                        LinearProgressIndicator(
                            progress = { animatedConfidence },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50.dp)),
                            color = accent,
                            trackColor = ObsidianBg,
                        )
                    }
                }
            }
        }

        // 2. SECOND: Pattern Forming & Expected Direction
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pattern_detected_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timeline,
                        contentDescription = "Detected chart pattern",
                        tint = AmberGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isHinglish) "Chart Par Konsa Pattern Ban Raha Hai" else "Pattern Detected & Expected Move",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberGold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = analysis.patternName,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = AmberGoldSoft,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = analysis.patternCategory,
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = analysis.expectedTrendSummary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
            }
        }

        // 3. THIRD: Detailed "WHY UP / WHY DOWN" Educational Lesson
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("why_explanation_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SlateElevated),
            border = BorderStroke(1.dp, CyanInfo.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = "Learn why",
                        tint = CyanInfo,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isHinglish) {
                            "Market ${analysis.direction5Min} Kyu Jayega? (Seekhein)"
                        } else {
                            "Why Market Should Go ${analysis.direction5Min} (Learn)"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = CyanInfo
                    )
                }

                Text(
                    text = analysis.whyExplanation,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
            }
        }

        // 4. FOURTH: Key Levels & Risk Note
        if (analysis.keyLevelsToWatch.isNotBlank() || analysis.riskWarning.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (analysis.keyLevelsToWatch.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Key price levels",
                                tint = BullEmerald,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Column {
                                Text(
                                    text = if (isHinglish) "Dhyan Rakhne Wale Levels" else "Key Levels to Watch",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BullEmerald
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = analysis.keyLevelsToWatch,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    if (analysis.riskWarning.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = "Risk warning",
                                tint = AmberGold,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Column {
                                Text(
                                    text = if (isHinglish) "Risk aur Educational Note" else "Invalidation & Learning Note",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberGold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = analysis.riskWarning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MiniPatternChart(
    candles: List<GuideCandle>,
    isBullish: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (isBullish) BullEmerald else BearCoral
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val padX = 12f
        val padY = 10f
        val chartW = w - padX * 2
        val chartH = h - padY * 2

        // Subtle dashed horizontal baseline
        drawLine(
            color = Color(0xFF25364D),
            start = Offset(padX, h * 0.5f),
            end = Offset(w - padX, h * 0.5f),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        )

        if (candles.isEmpty()) return@Canvas
        val stepX = chartW / candles.size
        val bodyW = (stepX * 0.46f).coerceAtMost(24f)

        candles.forEachIndexed { index, candle ->
            val cx = padX + index * stepX + stepX / 2f
            val yHigh = padY + (1f - candle.high) * chartH
            val yLow = padY + (1f - candle.low) * chartH
            val yOpen = padY + (1f - candle.open) * chartH
            val yClose = padY + (1f - candle.close) * chartH
            val cColor = if (candle.close >= candle.open) BullEmerald else BearCoral

            drawLine(
                color = cColor,
                start = Offset(cx, yHigh),
                end = Offset(cx, yLow),
                strokeWidth = 3f
            )
            val top = minOf(yOpen, yClose)
            val bodyH = kotlin.math.abs(yClose - yOpen).coerceAtLeast(6f)
            drawRoundRect(
                color = cColor,
                topLeft = Offset(cx - bodyW / 2f, top),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        // Direction indicator dot at latest candle
        val last = candles.last()
        val lastX = padX + (candles.size - 0.5f) * stepX
        val lastY = padY + (1f - last.close) * chartH
        drawCircle(
            color = accent.copy(alpha = 0.25f),
            radius = 16f,
            center = Offset(lastX, lastY)
        )
    }
}
