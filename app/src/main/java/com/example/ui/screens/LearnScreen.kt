package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PatternCatalog
import com.example.data.model.PatternGuideItem
import com.example.data.model.UserProfile
import com.example.ui.ChartViewModel
import com.example.ui.components.MiniPatternChart
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BearCoral
import com.example.ui.theme.BearCoralSoft
import com.example.ui.theme.BullEmerald
import com.example.ui.theme.BullEmeraldSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LearnScreen(
    viewModel: ChartViewModel,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val isHinglish = language == UserProfile.LANG_HINGLISH
    var filter by remember { mutableStateOf("ALL") }

    val filteredPatterns = remember(filter) {
        when (filter) {
            "UP" -> PatternCatalog.patterns.filter { it.expectedDirection == "UP" }
            "DOWN" -> PatternCatalog.patterns.filter { it.expectedDirection == "DOWN" }
            else -> PatternCatalog.patterns
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isHinglish) "Pattern Academy (Seekhein)" else "Pattern Academy",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isHinglish) {
                            "Har candlestick aur chart pattern kyu UP ya DOWN jata hai, diagram se samjhein."
                        } else {
                            "Master how candlestick and breakout patterns drive 5-minute market direction."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChipPill("All (${PatternCatalog.patterns.size})", filter == "ALL") {
                            filter = "ALL"
                        }
                        FilterChipPill("Bullish UP", filter == "UP") {
                            filter = "UP"
                        }
                        FilterChipPill("Bearish DOWN", filter == "DOWN") {
                            filter = "DOWN"
                        }
                    }
                }
            }

            items(filteredPatterns, key = { it.id }) { pattern ->
                PatternGuideCard(
                    pattern = pattern,
                    isHinglish = isHinglish
                )
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag("learn_filter_$text"),
        shape = RoundedCornerShape(50.dp),
        color = if (selected) BullEmerald else SlateCard,
        border = BorderStroke(1.dp, if (selected) BullEmerald else HairlineBorder)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) ObsidianBg else TextSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun PatternGuideCard(
    pattern: PatternGuideItem,
    isHinglish: Boolean
) {
    val isUp = pattern.expectedDirection == "UP"
    val accent = if (isUp) BullEmerald else BearCoral
    val soft = if (isUp) BullEmeraldSoft else BearCoralSoft

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pattern.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = pattern.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberGold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = soft,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isUp) {
                                Icons.AutoMirrored.Filled.TrendingUp
                            } else {
                                Icons.AutoMirrored.Filled.TrendingDown
                            },
                            contentDescription = pattern.expectedDirection,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isUp) "GOES UP" else "GOES DOWN",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                }
            }

            // Custom Canvas Candlestick Illustration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(ObsidianBg, RoundedCornerShape(14.dp))
                    .padding(8.dp)
            ) {
                MiniPatternChart(
                    candles = pattern.candles,
                    isBullish = isUp,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Text(
                text = if (isHinglish) pattern.hinglishExplanation else pattern.englishExplanation,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SlateElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Confirmation tip",
                        tint = BullEmerald,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = pattern.keyConfirmationTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
