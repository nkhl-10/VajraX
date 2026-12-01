package com.vajrax.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.vajrax.app.AppViewModel
import com.vajrax.domain.repository.TrackerRepository
import com.vajrax.domain.usecase.PreferencesService
import com.vajrax.platform.LocalPlatformActions
import com.vajrax.presentation.mvi.MviViewModel
import com.vajrax.resources.*
import com.vajrax.ui.ads.rememberBreakAd
import com.vajrax.ui.components.FloatingPillNavBar
import com.vajrax.ui.components.FloatingPillNavRail
import com.vajrax.ui.components.NavRailWidth
import com.vajrax.ui.designsystem.CenteredPane
import com.vajrax.ui.designsystem.LocalNavClearance
import com.vajrax.ui.designsystem.LocalReminderAccess
import com.vajrax.ui.designsystem.LocalVxSnackbar
import com.vajrax.ui.designsystem.RailMinWidth
import com.vajrax.ui.designsystem.ReadableWidth
import com.vajrax.ui.designsystem.ReminderAccess
import com.vajrax.ui.features.account.AccountEffect
import com.vajrax.ui.features.account.AccountIntent
import com.vajrax.ui.features.account.AccountScreen
import com.vajrax.ui.features.account.AccountSection
import com.vajrax.ui.features.account.AccountUiState
import com.vajrax.ui.features.account.AccountViewModel
import com.vajrax.ui.features.account.AuthMode
import com.vajrax.ui.features.builder.TemplateBuilderScreen
import com.vajrax.ui.features.builder.TemplateBuilderViewModel
import com.vajrax.ui.features.calendar.CalendarScreen
import com.vajrax.ui.features.calendar.CalendarViewModel
import com.vajrax.ui.features.discover.DiscoverScreen
import com.vajrax.ui.features.discover.DiscoverViewModel
import com.vajrax.ui.features.legal.LegalDoc
import com.vajrax.ui.features.legal.LegalScreen
import com.vajrax.ui.features.onboarding.OnboardingIntent
import com.vajrax.ui.features.onboarding.OnboardingScreen
import com.vajrax.ui.features.onboarding.OnboardingStep
import com.vajrax.ui.features.onboarding.OnboardingViewModel
import com.vajrax.ui.features.profile.ProfileScreen
import com.vajrax.ui.features.profile.ProfileViewModel
import com.vajrax.ui.features.report.ReportScreen
import com.vajrax.ui.features.report.ReportViewModel
import com.vajrax.ui.features.routine.HabitDetailScreen
import com.vajrax.ui.features.routine.HabitDetailViewModel
import com.vajrax.ui.features.routine.RoutineScreen
import com.vajrax.ui.features.routine.RoutineViewModel
import com.vajrax.ui.features.splash.SplashScreen
import com.vajrax.ui.features.templates.ActivationEffect
import com.vajrax.ui.features.templates.ActivationIntent
import com.vajrax.ui.features.templates.ActivationViewModel
import com.vajrax.ui.features.templates.CustomizeScreen
import com.vajrax.ui.features.templates.TemplateDetailScreen
import com.vajrax.ui.features.today.TodayScreen
import com.vajrax.ui.features.today.TodayViewModel
import com.vajrax.ui.theme.LuminaTheme
import com.vajrax.ui.theme.VxShape
import com.vajrax.ui.theme.VxSpace
import com.vajrax.ui.utils.PlatformBackHandler
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.getKoin
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

enum class NavTabType { HOME, CALENDAR, DISCOVER, REPORT, PROFILE }

/** [label] is the fallback; the nav bar shows [labelRes] so tab names follow the app language. */
data class NavTabItem(val label: String, val type: NavTabType, val route: Any, val labelRes: StringResource? = null)

// ---------------------------------------------------------------- type-safe routes

@Serializable object SplashRoute
@Serializable object OnboardingRoute
@Serializable object HomeRoute
@Serializable object CalendarRoute
@Serializable object DiscoverRoute
@Serializable object ReportRoute
@Serializable object ProfileRoute
@Serializable data class TemplateRoute(val id: String, val fromOnboarding: Boolean = false)
@Serializable data class CustomizeRoute(val id: String, val fromOnboarding: Boolean = false)
@Serializable data class BuilderRoute(val id: String? = null)

