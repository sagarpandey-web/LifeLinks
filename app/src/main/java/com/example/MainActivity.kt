package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppRoutes
import com.example.data.FirestoreUserRepository
import com.example.data.ThemePreference
import com.example.data.resolveFirestoreDatabaseId
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutFromGoogle
import com.example.ui.components.ArticleReaderSheet
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ContactFeedbackScreen
import com.example.ui.screens.DonorAwarenessScreen
import com.example.ui.screens.EducationScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HospitalsScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.OrgansScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RecipientSupportScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.LifeLinkTheme
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TealAccent
import com.example.viewmodel.AiChatViewModel
import com.example.viewmodel.LifeLinkViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1 (REQUIRED): Configure App Check with launch intent before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            LifeLinkRoot()
        }
    }
}

private data class BottomNavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    BottomNavDestination(
        route = AppRoutes.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    BottomNavDestination(
        route = AppRoutes.NEWS,
        labelRes = R.string.nav_news,
        selectedIcon = Icons.Rounded.Newspaper,
        unselectedIcon = Icons.Outlined.Newspaper,
        testTag = "nav_news"
    ),
    BottomNavDestination(
        route = AppRoutes.AI_CHAT,
        labelRes = R.string.nav_ai_chat,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_ai_chat"
    ),
    BottomNavDestination(
        route = AppRoutes.EDUCATION,
        labelRes = R.string.nav_learn,
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_learn"
    ),
    BottomNavDestination(
        route = AppRoutes.PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile"
    )
)

@Composable
fun LifeLinkRoot() {
    val context = LocalContext.current
    val isFirebaseInitialized = remember(context) { FirebaseApp.getApps(context).isNotEmpty() }
    val auth = remember(isFirebaseInitialized) { if (isFirebaseInitialized) Firebase.auth else null }
    val authFlow = remember(auth) { auth?.authStateFlow() ?: flowOf(null) }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = auth?.currentUser)
    var isGuestMode by remember { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            isGuestMode = false
        }
    }

    LaunchedEffect(Unit) {
        delay(1500L)
        showSplash = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val user = currentUser
        if (user == null && !isGuestMode) {
            LifeLinkTheme(darkTheme = true) {
                AuthScreen(
                    onAuthSuccess = { isGuestMode = false },
                    onContinueAsGuest = { isGuestMode = true }
                )
            }
        } else {
            val sessionKey = user?.uid ?: "guest"
            key(sessionKey) {
                AuthenticatedLifeLinkApp(
                    user = user,
                    isFirebaseInitialized = isFirebaseInitialized,
                    onExitGuestToSignIn = { isGuestMode = false }
                )
            }
        }

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(420))
        ) {
            LifeLinkTheme(darkTheme = true) {
                SplashScreen(onSkip = { showSplash = false })
            }
        }
    }
}

