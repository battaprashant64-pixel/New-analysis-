package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.ChartAnalysis
import com.example.data.model.UserProfile
import com.example.ui.ChartViewModel
import com.example.ui.FirestoreState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BearCoral
import com.example.ui.theme.BearCoralSoft
import com.example.ui.theme.BullEmerald
import com.example.ui.theme.BullEmeraldSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun JournalScreen(
    viewModel: ChartViewModel,
    onSelectAnalysis: (ChartAnalysis) -> Unit,
    onGoToAnalyze: () -> Unit,
    modifier: Modifier = Modifier
) {
    val analysesState by viewModel.analysesState.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val isHinglish = language == UserProfile.LANG_HINGLISH

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when (val state = analysesState) {
            is FirestoreState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BullEmerald)
                }
            }

            is FirestoreState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = BearCoral
                    )
                }
            }

            is FirestoreState.Success -> {
                val items = state.data
                if (items.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_journal),
                            contentDescription = "No saved chart analyses yet",
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(180.dp)
                                .clip(RoundedCornerShape(20.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = if (isHinglish) "Abhi Koi Chart Saved Nahi Hai" else "No Chart Analyses Yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isHinglish) {
                                "Apna pehla trading chart screenshot analyze karein. Saare patterns aur explanations yahan save honge."
                            } else {
                                "Analyze your first trading chart screenshot. Every detected pattern and explanation will sync here."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onGoToAnalyze,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BullEmerald,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("empty_journal_cta")
                        ) {
                            Text(
                                text = if (isHinglish) "Chart Analyze Karein" else "Analyze a Chart",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = if (isHinglish) "Saved Chart Journal (${items.size})" else "Saved Chart Journal (${items.size})",
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                        }
                        items(items, key = { it.id }) { analysis ->
                            JournalAnalysisCard(
                                analysis = analysis,
                                onClick = { onSelectAnalysis(analysis) },
                                onDelete = { viewModel.deleteAnalysis(analysis.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalAnalysisCard(
    analysis: ChartAnalysis,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val isUp = analysis.isBullish
    val accent = if (isUp) BullEmerald else BearCoral
    val soft = if (isUp) BullEmeraldSoft else BearCoralSoft

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("journal_item_${analysis.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = soft,
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isUp) {
                                Icons.AutoMirrored.Filled.TrendingUp
                            } else {
                                Icons.AutoMirrored.Filled.TrendingDown
                            },
                            contentDescription = analysis.direction5Min,
                            tint = accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "5M ${analysis.direction5Min} · ${analysis.confidencePercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = analysis.assetLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete analysis",
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = analysis.patternName,
                style = MaterialTheme.typography.titleMedium,
                color = AmberGold
            )

            Text(
                text = analysis.whyExplanation,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