/** My routine; [add] opens the new-habit sheet right away (Today's "Add habit"). */
@Serializable data class RoutineRoute(val add: Boolean = false)
@Serializable data class HabitRoute(val id: String)
@Serializable data class LegalRoute(val doc: String)

/** Sign in / create account / reset password; [gate] = the web app's start screen (no way back). */
@Serializable data class AccountRoute(val mode: String = "SIGN_IN", val fromOnboarding: Boolean = false, val gate: Boolean = false)

private val tabs = listOf(
    NavTabItem("Home", NavTabType.HOME, HomeRoute, Res.string.nav_home),
    NavTabItem("Calendar", NavTabType.CALENDAR, CalendarRoute, Res.string.nav_calendar),
    NavTabItem("Discover", NavTabType.DISCOVER, DiscoverRoute, Res.string.nav_discover),
    NavTabItem("Report", NavTabType.REPORT, ReportRoute, Res.string.nav_report),
    NavTabItem("Profile", NavTabType.PROFILE, ProfileRoute, Res.string.nav_profile)
)

/** Creates a screen-scoped view model that is cleared when the destination leaves composition. */
@Composable
private fun <T : MviViewModel<*, *, *>> rememberScreenViewModel(key: Any?, factory: () -> T): T {
    val vm = remember(key) { factory() }
    DisposableEffect(vm) { onDispose { vm.onCleared() } }
    return vm
}

/**
 * Screens you drill into from a tab (template, customize, builder, routine, habit). They push in
 * from the right and pop back to the right, so the direction of travel shows depth; switching
 * between peer tabs stays a quick crossfade.
 */
private fun NavDestination.isDrillIn(): Boolean =
    hasRoute(TemplateRoute::class) || hasRoute(CustomizeRoute::class) || hasRoute(BuilderRoute::class) ||
        hasRoute(RoutineRoute::class) || hasRoute(HabitRoute::class) || hasRoute(LegalRoute::class) ||
        hasRoute(AccountRoute::class)

/** Room a top-level screen leaves for the rail on its left (rail plus its margin to the screen edge). */
private val RailSpace = NavRailWidth + 16.dp

/** Where a top-level screen starts: after the rail on large screens, at the edge on phones. */
private val LocalTabStartInset = staticCompositionLocalOf { 0.dp }

/** A top-level (tab) screen, at most [maxWidth] wide and centred in the room next to the rail. */
@Composable
private fun TabPane(
    startInset: Dp = LocalTabStartInset.current,
    maxWidth: Dp = Dp.Unspecified,
    content: @Composable BoxScope.() -> Unit
) {
    Box(Modifier.fillMaxSize().padding(start = startInset), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = maxWidth).fillMaxSize(), content = content)
    }
}

/**
 * Any other screen (details, editors, onboarding): one readable column, centred on large screens.
 * Apps targeting API 36 can't lock orientation on tablets and unfolded foldables.
 */
@Composable
private fun PagePane(content: @Composable BoxScope.() -> Unit) = CenteredPane(ReadableWidth, content = content)

private const val PUSH_MS = 260
private const val LEAVE_MS = 180

/** Shows a screen's load error with Retry in place of the screen; returns true when it did. */
@Composable
private fun loadErrorShown(vm: MviViewModel<*, *, *>): Boolean {
    val error by vm.loadError.collectAsState()
    val message = error ?: return false
    Box(
        Modifier.fillMaxSize().background(LuminaTheme.colors.background).statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        com.vajrax.ui.designsystem.ErrorState(message, onRetry = vm::retryLoad)
    }
    return true
}

