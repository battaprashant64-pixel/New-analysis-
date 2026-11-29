package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.ai.ChartAiAnalyzer
import com.example.data.local.GuestPreferencesStore
import com.example.data.model.ChartAnalysis
import com.example.data.repository.ChartRepository
import com.example.firebase.configureAppCheck
import com.example.ui.ChartViewModel
import com.example.ui.screens.AnalysisDetailScreen
import com.example.ui.screens.AnalyzeScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.PlanScreen
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldSoft
import com.example.ui.theme.BullEmerald
import com.example.ui.theme.BullEmeraldSoft
import com.example.ui.theme.ChartGuruTheme
import com.example.ui.theme.CyanInfo
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val ROUTE_ANALYZE = "analyze"
private const val ROUTE_LEARN = "learn"
private const val ROUTE_JOURNAL = "journal"
private const val ROUTE_PLAN = "plan"
private const val ROUTE_SIGN_IN = "sign_in"
private const val ROUTE_DETAIL = "analysis_detail"

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before setContent or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            ChartGuruTheme {
                ChartGuruRoot()
            }
        }
    }
}

@Composable
fun ChartGuruRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    val sessionKey = user?.uid ?: "guest"
    key(sessionKey) {
        val chartViewModel: ChartViewModel = viewModel(
            key = sessionKey,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val guestStore = GuestPreferencesStore(app)
                    val repository = if (user != null) {
                        val databaseId = app.getString(R.string.firestore_database_id)
                        ChartRepository(FirebaseFirestore.getInstance(databaseId))
                    } else {
                        null
                    }
                    ChartViewModel(
                        repository = repository,
                        guestStore = guestStore,
                        analyzer = ChartAiAnalyzer(),
                        currentUserId = user?.uid,
                        currentUserName = user?.displayName ?: "Trader",
                        currentUserEmail = user?.email
                    )
                }
            }
        )
        ChartGuruShell(
            viewModel = chartViewModel,
            onSignOut = {
                signOut(credentialManager = credentialManager, scope = scope)
            }
        )
    }
}

@Composable
private fun ChartGuruShell(
    viewModel: ChartViewModel,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_ANALYZE
    var selectedDetail by remember { mutableStateOf<ChartAnalysis?>(null) }

    val accessState by viewModel.accessState.collectAsStateWithLifecycle()
    val isGuest = accessState.isGuest
    val isPro = accessState.isProActive

    val tabs = remember {
        listOf(
            NavTabItem(
                route = ROUTE_ANALYZE,
                label = "Analyze",
                selectedIcon = Icons.Filled.AutoAwesome,
                unselectedIcon = Icons.Outlined.AutoAwesome
            ),
            NavTabItem(
                route = ROUTE_LEARN,
                label = "Learn",
                selectedIcon = Icons.Filled.School,
                unselectedIcon = Icons.Outlined.School
            ),
            NavTabItem(
                route = ROUTE_JOURNAL,
                label = "Journal",
                selectedIcon = Icons.Filled.Bookmark,
                unselectedIcon = Icons.Outlined.BookmarkBorder
            )
        )
    }

    val isTopLevelRoute = currentRoute in setOf(ROUTE_ANALYZE, ROUTE_LEARN, ROUTE_JOURNAL)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                if (isTopLevelRoute) {
                    val badgeColor = when {
                        isPro -> BullEmerald
                        isGuest -> CyanInfo
                        else -> AmberGold
                    }
                    Surface(
                        color = ObsidianBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .heightIn(min = 56.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CandlestickChart,
                                    contentDescription = null,
                                    tint = BullEmerald,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "ChartGuru",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .clickable {
                                            navController.navigate(ROUTE_PLAN) {
                                                launchSingleTop = true
                                            }
                                        }
                                        .testTag("topbar_plan_pill"),
                                    shape = RoundedCornerShape(50.dp),
                                    color = if (isPro) BullEmeraldSoft else AmberGoldSoft,
                                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.WorkspacePremium,
                                            contentDescription = "Subscription plan",
                                            tint = badgeColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = when {
                                                isPro -> "PRO"
                                                isGuest -> "${accessState.daysRemaining}D FREE"
                                                else -> "1M FREE"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = badgeColor,
                                            maxLines = 1
                                        )
                                    }
                                }

                                if (isGuest) {
                                    Surface(
                                        modifier = Modifier
                                            .clickable {
                                                navController.navigate(ROUTE_SIGN_IN) {
                                                    launchSingleTop = true
                                                }
                                            }
                                            .testTag("topbar_login_button"),
                                        shape = RoundedCornerShape(50.dp),
                                        color = BullEmeraldSoft,
                                        border = BorderStroke(1.dp, BullEmerald.copy(alpha = 0.55f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AccountCircle,
                                                contentDescription = "Sign in with Google",
                                                tint = BullEmerald,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "LOGIN",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BullEmerald,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                } else {
                                    IconButton(
                                        onClick = onSignOut,
                                        modifier = Modifier.testTag("sign_out_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Logout,
                                            contentDescription = "Sign out",
                                            tint = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (isTopLevelRoute && !useNavRail) {
                    NavigationBar(
                        containerColor = MidnightSurface,
                        tonalElevation = 0.dp
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(ROUTE_ANALYZE) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianBg,
                                    selectedTextColor = BullEmerald,
                                    indicatorColor = BullEmerald,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useNavRail) {
                    NavigationRail(
                        containerColor = MidnightSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.size(16.dp))
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(ROUTE_ANALYZE) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBg,
                                    selectedTextColor = BullEmerald,
                                    indicatorColor = BullEmerald,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_ANALYZE
                    ) {
                        composable(ROUTE_ANALYZE) {
                            AnalyzeScreen(
                                viewModel = viewModel,
                                onOpenPlan = {
                                    navController.navigate(ROUTE_PLAN) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                        composable(ROUTE_LEARN) {
                            LearnScreen(viewModel = viewModel)
                        }
                        composable(ROUTE_JOURNAL) {
                            JournalScreen(
                                viewModel = viewModel,
                                onSelectAnalysis = { analysis ->
                                    selectedDetail = analysis
                                    navController.navigate(ROUTE_DETAIL) {
                                        launchSingleTop = true
                                    }
                                },
                                onGoToAnalyze = {
                                    navController.navigate(ROUTE_ANALYZE) {
                                        popUpTo(ROUTE_ANALYZE) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                        composable(ROUTE_PLAN) {
                            PlanScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(ROUTE_SIGN_IN) {
                            AuthScreen(
                                onAuthSuccess = { navController.popBackStack() },
                                onContinueAsGuest = { navController.popBackStack() }
                            )
                        }
                        composable(ROUTE_DETAIL) {
                            val detail = selectedDetail
                            if (detail != null) {
                                AnalysisDetailScreen(
                                    analysis = detail,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