@Composable
private fun AuthenticatedLifeLinkApp(
    user: FirebaseUser?,
    isFirebaseInitialized: Boolean,
    onExitGuestToSignIn: () -> Unit
) {
    val uid = user?.uid
    val isGuest = uid == null
    val sessionKey = uid ?: "guest"
    val defaultName = user?.displayName?.trim().orEmpty().ifBlank { if (isGuest) "Guest" else "" }

    val lifeLinkViewModel: LifeLinkViewModel = viewModel(
        key = "lifelink_$sessionKey",
        factory = viewModelFactory {
            initializer {
                val repo = if (uid != null && isFirebaseInitialized) {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val databaseId = resolveFirestoreDatabaseId(app)
                    FirestoreUserRepository(FirebaseFirestore.getInstance(databaseId))
                } else {
                    null
                }
                LifeLinkViewModel(
                    firestoreRepo = repo,
                    currentUserId = uid,
                    googleDisplayName = defaultName
                )
            }
        }
    )

    val aiChatViewModel: AiChatViewModel = viewModel(
        key = "aichat_$sessionKey",
        factory = viewModelFactory {
            initializer {
                val repo = if (uid != null && isFirebaseInitialized) {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val databaseId = resolveFirestoreDatabaseId(app)
                    FirestoreUserRepository(FirebaseFirestore.getInstance(databaseId))
                } else {
                    null
                }
                AiChatViewModel(
                    firestoreRepository = repo,
                    currentUserId = uid,
                    isFirebaseConfigured = isFirebaseInitialized
                )
            }
        }
    )

    val uiState by lifeLinkViewModel.uiState.collectAsStateWithLifecycle()
    val chatState by aiChatViewModel.uiState.collectAsStateWithLifecycle()
    val selectedArticle by lifeLinkViewModel.selectedArticle.collectAsStateWithLifecycle()
    val pendingAiPrompt by lifeLinkViewModel.pendingAiPrompt.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (uiState.preferences.themePreference) {
        ThemePreference.SYSTEM -> systemDark
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    LifeLinkTheme(
        darkTheme = isDarkTheme,
        largeText = uiState.preferences.largeTextEnabled
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: AppRoutes.HOME
        val isTopLevelRoute = topLevelDestinations.any { it.route == currentRoute }

        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(lifeLinkViewModel) {
            lifeLinkViewModel.toastEvents.collect { msg ->
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = msg,
                    duration = SnackbarDuration.Short
                )
            }
        }

        fun navigateTopLevel(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 700.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                shape = RoundedCornerShape(14.dp),
                                containerColor = NavyPrimary,
                                contentColor = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    },
                    bottomBar = {
                        if (isTopLevelRoute && !useNavigationRail) {
                            NavigationBar(
                                windowInsets = WindowInsets.navigationBars,
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp
                            ) {
                                topLevelDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    val label = stringResource(dest.labelRes)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = TealAccent,
                                            selectedTextColor = TealAccent,
                                            indicatorColor = TealAccent.copy(alpha = 0.14f),
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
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
                        if (isTopLevelRoute && useNavigationRail) {
                            NavigationRail(
                                modifier = Modifier.fillMaxHeight(),
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                topLevelDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    val label = stringResource(dest.labelRes)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = TealAccent,
                                            selectedTextColor = TealAccent,
                                            indicatorColor = TealAccent.copy(alpha = 0.14f)
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.HOME,
                            modifier = Modifier.weight(1f),
                            enterTransition = { fadeIn(animationSpec = tween(220)) },
                            exitTransition = { fadeOut(animationSpec = tween(180)) }
                        ) {
                            composable(AppRoutes.HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    isDarkTheme = isDarkTheme,
                                    onToggleTheme = { lifeLinkViewModel.cycleQuickTheme(isDarkTheme) },
                                    onSearchQueryChange = lifeLinkViewModel::updateHomeSearchQuery,
                                    onOpenNews = { navigateTopLevel(AppRoutes.NEWS) },
                                    onOpenAiChat = { navigateTopLevel(AppRoutes.AI_CHAT) },
                                    onOpenDonorAwareness = { navController.navigate(AppRoutes.DONOR_AWARENESS) },
                                    onOpenRecipientSupport = { navController.navigate(AppRoutes.RECIPIENT_SUPPORT) },
                                    onOpenOrgans = { navController.navigate(AppRoutes.ORGANS) },
                                    onOpenHospitals = { navController.navigate(AppRoutes.HOSPITALS) },
                                    onOpenEducation = { tabIndex ->
                                        lifeLinkViewModel.selectEducationTab(tabIndex)
                                        navigateTopLevel(AppRoutes.EDUCATION)
                                    },
                                    onOpenContactFeedback = { navController.navigate(AppRoutes.CONTACT_FEEDBACK) },
                                    onOpenArticle = lifeLinkViewModel::openArticle,
                                    onToggleArticleBookmark = lifeLinkViewModel::toggleArticleBookmark
                                )
                            }

                            composable(AppRoutes.NEWS) {
                                NewsScreen(
                                    bookmarkedNewsIds = uiState.preferences.bookmarkedNewsIds,
                                    onToggleNewsBookmark = lifeLinkViewModel::toggleNewsBookmark,
                                    onAskAiAboutNews = { story ->
                                        lifeLinkViewModel.queueAiPrompt(
                                            "Tell me more about how organ donation saves lives like in this awareness story: \"${story.title}\" (${story.sourceName})."
                                        )
                                        navigateTopLevel(AppRoutes.AI_CHAT)
                                    },
                                    onNotify = lifeLinkViewModel::emitToast
                                )
                            }

                            composable(AppRoutes.AI_CHAT) {
                                AiChatScreen(
                                    chatState = chatState,
                                    pendingPrompt = pendingAiPrompt,
                                    onConsumePendingPrompt = lifeLinkViewModel::consumePendingAiPrompt,
                                    onSendMessage = aiChatViewModel::sendMessage,
                                    onClearChat = {
                                        aiChatViewModel.clearConversation { msg ->
                                            lifeLinkViewModel.emitToast(msg)
                                        }
                                    },
                                    onDismissError = aiChatViewModel::clearError
                                )
                            }

                            composable(AppRoutes.EDUCATION) {
                                EducationScreen(
                                    uiState = uiState,
                                    myths = lifeLinkViewModel.filteredMyths(uiState.educationSearchQuery),
                                    faqs = lifeLinkViewModel.filteredFaqs(uiState.educationSearchQuery),
                                    articles = lifeLinkViewModel.filteredArticles(uiState.educationSearchQuery),
                                    onSearchQueryChange = lifeLinkViewModel::updateEducationSearchQuery,
                                    onSelectTab = lifeLinkViewModel::selectEducationTab,
                                    onOpenArticle = lifeLinkViewModel::openArticle,
                                    onToggleArticleBookmark = lifeLinkViewModel::toggleArticleBookmark
                                )
                            }

                            composable(AppRoutes.PROFILE) {
                                ProfileScreen(
                                    uiState = uiState,
                                    userEmail = user?.email,
                                    isGuest = isGuest,
                                    onSetThemePreference = lifeLinkViewModel::setThemePreference,
                                    onSetDisplayName = lifeLinkViewModel::setDisplayName,
                                    onSetPreferredRegion = lifeLinkViewModel::setPreferredRegion,
                                    onSetLargeText = lifeLinkViewModel::setLargeTextEnabled,
                                    onOpenArticle = lifeLinkViewModel::openArticle,
                                    onOpenNews = { navigateTopLevel(AppRoutes.NEWS) },
                                    onOpenHospitals = { navController.navigate(AppRoutes.HOSPITALS) },
                                    onOpenContactFeedback = { navController.navigate(AppRoutes.CONTACT_FEEDBACK) },
                                    onResetPreferences = lifeLinkViewModel::resetCloudPreferences,
                                    onSignOut = {
                                        if (isGuest) {
                                            onExitGuestToSignIn()
                                        } else {
                                            signOutFromGoogle(
                                                credentialManager = credentialManager,
                                                scope = scope
                                            )
                                        }
                                    }
                                )
                            }

                            composable(
                                route = AppRoutes.ORGANS,
                                enterTransition = { slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn(tween(220)) },
                                exitTransition = { slideOutHorizontally(targetOffsetX = { it / 3 }) + fadeOut(tween(180)) }
                            ) {
                                OrgansScreen(
                                    uiState = uiState,
                                    organs = lifeLinkViewModel.filteredOrgans(uiState),
                                    onSelectFilter = lifeLinkViewModel::selectOrganFilter,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = AppRoutes.HOSPITALS,
                                enterTransition = { slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn(tween(220)) },
                                exitTransition = { slideOutHorizontally(targetOffsetX = { it / 3 }) + fadeOut(tween(180)) }
                            ) {
                                HospitalsScreen(
                                    uiState = uiState,
                                    centers = lifeLinkViewModel.filteredCenters(uiState),
                                    onSearchQueryChange = lifeLinkViewModel::updateHospitalSearchQuery,
                                    onSelectProgram = lifeLinkViewModel::selectHospitalProgram,
                                    onToggleBookmarkedOnly = lifeLinkViewModel::toggleBookmarkedCentersOnly,
                                    onToggleCenterBookmark = lifeLinkViewModel::toggleCenterBookmark,
                                    onNotify = lifeLinkViewModel::emitToast,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = AppRoutes.DONOR_AWARENESS,
                                enterTransition = { slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn(tween(220)) },
                                exitTransition = { slideOutHorizontally(targetOffsetX = { it / 3 }) + fadeOut(tween(180)) }
                            ) {
                                DonorAwarenessScreen(
                                    uiState = uiState,
                                    onBack = { navController.popBackStack() },
                                    onToggleChecklistItem = lifeLinkViewModel::toggleChecklistItem,
                                    onNotify = lifeLinkViewModel::emitToast
                                )
                            }

                            composable(
                                route = AppRoutes.RECIPIENT_SUPPORT,
                                enterTransition = { slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn(tween(220)) },
                                exitTransition = { slideOutHorizontally(targetOffsetX = { it / 3 }) + fadeOut(tween(180)) }
                            ) {
                                RecipientSupportScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenHospitals = {
                                        navController.popBackStack()
                                        navController.navigate(AppRoutes.HOSPITALS)
                                    },
                                    onNotify = lifeLinkViewModel::emitToast
                                )
                            }

                            composable(
                                route = AppRoutes.CONTACT_FEEDBACK,
                                enterTransition = { slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn(tween(220)) },
                                exitTransition = { slideOutHorizontally(targetOffsetX = { it / 3 }) + fadeOut(tween(180)) }
                            ) {
                                ContactFeedbackScreen(
                                    feedbackCount = uiState.preferences.feedbackSubmittedCount,
                                    onBack = { navController.popBackStack() },
                                    onRecordFeedback = lifeLinkViewModel::recordFeedbackLocally,
                                    onNotify = lifeLinkViewModel::emitToast
                                )
                            }
                        }
                    }
                }
            }

            selectedArticle?.let { article ->
                ArticleReaderSheet(
                    article = article,
                    isBookmarked = uiState.preferences.bookmarkedArticleIds.contains(article.id),
                    onToggleBookmark = { lifeLinkViewModel.toggleArticleBookmark(article.id) },
                    onDismiss = lifeLinkViewModel::closeArticle
                )
            }
        }
    }
}