private fun NavHostController.switchTab(route: Any) {
    navigate(route) {
        popUpTo(HomeRoute) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.resetTo(route: Any) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
fun MainNavigation(appViewModel: AppViewModel) {
    val colors = LuminaTheme.colors
    val appState by appViewModel.state.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val destination = entry?.destination
    val currentTab = tabs.firstOrNull { tab -> destination?.hasRoute(tab.route::class) == true }?.type
    val snackbarHost = remember { SnackbarHostState() }
    val backdrop = rememberGraphicsLayer()
    var contentOrigin by remember { mutableStateOf(Offset.Zero) }
    val platform = LocalPlatformActions.current
    val blurSupported = platform.supportsBackdropBlur
    val openHabitRequest by platform.openHabitRequest.collectAsState()

    val todayVm = koinInject<TodayViewModel>()
    val calendarVm = koinInject<CalendarViewModel>()
    val discoverVm = koinInject<DiscoverViewModel>()
    val reportVm = koinInject<ReportViewModel>()
    val profileVm = koinInject<ProfileViewModel>()
    val onboardingVm = koinInject<OnboardingViewModel>()
    val activationVm = koinInject<ActivationViewModel>()
    val accountVm = koinInject<AccountViewModel>()
    val accountState by accountVm.uiState.collectAsStateWithLifecycle()
    val koin = getKoin()

    // A widget asked to open a habit: go to Home (after splash / onboarding), which handles it.
    LaunchedEffect(openHabitRequest, destination) {
        val d = destination ?: return@LaunchedEffect
        if (openHabitRequest == null || d.hasRoute(SplashRoute::class) || d.hasRoute(OnboardingRoute::class)) return@LaunchedEffect
        // Wait while the user edits something unsaved; Home opens the habit once they leave.
        val editing = d.hasRoute(BuilderRoute::class) || d.hasRoute(CustomizeRoute::class) ||
            d.hasRoute(RoutineRoute::class) || d.hasRoute(HabitRoute::class)
        if (editing) return@LaunchedEffect
        if (!d.hasRoute(HomeRoute::class)) navController.switchTab(HomeRoute)
    }

    // Account messages (signed in, signed out elsewhere, deleted) wherever the user is.
    LaunchedEffect(accountVm) {
        accountVm.effect.collect { e ->
            when (e) {
                is AccountEffect.Message -> launch { snackbarHost.showSnackbar(e.text) }
                AccountEffect.LocalDataRemoved -> {
                    appViewModel.resetToOnboarding()
                    onboardingVm.sendIntent(OnboardingIntent.Restart)
                    navController.resetTo(if (platform.requiresAccount) AccountRoute(gate = true) else OnboardingRoute)
                }
                else -> Unit
            }
        }
    }

    // The web app keeps its data in the account: signed out, it shows sign-in.
    LaunchedEffect(accountState.signedIn, destination) {
        val d = destination ?: return@LaunchedEffect
        val exempt = d.hasRoute(SplashRoute::class) || d.hasRoute(LegalRoute::class) || d.hasRoute(AccountRoute::class)
        if (platform.requiresAccount && !accountState.signedIn && !exempt) navController.resetTo(AccountRoute(gate = true))
    }

    // A routine started from Discover is a natural break: the full-screen ad may show there (rarely,
    // see BreakAd). Never after the onboarding routine.
    val breakAd = rememberBreakAd()
    LaunchedEffect(activationVm) {
        activationVm.effect.collect { e ->
            if (e is ActivationEffect.Activated) {
                val entry = navController.currentBackStackEntry
                val fromDiscover = entry?.destination?.hasRoute(CustomizeRoute::class) == true &&
                    !entry.toRoute<CustomizeRoute>().fromOnboarding
                // The ad covers the moment right after "Start my routine"; Home opens behind it only
                // when it closes, so no ad can appear under a finger already tapping Home.
                if (fromDiscover) breakAd.showAtBreak { navController.resetTo(HomeRoute) } else navController.resetTo(HomeRoute)
            }
        }
    }

    // Reminders work only with the app setting on and notification permission granted; the
    // permission can change in Android settings, so it is re-read whenever the app resumes.
    val preferences = koinInject<PreferencesService>()
    val remindersSetting by remember(preferences) { preferences.observeRemindersEnabled() }.collectAsState(initial = true)
    var notificationsAllowed by remember { mutableStateOf(platform.notificationsPermitted()) }
    LifecycleResumeEffect(platform) {
        notificationsAllowed = platform.notificationsPermitted()
        onPauseOrDispose { }
    }
    val uiScope = rememberCoroutineScope()
    val draftSavedMessage = stringResource(Res.string.profile_draft_saved)
    val reminderAccess = ReminderAccess(
        on = remindersSetting && notificationsAllowed,
        turnOn = {
            val enable: () -> Unit = {
                notificationsAllowed = true
                uiScope.launch { runCatching { preferences.setRemindersEnabled(true) } }
            }
            if (platform.notificationsPermitted()) enable()
            else platform.requestNotificationPermission { granted ->
                if (granted) enable()
                else uiScope.launch {
                    val result = snackbarHost.showSnackbar(getString(Res.string.profile_notifications_are_off_for_vajrax), actionLabel = getString(Res.string.profile_settings))
                    if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) platform.openNotificationSettings()
                }
            }
        }
    )

    // The focus timer is a full-screen moment: hide the nav so it never covers its buttons.
    val todayState by todayVm.uiState.collectAsStateWithLifecycle()
    val timerOpen = currentTab == NavTabType.HOME && todayState.timer != null
    val systemNavBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    CompositionLocalProvider(LocalVxSnackbar provides snackbarHost, LocalReminderAccess provides reminderAccess) {
        // Horizontal safe area (landscape navigation bar, display cutouts); vertical insets are per screen.
        BoxWithConstraints(
            Modifier.fillMaxSize().background(colors.background)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        ) {
            // Tablets and unfolded foldables: a rail at the left edge instead of the bottom bar.
            val rail = maxWidth >= RailMinWidth
            CompositionLocalProvider(
                LocalTabStartInset provides if (rail) RailSpace else 0.dp,
                LocalNavClearance provides if (rail) systemNavBar + VxSpace.xl else VxSpace.navClearance
            ) {
                NavHost(
                    navController = navController,
                    startDestination = SplashRoute,
                    modifier = Modifier.fillMaxSize()
                        .onGloballyPositioned { contentOrigin = it.positionInRoot() }
                        // Record the screen so the glass nav bar can frost what is behind it.
                        .drawWithContent {
                            backdrop.record { this@drawWithContent.drawContent() }
                            drawLayer(backdrop)
                        },
                    enterTransition = {
                        if (targetState.destination.isDrillIn()) {
                            slideInHorizontally(tween(PUSH_MS, easing = FastOutSlowInEasing)) { it / 3 } + fadeIn(tween(PUSH_MS))
                        } else fadeIn(tween(180))
                    },
                    exitTransition = {
                        if (targetState.destination.isDrillIn()) {
                            slideOutHorizontally(tween(PUSH_MS, easing = FastOutSlowInEasing)) { -it / 8 } + fadeOut(tween(LEAVE_MS))
                        } else fadeOut(tween(120))
                    },
                    popEnterTransition = {
                        if (initialState.destination.isDrillIn()) {
                            slideInHorizontally(tween(PUSH_MS, easing = FastOutSlowInEasing)) { -it / 8 } + fadeIn(tween(PUSH_MS))
                        } else fadeIn(tween(180))
                    },
                    popExitTransition = {
                        if (initialState.destination.isDrillIn()) {
                            slideOutHorizontally(tween(LEAVE_MS, easing = FastOutSlowInEasing)) { it / 3 } + fadeOut(tween(LEAVE_MS))
                        } else fadeOut(tween(120))
                    }
                ) {
                    composable<SplashRoute> {
                        PagePane {
                            SplashScreen(appState.startRoute, appState.startupError, onRetry = appViewModel::retryStart) { route ->
                                navController.resetTo(
                                    when {
                                        // The web decides after the session check and first download (see AccountDestination).
                                        platform.requiresAccount -> AccountRoute(gate = true)
                                        route == "home" -> HomeRoute
                                        else -> OnboardingRoute
                                    }
                                )
                            }
                        }
                    }
                    composable<OnboardingRoute> {
                        PagePane {
                            val state by onboardingVm.uiState.collectAsStateWithLifecycle()
                            PlatformBackHandler(enabled = state.step != OnboardingStep.WELCOME) {
                                onboardingVm.sendIntent(OnboardingIntent.Back)
                            }
                            OnboardingScreen(
                                state = state,
                                recommended = remember(state.templates, state.goals, state.morningMinutes) {
                                    onboardingVm.recommended(state)
                                },
                                onIntent = onboardingVm::sendIntent,
                                onOpenTemplate = { id -> navController.navigate(TemplateRoute(id, fromOnboarding = true)) },
                                onUseTemplate = { id -> navController.navigate(CustomizeRoute(id, fromOnboarding = true)) },
                                onOpenLegal = { doc -> navController.navigate(LegalRoute(doc.name)) },
                                onSignIn = if (accountState.available) {
                                    { navController.navigate(AccountRoute(AuthMode.SIGN_IN.name, fromOnboarding = true)) }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                    composable<HomeRoute> {
                        // The focus timer covers the whole window: Home widens smoothly as the rail leaves.
                        val homeInset by animateDpAsState(
                            if (timerOpen) 0.dp else LocalTabStartInset.current,
                            tween(PUSH_MS, easing = FastOutSlowInEasing),
                            label = "homeInset"
                        )
                        TabPane(startInset = homeInset) {
                            if (loadErrorShown(todayVm)) return@TabPane
                            val state by todayVm.uiState.collectAsStateWithLifecycle()
                            TodayScreen(
                                state = state,
                                effects = todayVm.effect,
                                onIntent = todayVm::sendIntent,
                                onOpenDiscover = { navController.switchTab(DiscoverRoute) },
                                onOpenRoutine = { navController.navigate(RoutineRoute()) },
                                onAddHabit = { navController.navigate(RoutineRoute(add = true)) },
                                onOpenHabit = { navController.navigate(HabitRoute(it)) },
                                onOpenReport = { navController.switchTab(ReportRoute) },
                                onWeeklyReview = {
                                    reportVm.sendIntent(com.vajrax.ui.features.report.ReportIntent.StartWeeklyReview)
                                    navController.switchTab(ReportRoute)
                                },
                                openRequest = openHabitRequest,
                                onOpenRequestHandled = platform::consumeOpenHabitRequest
                            )
                        }
                    }
                    composable<CalendarRoute> {
                        TabPane {
                            if (loadErrorShown(calendarVm)) return@TabPane
                            val state by calendarVm.uiState.collectAsStateWithLifecycle()
                            CalendarScreen(state, calendarVm.effect, calendarVm::sendIntent, onOpenDiscover = { navController.switchTab(DiscoverRoute) })
                        }
                    }
                    composable<DiscoverRoute> {
                        TabPane {
                            if (loadErrorShown(discoverVm)) return@TabPane
                            val state by discoverVm.uiState.collectAsStateWithLifecycle()
                            DiscoverScreen(
                                state = state,
                                onIntent = discoverVm::sendIntent,
                                onOpenTemplate = { navController.navigate(TemplateRoute(it)) },
                                onUseTemplate = { navController.navigate(CustomizeRoute(it)) },
                                onCreateTemplate = { navController.navigate(BuilderRoute()) }
                            )
                        }
                    }
                    composable<ReportRoute> {
                        TabPane {
                            if (loadErrorShown(reportVm)) return@TabPane
                            val state by reportVm.uiState.collectAsStateWithLifecycle()
                            ReportScreen(
                                state,
                                reportVm.effect,
                                reportVm::sendIntent,
                                onOpenDiscover = { navController.switchTab(DiscoverRoute) }
                            )
                        }
                    }
                    composable<ProfileRoute> {
                        TabPane(maxWidth = ReadableWidth) {
                            if (loadErrorShown(profileVm)) return@TabPane
                            val state by profileVm.uiState.collectAsStateWithLifecycle()
                            ProfileScreen(
                                state = state,
                                effects = profileVm.effect,
                                onIntent = profileVm::sendIntent,
                                onViewRoutine = { navController.navigate(RoutineRoute()) },
                                onChangeTemplate = { navController.switchTab(DiscoverRoute) },
                                onCreateTemplate = { navController.navigate(BuilderRoute()) },
                                onEditTemplate = { navController.navigate(BuilderRoute(it)) },
                                onUseTemplate = { navController.navigate(CustomizeRoute(it)) },
                                onOpenLegal = { doc -> navController.navigate(LegalRoute(doc.name)) },
                                onDataWiped = {
                                    appViewModel.resetToOnboarding()
                                    onboardingVm.sendIntent(OnboardingIntent.Restart)
                                    navController.resetTo(OnboardingRoute)
                                },
                                accountSection = if (accountState.available) {
                                    {
                                        AccountSection(
                                            state = accountState,
                                            effects = accountVm.effect,
                                            onIntent = accountVm::sendIntent,
                                            onOpenAccount = { mode -> navController.navigate(AccountRoute(mode.name)) }
                                        )
                                    }
                                } else {
                                    null
                                },
                                accountSignedIn = accountState.signedIn,
                                onClearDeviceAndSignOut = { accountVm.sendIntent(AccountIntent.SignOut(removeLocalData = true)) },
                                onRenameAccount = { accountVm.sendIntent(AccountIntent.Rename(it)) }
                            )
                        }
                    }
                    composable<TemplateRoute> { backStack ->
                        PagePane {
                            val route = backStack.toRoute<TemplateRoute>()
                            LaunchedEffect(route.id) { activationVm.sendIntent(ActivationIntent.Load(route.id)) }
                            val state by activationVm.uiState.collectAsStateWithLifecycle()
                            TemplateDetailScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onUse = { navController.navigate(CustomizeRoute(route.id, route.fromOnboarding)) }
                            )
                        }
                    }
                    composable<CustomizeRoute> { backStack ->
                        PagePane {
                            val route = backStack.toRoute<CustomizeRoute>()
                            LaunchedEffect(route.id) { activationVm.sendIntent(ActivationIntent.Load(route.id)) }
                            // Load the break ad only when a break is near, so it is fresh and rarely wasted.
                            LaunchedEffect(route.id) { if (!route.fromOnboarding) breakAd.prepare() }
                            val state by activationVm.uiState.collectAsStateWithLifecycle()
                            CustomizeScreen(
                                state,
                                activationVm::sendIntent,
                                onBack = { navController.popBackStack() },
                                onRetry = { activationVm.sendIntent(ActivationIntent.Load(route.id)) }
                            )
                        }
                    }
                    composable<BuilderRoute> { backStack ->
                        PagePane {
                            val route = backStack.toRoute<BuilderRoute>()
                            val vm = rememberScreenViewModel(route.id) { koin.get<TemplateBuilderViewModel> { parametersOf(route.id) } }
                            if (loadErrorShown(vm)) return@PagePane
                            val state by vm.uiState.collectAsStateWithLifecycle()
                            TemplateBuilderScreen(
                                state = state,
                                effects = vm.effect,
                                onIntent = vm::sendIntent,
                                onBack = { navController.popBackStack() },
                                onSaved = { id, published ->
                                    navController.popBackStack()
                                    if (published) {
                                        navController.navigate(TemplateRoute(id))
                                    } else {
                                        uiScope.launch { snackbarHost.showSnackbar(draftSavedMessage) }
                                    }
                                }
                            )
                        }
                    }
                    composable<RoutineRoute> { backStack ->
                        PagePane {
                            val route = backStack.toRoute<RoutineRoute>()
                            val vm = rememberScreenViewModel(Unit) { koin.get<RoutineViewModel>() }
                            val state by vm.uiState.collectAsStateWithLifecycle()
                            RoutineScreen(
                                state = state,
                                effects = vm.effect,
                                onIntent = vm::sendIntent,
                                onBack = { navController.popBackStack() },
                                onOpenHabit = { navController.navigate(HabitRoute(it)) },
                                onChangeTemplate = { navController.switchTab(DiscoverRoute) },
                                startAdding = route.add
                            )
                        }
                    }
                    composable<AccountRoute> { backStack ->
                        PagePane {
                            val route = backStack.toRoute<AccountRoute>()
                            AccountDestination(route, accountState, accountVm, navController, koin.get())
                        }
                    }
                    composable<LegalRoute> { backStack ->
                        PagePane {
                            val route = backStack.toRoute<LegalRoute>()
                            LegalScreen(LegalDoc.of(route.doc), onBack = { navController.popBackStack() })
                        }
                    }
                    composable<HabitRoute> { backStack ->
                        PagePane {
                            val route = backStack.toRoute<HabitRoute>()
                            val vm = rememberScreenViewModel(route.id) { koin.get<HabitDetailViewModel> { parametersOf(route.id) } }
                            val state by vm.uiState.collectAsStateWithLifecycle()
                            HabitDetailScreen(state, vm.effect, vm::sendIntent, onBack = { navController.popBackStack() })
                        }
                    }
                }
            }

            val navShown = currentTab != null && !timerOpen
            AnimatedVisibility(
                visible = rail && navShown,
                // Inside the status and navigation bars; in a short window the rail scrolls.
                modifier = Modifier.align(Alignment.CenterStart)
                    .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Vertical))
                    .padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
                enter = fadeIn(tween(180)) + slideInHorizontally(tween(PUSH_MS, easing = FastOutSlowInEasing)) { -it / 2 },
                exit = fadeOut(tween(120))
            ) {
                FloatingPillNavRail(
                    tabs = tabs,
                    currentType = currentTab,
                    onTabSelected = { navController.switchTab(it.route) }
                )
            }
            Column(
                Modifier.align(Alignment.BottomCenter)
                    .padding(start = if (rail && navShown) RailSpace else 0.dp)
                    .widthIn(max = ReadableWidth)
            ) {
                SnackbarHost(
                    hostState = snackbarHost,
                    modifier = Modifier.padding(horizontal = 16.dp)
                        .then(if (!navShown || rail) Modifier.navigationBarsPadding() else Modifier)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = colors.onSurface,
                        contentColor = colors.surface,
                        actionColor = colors.primaryContainer,
                        shape = VxShape.control
                    )
                }
                if (navShown && !rail) {
                    FloatingPillNavBar(
                        tabs = tabs,
                        currentType = currentTab,
                        onTabSelected = { navController.switchTab(it.route) },
                        backdrop = if (blurSupported) backdrop else null,
                        backdropOrigin = contentOrigin,
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            }
        }
    }
}

/** Sign in / create / reset; after signing in, back where the user came from (or into the app). */
@Composable
private fun AccountDestination(
    route: AccountRoute,
    state: AccountUiState,
    accountVm: AccountViewModel,
    navController: NavHostController,
    trackers: TrackerRepository
) {
    LaunchedEffect(route) { accountVm.sendIntent(AccountIntent.SetMode(AuthMode.valueOf(route.mode))) }
    LaunchedEffect(route) {
        accountVm.effect.collect { e ->
            if (e is AccountEffect.SignedIn) {
                if (route.gate || route.fromOnboarding) {
                    navController.resetTo(if (e.hasRoutine) HomeRoute else OnboardingRoute)
                } else {
                    navController.popBackStack()
                }
            }
        }
    }
    // A web visit whose session came back from the cookie goes in once its data has downloaded.
    LaunchedEffect(route.gate, state.signedIn, state.syncSettled) {
        if (route.gate && state.signedIn && state.syncSettled) {
            navController.resetTo(if (trackers.getActiveTracker() != null) HomeRoute else OnboardingRoute)
        }
    }
    AccountScreen(
        state = state,
        onIntent = accountVm::sendIntent,
        onBack = if (route.gate) null else ({ navController.popBackStack() }),
        onOpenLegal = { doc -> navController.navigate(LegalRoute(doc.name)) },
        webGate = route.gate
    )
}
