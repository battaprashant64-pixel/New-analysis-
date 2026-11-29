package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.onGoogleSignInClicked
import com.example.data.model.UserProfile
import com.example.ui.ChartViewModel
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldSoft
import com.example.ui.theme.BearCoral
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
fun PlanScreen(
    viewModel: ChartViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val accessState by viewModel.accessState.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val isPlanUpdating by viewModel.isPlanUpdating.collectAsStateWithLifecycle()
    val planMessage by viewModel.planActionMessage.collectAsStateWithLifecycle()

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val isHinglish = language == UserProfile.LANG_HINGLISH
    val isGuest = accessState.isGuest
    val isPro = accessState.isProActive
    val daysLeft = accessState.daysRemaining

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("plan_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = "ChartGuru Plans",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            // Tier 1: Without Login (7 Days Free)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(
                    1.dp,
                    if (isGuest) CyanInfo.copy(alpha = 0.65f) else HairlineBorder
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PersonOutline,
                                contentDescription = null,
                                tint = CyanInfo,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isHinglish) "Without Login (Guest)" else "Without Login (Guest)",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Surface(
                            color = SlateElevated,
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = if (isGuest) {
                                    if (accessState.isTrialActive) "ACTIVE · $daysLeft/7 DAYS" else "EXPIRED"
                                } else {
                                    "7 DAYS FREE"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isGuest && !accessState.isTrialActive) BearCoral else CyanInfo,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isHinglish) {
                            "Bina login kiye aap 7 din tak free chart screenshot analyze kar sakte hain aur pattern seekh sakte hain."
                        } else {
                            "Use the AI chart pattern analyzer & 5m direction lessons free for 7 days without signing in."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // Tier 2: With Google Login (1st Month Free -> ₹1,299/mo)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = AmberGoldSoft,
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CardGiftcard,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "WITH GOOGLE LOGIN · 1ST MONTH FREE",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold
                            )
                        }
                    }

                    Text(
                        text = if (isHinglish) {
                            "Login Karein: 1 Month Bilkul Free, Fir ₹1,299 / Month"
                        } else {
                            "Sign In: First 30 Days Free, Then ₹1,299 / Month"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "₹0",
                            style = MaterialTheme.typography.displaySmall,
                            color = BullEmerald
                        )
                        Text(
                            text = "Month 1  →  ₹1,299 INR / month afterwards",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    if (!isGuest) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SlateElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Current Account Status",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = if (isPro) {
                                            "ChartGuru Pro Active (₹1,299/mo)"
                                        } else if (accessState.isTrialActive) {
                                            "1-Month Free Trial Active ($daysLeft/30 days left)"
                                        } else {
                                            "1-Month Free Trial Ended"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isPro) BullEmerald else AmberGold
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.WorkspacePremium,
                                    contentDescription = null,
                                    tint = if (isPro) BullEmerald else AmberGold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Benefits list
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isHinglish) "Login + Pro Plan Me Kya Milega" else "What Is Included",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    PlanBenefitItem("1st Month (30 Days) Free upon Google Sign-In")
                    PlanBenefitItem("Instant Next 5-Minute UP / DOWN Directional Bias")
                    PlanBenefitItem("Pattern Detection + Deep 'Why' Lessons (Hinglish & English)")
                    PlanBenefitItem("Cloud-Synced Trade Pattern Journal Across Devices")
                    PlanBenefitItem("₹1,299/month after 30-day free trial ends")
                }
            }

            if (authError != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BearCoral.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, BearCoral.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = authError!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BearCoral,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (planMessage != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BullEmeraldSoft,
                    border = BorderStroke(1.dp, BullEmerald.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = planMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BullEmerald,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (isGuest) {
                Button(
                    onClick = {
                        authError = null
                        isSigningIn = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isSigningIn = false
                            },
                            onAuthError = { err ->
                                isSigningIn = false
                                authError = err
                            },
                            scope = coroutineScope,
                            onAuthCancelled = {
                                isSigningIn = false
                            }
                        )
                    },
                    enabled = !isSigningIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("plan_google_signin_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BullEmerald,
                        contentColor = ObsidianBg
                    )
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = ObsidianBg,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = if (isHinglish) {
                                "Sign in with Google · 1 Month Free Paayein"
                            } else {
                                "Sign in with Google · Unlock 1 Month Free"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Button(
                    onClick = { viewModel.activateProPlan() },
                    enabled = !isPro && !isPlanUpdating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("activate_pro_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberGold,
                        contentColor = ObsidianBg,
                        disabledContainerColor = BullEmeraldSoft,
                        disabledContentColor = BullEmerald
                    )
                ) {
                    if (isPlanUpdating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = ObsidianBg,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = if (isPro) {
                                "Pro Plan Active (₹1,299/mo)"
                            } else if (isHinglish) {
                                "₹1,299/Month Pro Plan Activate Karein"
                            } else {
                                "Activate Pro Plan (₹1,299/mo)"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = "Without login: 7 days free on this device. With Google Sign-In: 1st month free, then ₹1,299 INR/month (demo preview mode).",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PlanBenefitItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = BullEmerald,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}
