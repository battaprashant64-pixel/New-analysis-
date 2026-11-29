package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.UserProfile
import com.example.ui.AnalysisUiState
import com.example.ui.ChartViewModel
import com.example.ui.FirestoreState
import com.example.ui.components.AnalysisResultSection
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldSoft
import com.example.ui.theme.BearCoral
import com.example.ui.theme.BullEmerald
import com.example.ui.theme.BullEmeraldSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun AnalyzeScreen(
    viewModel: ChartViewModel,
    onOpenPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val selectedBitmap by viewModel.selectedBitmap.collectAsStateWithLifecycle()
    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val accessState by viewModel.accessState.collectAsStateWithLifecycle()
    val isHinglish = language == UserProfile.LANG_HINGLISH

    LaunchedEffect(analysisState) {
        if (analysisState is AnalysisUiState.Success ||
            analysisState is AnalysisUiState.NotAChart ||
            analysisState is AnalysisUiState.Error
        ) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    decodeBitmapFromUri(context, uri)
                }
                if (bitmap != null) {
                    viewModel.setChartImage(bitmap, uri)
                } else {
                    viewModel.reportImageLoadError(
                        if (isHinglish) {
                            "Screenshot load nahi ho paya. Kripya PNG/JPG trading chart screenshot dobara chunein."
                        } else {
                            "Could not read the selected image. Please pick another PNG or JPG chart screenshot."
                        }
                    )
                }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Trial / Plan Banner
            PlanMiniBanner(
                access = accessState,
                isHinglish = isHinglish,
                onClick = onOpenPlan
            )

            // Language Switcher Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHinglish) "Chart Screenshot Analyzer" else "Chart Screenshot Analyzer",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isHinglish) {
                            "Screenshot upload karein — Next 5 min UP/DOWN & pattern seekhein"
                        } else {
                            "Upload a chart screenshot to get 5m outlook & pattern lesson"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SlateCard,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        LanguageChip(
                            label = "Hinglish",
                            selected = isHinglish,
                            onClick = { viewModel.setLanguage(UserProfile.LANG_HINGLISH) },
                            modifier = Modifier.testTag("lang_hinglish_btn")
                        )
                        LanguageChip(
                            label = "English",
                            selected = !isHinglish,
                            onClick = { viewModel.setLanguage(UserProfile.LANG_ENGLISH) },
                            modifier = Modifier.testTag("lang_english_btn")
                        )
                    }
                }
            }

            // Chart Screenshot Picker / Preview Card
            if (selectedBitmap == null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_chart_card")
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                    border = BorderStroke(1.5.dp, BullEmerald.copy(alpha = 0.4f))
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_chart_hero),
                                contentDescription = "Trading chart preview banner",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                ObsidianBg.copy(alpha = 0.25f),
                                                SlateCard
                                            )
                                        )
                                    )
                            )
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianBg.copy(alpha = 0.85f),
                                border = BorderStroke(1.5.dp, BullEmerald)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.AddPhotoAlternate,
                                        contentDescription = "Pick chart screenshot",
                                        tint = BullEmerald,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isHinglish) "Trading Chart Screenshot Rakhein" else "Select Trading Chart Screenshot",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (isHinglish) {
                                    "TradingView, Zerodha, Groww, Angel One ya Binance ka screenshot upload karein"
                                } else {
                                    "Pick a screenshot from TradingView, broker apps, or crypto exchanges"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("pick_screenshot_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BullEmerald,
                                    contentColor = ObsidianBg
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isHinglish) "Gallery Se Chart Chunein" else "Pick Chart Screenshot",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Quick Practice Charts for instant learning & testing
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateElevated),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CandlestickChart,
                                contentDescription = "Practice charts",
                                tint = AmberGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isHinglish) {
                                    "Practice Chart Se Turant Seekhein"
                                } else {
                                    "Try a Practice Chart Snapshot"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.loadAndAnalyzePracticeChart(
                                        bullishSetup = true,
                                        onRequireUpgrade = onOpenPlan
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("practice_bullish_btn"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BullEmerald.copy(alpha = 0.6f)),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "NIFTY 5m Setup",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BullEmerald
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.loadAndAnalyzePracticeChart(
                                        bullishSetup = false,
                                        onRequireUpgrade = onOpenPlan
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("practice_bearish_btn"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BearCoral.copy(alpha = 0.6f)),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "BANKNIFTY 5m Setup",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BearCoral
                                )
                            }
                        }
                    }
                }
            } else {
                // Selected Chart Screenshot Preview + Analyze Button
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianBg)
                        ) {
                            Image(
                                bitmap = selectedBitmap!!.asImageBitmap(),
                                contentDescription = "Selected trading chart screenshot",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                            IconButton(
                                onClick = { viewModel.clearChartImage() },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(40.dp)
                                    .background(ObsidianBg.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove chart image",
                                    tint = TextPrimary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(0.42f)
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Change", color = TextPrimary)
                            }

                            Button(
                                onClick = { viewModel.analyzeCurrentChart(onRequireUpgrade = onOpenPlan) },
                                enabled = analysisState !is AnalysisUiState.Analyzing,
                                modifier = Modifier
                                    .weight(0.58f)
                                    .height(52.dp)
                                    .testTag("analyze_chart_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BullEmerald,
                                    contentColor = ObsidianBg
                                )
                            ) {
                                if (analysisState is AnalysisUiState.Analyzing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = ObsidianBg,
                                        strokeWidth = 2.5.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isHinglish) "Chart Padh Raha Hai..." else "Analyzing...",
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isHinglish) "5m Pattern Check Karein" else "Analyze 5m Pattern",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Results / Status Handling
            AnimatedVisibility(visible = analysisState is AnalysisUiState.NotAChart) {
                val msg = (analysisState as? AnalysisUiState.NotAChart)?.reason.orEmpty()
                StatusMessageCard(
                    title = if (isHinglish) "Valid Chart Screenshot Chahiye" else "Not a Trading Chart",
                    message = msg,
                    accent = AmberGold
                )
            }

            AnimatedVisibility(visible = analysisState is AnalysisUiState.Error) {
                val msg = (analysisState as? AnalysisUiState.Error)?.message.orEmpty()
                StatusMessageCard(
                    title = if (isHinglish) "Analysis Error" else "Analysis Failed",
                    message = msg,
                    accent = BearCoral
                )
            }

            AnimatedVisibility(visible = analysisState is AnalysisUiState.Success) {
                val result = (analysisState as? AnalysisUiState.Success)?.analysis
                if (result != null) {
                    AnalysisResultSection(analysis = result)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PlanMiniBanner(
    access: com.example.ui.AccessUiState,
    isHinglish: Boolean,
    onClick: () -> Unit
) {
    val isPro = access.isProActive
    val isTrial = access.isTrialActive
    val daysLeft = access.daysRemaining
    val accent = when {
        isPro -> BullEmerald
        isTrial -> AmberGold
        else -> BearCoral
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("plan_status_banner"),
        shape = RoundedCornerShape(14.dp),
        color = if (isPro) BullEmeraldSoft else AmberGoldSoft,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        isPro -> "ChartGuru Pro Active · ₹1,299/mo"
                        access.isGuest && isTrial -> if (isHinglish) {
                            "Without Login: 7 Days Free · $daysLeft din bache"
                        } else {
                            "Guest Free Trial · $daysLeft of 7 days left"
                        }
                        access.isGuest && !isTrial -> if (isHinglish) {
                            "7-Day Free Trial Samapt · Login Karein (1 Month Free)"
                        } else {
                            "7-Day Guest Trial Ended · Sign in for 1 Month Free"
                        }
                        isTrial -> if (isHinglish) {
                            "1st Month Free Trial · $daysLeft din bache hain"
                        } else {
                            "1st Month Free Trial · $daysLeft of 30 days left"
                        }
                        else -> if (isHinglish) {
                            "Free Month Samapt · ₹1,299/mo Pro Unlock Karein"
                        } else {
                            "Free Month Ended · Upgrade for ₹1,299/mo"
                        }
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
                Text(
                    text = when {
                        isPro -> "Unlimited AI chart pattern scans & 5m lessons unlocked"
                        access.isGuest -> if (isHinglish) {
                            "Google Login par 1 Month Free, uske baad ₹1,299/month"
                        } else {
                            "Sign in with Google to get 1 Month Free, then ₹1,299/month"
                        }
                        else -> "1st month ₹0 · Uske baad ₹1,299/month"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Text(
                text = when {
                    isPro -> "PRO"
                    access.isGuest -> "1 MO FREE"
                    else -> "VIEW PLAN"
                },
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
    }
}

@Composable
private fun LanguageChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(9.dp),
        color = if (selected) BullEmerald else Color.Transparent
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) ObsidianBg else TextSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun StatusMessageCard(
    title: String,
    message: String,
    accent: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = accent)
                Text(text = message, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun decodeBitmapFromUri(context: android.content.Context, uri: Uri): Bitmap? {
    val rawBitmap = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = true
            }
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (_: Exception) {
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } catch (_: Exception) {
            null
        }
    } ?: return null

    // Downscale oversized screenshots cleanly to avoid memory pressure and speed up AI analysis
    val maxDim = 1600
    val longest = max(rawBitmap.width, rawBitmap.height)
    return if (longest > maxDim) {
        val scale = maxDim.toFloat() / longest.toFloat()
        val targetW = (rawBitmap.width * scale).roundToInt().coerceAtLeast(1)
        val targetH = (rawBitmap.height * scale).roundToInt().coerceAtLeast(1)
        Bitmap.createScaledBitmap(rawBitmap, targetW, targetH, true)
    } else {
        rawBitmap
    }
}
