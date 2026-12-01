package com.vajrax.ui.features.today

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import com.vajrax.domain.habit.CheckInAction
import com.vajrax.platform.LocalPlatformActions
import com.vajrax.platform.SHOW_HABIT_PREFIX
import com.vajrax.resources.*
import com.vajrax.ui.ads.AdBanner
import com.vajrax.ui.ads.rememberAdsVisible
import com.vajrax.ui.ads.rememberRewardedAdState
import com.vajrax.ui.designsystem.*
import com.vajrax.ui.features.templates.DashedAddBox
import com.vajrax.ui.theme.LuminaTheme
import com.vajrax.ui.theme.VxShape
import com.vajrax.ui.theme.VxSpace
import com.vajrax.ui.theme.accentOnContainer
import com.vajrax.ui.theme.habitAccent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
fun TodayScreen(
    state: TodayUiState,
    effects: Flow<TodayEffect>,
    onIntent: (TodayIntent) -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenRoutine: () -> Unit,
    onAddHabit: () -> Unit,
    onOpenHabit: (String) -> Unit,
    onOpenReport: () -> Unit,
    onWeeklyReview: () -> Unit,
    openRequest: String? = null,
    onOpenRequestHandled: () -> Unit = {}
) {
    val colors = LuminaTheme.colors
    val snackbar = LocalVxSnackbar.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var sheetFor by remember { mutableStateOf<String?>(null) }
    val rewardedAd = rememberRewardedAdState()
    // Consent given and no "Ad-free day" running. The offer appears only once an ad is loaded.
    val adsVisible = rememberAdsVisible()
    val rewardOffered = adsVisible && rewardedAd.isReady
    val rewardedEarnedMsg = stringResource(Res.string.today_reward_earned)
    val rewardedLoadingMsg = stringResource(Res.string.today_reward_loading)
    val onWatchRewarded: () -> Unit = {
        if (rewardedAd.isReady) {
            rewardedAd.show(
                onReward = {
                    scope.launch {
                        snackbar.currentSnackbarData?.dismiss()
                        snackbar.showSnackbar(rewardedEarnedMsg, duration = SnackbarDuration.Short)
                    }
                }
            )
        } else {
            scope.launch {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar(rewardedLoadingMsg, duration = SnackbarDuration.Short)
            }
        }
    }

    LaunchedEffect(effects) {
        effects.collect { effect ->
            when (effect) {
                is TodayEffect.ShowMessage -> scope.launch {
                    snackbar.currentSnackbarData?.dismiss()
                    val result = snackbar.showSnackbar(
                        message = effect.message,
                        actionLabel = if (effect.undo != null) getString(Res.string.today_undo) else null,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && effect.undo != null) {
                        onIntent(TodayIntent.Undo(effect.undo))
                    }
                }
            }
        }
    }

    // Haptics come from the control that was pressed (check circle, Done button), not from here.
    val complete: (TodayItem) -> Unit = { item -> onIntent(TodayIntent.Toggle(item.id)) }
    // The main check-in for a habit: +1 for counts, a focus session for timers, the value sheet
    // for measured habits, otherwise done.
    val primary: (TodayItem) -> Unit = { item ->
        when (CheckInAction.of(item.habit)) {
            CheckInAction.PlusOne -> onIntent(TodayIntent.Increment(item.id))
            CheckInAction.StartTimer -> onIntent(TodayIntent.StartTimer(item.id))
            CheckInAction.LogValue -> sheetFor = item.id
            CheckInAction.Done -> complete(item)
        }
    }

    // Opened from outside once today's list is ready. A widget's "Start" / "Log" runs the check-in;
    // a reminder tap ("show:" prefix) only opens the habit's sheet, so looking never starts a timer.
    LaunchedEffect(openRequest, state.isLoading, state.items) {
        val request = openRequest ?: return@LaunchedEffect
        if (state.isLoading) return@LaunchedEffect
        onOpenRequestHandled()
        val showOnly = request.startsWith(SHOW_HABIT_PREFIX)
        val id = request.removePrefix(SHOW_HABIT_PREFIX)
        val item = state.items.firstOrNull { it.id == id } ?: return@LaunchedEffect
        if (!showOnly && CheckInAction.of(item.habit) == CheckInAction.StartTimer && item.occurrence.isOpen) {
            onIntent(TodayIntent.StartTimer(item.id))
        } else {
            sheetFor = item.id
        }
    }

    // The day turning complete while the user is here (not opening the app on a finished day) is
    // the one moment the app may ask for a store review.
    val platform = LocalPlatformActions.current
    val dayDone = state.dayWrap?.allDone == true
    var sawOpenDay by remember { mutableStateOf(false) }
    LaunchedEffect(dayDone, state.isLoading) {
        if (state.isLoading) return@LaunchedEffect
        if (!dayDone) {
            sawOpenDay = true
        } else if (sawOpenDay) {
            sawOpenDay = false
            platform.onGoodMoment()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background)) {
        // Wide landscape windows (tablets): the dashboard gets its own pane beside the habits.
        val twoPane = twoPanes(maxWidth, maxHeight)
        val sidePaneWidth = (maxWidth * 0.4f).coerceIn(320.dp, 440.dp)
        // On short screens a pinned dashboard would leave no room for tasks, so it scrolls with the
        // list there instead, unless it has its own pane.
        val tallEnough = maxHeight >= 560.dp
        val pinDashboard = tallEnough || twoPane
        val density = LocalDensity.current
        var listHeightPx by remember { mutableStateOf(0) }
        val navClearance = LocalNavClearance.current
        val navClearancePx = with(density) { navClearance.toPx() }
        // Enough bottom room that the last habit can still sit in the middle of the visible area.
        val bottomPad = maxOf(navClearance, with(density) { (listHeightPx * 0.5f).toDp() } - 24.dp)

        val listKeys = buildList {
            if (!pinDashboard) add("dashboard")
            if (state.hasTracker) {
                add("header")
                if (state.items.isEmpty()) add(if (state.startsLabel != null) "starts_later" else "rest_day")
                state.items.forEach { add(it.id) }
            } else add("no_routine")
        }

        // Keep the active habit in the centre of the visible list area (between the dashboard and
        // the nav bar): on open and whenever focus moves on to the next habit.
        // Very large text doesn't fit the dial's hub, so Home falls back to the list there.
        val largeText = LocalDensity.current.fontScale >= 1.5f
        val dialActive = tallEnough && state.dialView && !largeText && state.hasTracker && state.items.isNotEmpty()
        LaunchedEffect(state.nowId, state.isLoading, listHeightPx, dialActive) {
            val nowId = state.nowId ?: return@LaunchedEffect
            if (dialActive || state.isLoading || listHeightPx == 0) return@LaunchedEffect
            val index = listKeys.indexOf(nowId).takeIf { it >= 0 } ?: return@LaunchedEffect
            fun centreDelta(): Float? {
                val info = listState.layoutInfo
                val item = info.visibleItemsInfo.firstOrNull { it.key == nowId } ?: return null
                val visibleCentre = (info.viewportSize.height - navClearancePx) / 2f
                return item.offset + item.size / 2f - visibleCentre
            }
            var delta = centreDelta()
            if (delta == null) {
                listState.scrollToItem(index)
                delta = centreDelta()
            }
            if (delta != null && kotlin.math.abs(delta) > 8f) listState.animateScrollBy(delta)
        }

        // Opaque status-bar area: scrolled content never shows under the clock and icons.
        val statusBarArea = @Composable {
            Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(colors.background))
        }
        val dashboard = @Composable {
            if (pinDashboard && !state.isLoading) {
                Box(Modifier.padding(start = VxSpace.gutter, end = VxSpace.gutter, top = VxSpace.lg, bottom = VxSpace.md)) {
                    DashboardCard(
                        state = state,
                        onWeeklyReview = onWeeklyReview,
                        onOpenReport = onOpenReport,
                        onOpenDiscover = onOpenDiscover,
                        onDismissCycle = { onIntent(TodayIntent.DismissCycleComplete) }
                    )
                }
            }
            // One banner, pinned so it never scrolls into the list. Clear space keeps taps meant for the
            // card above (at least 48 dp from its last button, the card's padding included) and for the
            // habits below (at least 32 dp, the list's own top padding included) off the ad.
            if (adsVisible && !state.isLoading) {
                AdBanner(
                    modifier = Modifier.padding(
                        start = VxSpace.gutter,
                        end = VxSpace.gutter,
                        top = VxSpace.lg,
                        bottom = VxSpace.xxl
                    )
                )
            }
        }
        val tasks: @Composable ColumnScope.() -> Unit = {
            if (dialActive && !state.isLoading) {
                DialSection(
                    state = state,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    onToggleView = { onIntent(TodayIntent.SetDialView(false)) },
                    onOpenRoutine = onOpenRoutine,
                    onAddHabit = onAddHabit,
                    onPrimary = primary,
                    onUndo = { item -> onIntent(TodayIntent.Reopen(item.id)) },
                    onSnooze = { item -> onIntent(TodayIntent.Snooze(item.id)) },
                    onSkip = { item -> onIntent(TodayIntent.Skip(item.id, null)) },
                    onOpen = { item -> sheetFor = item.id },
                    rewardOffered = rewardOffered,
                    onWatchRewarded = onWatchRewarded
                )
            } else {
                Box(
                    Modifier.weight(1f).fillMaxWidth().clipToBounds()
                        .onSizeChanged { listHeightPx = it.height }
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = VxSpace.gutter,
                            end = VxSpace.gutter,
                            top = if (pinDashboard && !twoPane) VxSpace.sm else VxSpace.lg,
                            bottom = bottomPad
                        )
                    ) {
                        if (state.isLoading) {
                            item { LoadingSkeleton() }
                            return@LazyColumn
                        }
                        if (!pinDashboard) {
                            item(key = "dashboard") {
                                DashboardCard(
                                    state = state,
                                    onWeeklyReview = onWeeklyReview,
                                    onOpenReport = onOpenReport,
                                    onOpenDiscover = onOpenDiscover,
                                    onDismissCycle = { onIntent(TodayIntent.DismissCycleComplete) }
                                )
                                Spacer(Modifier.height(VxSpace.xl))
                            }
                        }
                        if (!state.hasTracker) {
                            item(key = "no_routine") {
                                EmptyState(
                                    icon = VxIcons.Compass,
                                    title = stringResource(Res.string.today_no_routine_yet),
                                    message = stringResource(Res.string.today_pick_a_template_to_start),
                                    actionLabel = stringResource(Res.string.today_choose_a_template),
                                    onAction = onOpenDiscover
                                )
                            }
                            return@LazyColumn
                        }
                        item(key = "header") {
                            RoutineHeader(
                                state,
                                onToggleView = { onIntent(TodayIntent.SetDialView(!state.dialView)) },
                                onOpenRoutine = onOpenRoutine,
                                onAddHabit = onAddHabit,
                                showViewToggle = tallEnough && !largeText
                            )
                            Spacer(Modifier.height(VxSpace.md))
                        }
                        if (state.items.isEmpty() && state.startsLabel != null) {
                            item(key = "starts_later") {
                                EmptyState(
                                    icon = VxIcons.Sunrise,
                                    title = stringResource(Res.string.today_starts_fmt, state.startsLabel),
                                    message = state.firstUp?.let { "First up: $it" }
                                        ?: stringResource(Res.string.today_your_routine_is_ready),
                                    actionLabel = stringResource(Res.string.today_start_today),
                                    onAction = { onIntent(TodayIntent.StartToday) }
                                )
                            }
                        } else if (state.items.isEmpty()) {
                            item(key = "rest_day") {
                                EmptyState(
                                    icon = VxIcons.Moon,
                                    title = stringResource(Res.string.today_rest_day),
                                    message = stringResource(Res.string.today_nothing_scheduled_today),
                                    actionLabel = stringResource(Res.string.today_edit_routine),
                                    onAction = onOpenRoutine
                                )
                            }
                        }
                        items(state.items, key = { it.id }) { item ->
                            Column(Modifier.animateItem()) {
                                if (item.phase == TodayPhase.NOW) {
                                    NowCard(
                                        item = item,
                                        onDone = { primary(item) },
                                        onNotes = { sheetFor = item.id },
                                        onSnooze = { onIntent(TodayIntent.Snooze(item.id)) },
                                        onSkip = { onIntent(TodayIntent.Skip(item.id, null)) },
                                        onCheck = { complete(item) }
                                    )
                                } else {
                                    HabitRow(item, onCheck = { complete(item) }, onOpen = { sheetFor = item.id })
                                }
                                Spacer(Modifier.height(VxSpace.sm))
                            }
                        }
                        // The plain way to add one habit, right where the habits are.
                        item(key = "add_habit") {
                            Spacer(Modifier.height(VxSpace.sm))
                            DashedAddBox(
                                stringResource(Res.string.builder_add_a_habit),
                                stringResource(Res.string.routine_starts_today),
                                stringResource(Res.string.common_add_habit),
                                onClick = onAddHabit
                            )
                        }
                        // The "Ad-free day" offer sits at the end of the list: it appears only once an ad
                        // has loaded, and down here its arrival moves nothing, least of all the banner.
                        // It states the reward before the ad; watching is always the user's choice.
                        if (rewardOffered) {
                            item(key = "ad_free_day") {
                                PromptStrip(
                                    icon = VxIcons.Sparkles,
                                    title = stringResource(Res.string.today_reward_title),
                                    body = stringResource(Res.string.today_reward_body),
                                    onClick = onWatchRewarded
                                )
                            }
                        }
                    }
                    // Soft edge under the pinned dashboard once the list is scrolled.
                    if (pinDashboard && listState.canScrollBackward) {
                        Box(
                            Modifier.fillMaxWidth().height(14.dp)
                                .background(Brush.verticalGradient(listOf(colors.background, colors.background.copy(alpha = 0f))))
                        )
                    }
                }
            }
        }

        if (twoPane) {
            Row(Modifier.align(Alignment.TopCenter).widthIn(max = WideContentMaxWidth).fillMaxSize()) {
                Column(Modifier.width(sidePaneWidth).fillMaxHeight()) {
                    statusBarArea()
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        dashboard()
                        Spacer(Modifier.height(navClearance))
                    }
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    statusBarArea()
                    tasks()
                }
            }
        } else {
            Column(Modifier.align(Alignment.TopCenter).widthIn(max = ReadableWidth).fillMaxSize()) {
                statusBarArea()
                dashboard()
                tasks()
            }
        }

        state.timer?.let { timer ->
            FocusTimerOverlay(
                timer = timer,
                onPause = { onIntent(TodayIntent.PauseTimer) },
                onResume = { onIntent(TodayIntent.ResumeTimer) },
                onFinish = { onIntent(TodayIntent.FinishTimer) },
                onCancel = { onIntent(TodayIntent.CancelTimer) }
            )
        }
    }

    sheetFor?.let { id ->
        val item = state.items.firstOrNull { it.id == id }
        if (item == null) {
            LaunchedEffect(id) { sheetFor = null }
        } else {
            HabitActionSheet(
                item = item,
                onDismiss = { sheetFor = null },
                onIntent = { onIntent(it) },
                onOpenDetails = {
                    sheetFor = null
                    onOpenHabit(item.habit.id)
                }
            )
        }
    }
}

/** Tracker name, what's left, add habit, the dial/list switch and edit routine. */
@Composable
private fun RoutineHeader(
    state: TodayUiState,
    onToggleView: () -> Unit,
    onOpenRoutine: () -> Unit,
    onAddHabit: () -> Unit,
    showViewToggle: Boolean = true
) {
    val colors = LuminaTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(state.trackerName, style = MaterialTheme.typography.titleLarge, color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val left = state.totalCount - state.doneCount
            if (state.totalCount > 0) {
                Text(
                    if (left > 0) stringResource(Res.string.today_left_fmt, left) else stringResource(Res.string.today_all_done),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (showViewToggle && state.items.isNotEmpty()) {
            RoundIconButton(
                if (state.dialView) VxIcons.ListChecks else VxIcons.Gauge,
                if (state.dialView) stringResource(Res.string.today_show_as_list) else stringResource(Res.string.today_show_as_dial),
                onClick = onToggleView
            )
        }
        RoundIconButton(VxIcons.Plus, stringResource(Res.string.common_add_habit), onClick = onAddHabit)
        RoundIconButton(VxIcons.Pencil, stringResource(Res.string.today_edit_routine), onClick = onOpenRoutine)
    }
}

/** Room the dial view keeps for the routine header and its spacing above the dial. */
private val DIAL_HEADER_ROOM = 84.dp

/** HabitDial height minus half its width (top room, enlarged hole, hub and the button row). */
private val DIAL_EXTRA_HEIGHT = 104.dp

/** Narrowest dial still drawn; below this the column scrolls instead. */
private val DIAL_MIN_WIDTH = 260.dp

/** Height the "Ad-free day" strip needs under the dial (its 16 dp top gap included). */
private val REWARD_OFFER_HEIGHT = 84.dp

/** Home's habit area as a rotary dial, centred between the progress card and the nav bar. */
@Composable
private fun DialSection(
    state: TodayUiState,
    modifier: Modifier,
    onToggleView: () -> Unit,
    onOpenRoutine: () -> Unit,
    onAddHabit: () -> Unit,
    onPrimary: (TodayItem) -> Unit,
    onUndo: (TodayItem) -> Unit,
    onSnooze: (TodayItem) -> Unit,
    onSkip: (TodayItem) -> Unit,
    onOpen: (TodayItem) -> Unit,
    rewardOffered: Boolean,
    onWatchRewarded: () -> Unit
) {
    BoxWithConstraints(modifier.padding(horizontal = VxSpace.gutter).padding(bottom = LocalNavClearance.current)) {
        // Below the dial, like at the end of the list: it appears late without moving the banner.
        val rewardOffer = @Composable {
            PromptStrip(
                icon = VxIcons.Sparkles,
                title = stringResource(Res.string.today_reward_title),
                body = stringResource(Res.string.today_reward_body),
                onClick = onWatchRewarded
            )
        }
        // The dial is (its width / 2 + 104 dp) tall. On short phones (16:9) it is made narrower so the
        // header, the dial and its Snooze / Done / Skip buttons always fit above the nav bar. The header
        // keeps to DIAL_HEADER_ROOM because its texts are single-line.
        val fitWidth = (maxHeight - DIAL_HEADER_ROOM - DIAL_EXTRA_HEIGHT) * 2
        val dialModifier = Modifier.widthIn(max = maxOf(fitWidth, DIAL_MIN_WIDTH))
        val dial = @Composable { modifier: Modifier ->
            HabitDial(
                items = state.items,
                nowId = state.nowId,
                onPrimary = onPrimary,
                onUndo = onUndo,
                onSnooze = onSnooze,
                onSkip = onSkip,
                onOpen = onOpen,
                modifier = modifier
            )
        }
        // Short screens scroll instead of squeezing the dial.
        if (maxHeight >= 380.dp) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(VxSpace.sm))
                RoutineHeader(state, onToggleView, onOpenRoutine, onAddHabit)
                Spacer(Modifier.weight(0.8f))
                dial(dialModifier)
                // The offer lives in the space under the dial, so its late arrival never moves the dial;
                // it shows only where it fits.
                BoxWithConstraints(Modifier.weight(1.2f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                    if (rewardOffered && maxHeight >= REWARD_OFFER_HEIGHT) rewardOffer()
                }
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(VxSpace.sm))
                RoutineHeader(state, onToggleView, onOpenRoutine, onAddHabit)
                Spacer(Modifier.height(VxSpace.md))
                dial(Modifier) // scrolls, so no height limit: full width
                if (rewardOffered) rewardOffer()
            }
        }
    }
}

@Composable
private fun DashboardCard(
    state: TodayUiState,
    onWeeklyReview: () -> Unit,
    onOpenReport: () -> Unit,
    onOpenDiscover: () -> Unit,
    onDismissCycle: () -> Unit
) {
    val colors = LuminaTheme.colors
    VxCard(elevated = true, contentPadding = PaddingValues(VxSpace.xl)) {
        Text(state.dateLabel, style = MaterialTheme.typography.labelSmall, color = colors.primary)
        Spacer(Modifier.height(VxSpace.xs))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(state.greeting, style = MaterialTheme.typography.headlineMedium, color = colors.onSurface)
                Spacer(Modifier.height(VxSpace.md))
                Text(stringResource(Res.string.today_progress), style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                Spacer(Modifier.height(2.dp))
                Text(state.statusLine, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Spacer(Modifier.width(VxSpace.md))
            ProgressRing(
                fraction = state.todayFraction,
                size = 72.dp,
                stroke = 7.dp,
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = "${state.doneCount} of ${state.totalCount} habits done today, ${state.todayPercent} percent"
                }
            ) {
                Text(stringResource(Res.string.common_value_fmt_2, state.todayPercent), style = MaterialTheme.typography.labelLarge, color = colors.onSurface)
            }
        }
        Spacer(Modifier.height(VxSpace.xl))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatPod(stringResource(Res.string.today_today), stringResource(Res.string.today_value_fmt, state.doneCount, state.totalCount), Modifier.weight(1f))
            StatPod(stringResource(Res.string.today_week), state.weekRate?.let { "$it%" } ?: "—", Modifier.weight(1f))
            StatPod(stringResource(Res.string.today_consistency), state.consistencyRate?.let { "$it%" } ?: "—", Modifier.weight(1f))
        }
        // End-of-day and end-of-week prompts live in the pinned card, so auto-centring the NOW habit
        // can never scroll them out of sight.
        val wrap = state.dayWrap
        val cycleDays = state.cycleCompleteDays
        when {
            state.weeklyReviewDue -> PromptStrip(VxIcons.Pen, stringResource(Res.string.today_weekly_review), stringResource(Res.string.today_look_back_on_your_week), onWeeklyReview)
            cycleDays != null -> PromptStrip(
                icon = VxIcons.Award,
                title = stringResource(Res.string.today_days_done_fmt, cycleDays),
                body = stringResource(Res.string.today_keep_it_going_or_pick),
                onClick = onOpenDiscover,
                onDismiss = onDismissCycle
            )
            wrap != null -> PromptStrip(
                icon = if (wrap.allDone) VxIcons.Award else VxIcons.Moon,
                title = if (wrap.allDone) stringResource(Res.string.today_day_complete) else stringResource(Res.string.today_so_far),
                body = buildString {
                    append(stringResource(Res.string.today_wrap_done_fmt, wrap.done, wrap.total))
                    if (wrap.skipped > 0) {
                        append(" ")
                        append(stringResource(Res.string.today_wrap_skipped_fmt, wrap.skipped))
                    }
                },
                onClick = onOpenReport
            )
            else -> Unit
        }
    }
}

@Composable
private fun PromptStrip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    onClick: () -> Unit,
    onDismiss: (() -> Unit)? = null
) {
    val colors = LuminaTheme.colors
    Spacer(Modifier.height(VxSpace.lg))
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(VxShape.control)
            .background(colors.primaryContainer)
            .hapticClickable(onClickLabel = title, onClick = onClick)
            .padding(horizontal = VxSpace.md, vertical = VxSpace.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(icon, colors.primary, size = 32.dp, iconSize = 16.dp, background = colors.surface)
        Spacer(Modifier.width(VxSpace.md))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.accentOnContainer)
            Text(body, style = MaterialTheme.typography.bodySmall, color = colors.onPrimaryContainer.copy(alpha = 0.8f))
        }
        if (onDismiss != null) {
            Box(
                Modifier.size(48.dp).clip(VxShape.tile)
                    .hapticClickable(onClickLabel = "Keep going", onClick = onDismiss)
                    .semantics { contentDescription = "Dismiss" },
                contentAlignment = Alignment.Center
            ) {
                Icon(VxIcons.Close, null, tint = colors.accentOnContainer, modifier = Modifier.size(16.dp))
            }
        } else {
            Icon(VxIcons.ArrowRight, null, tint = colors.accentOnContainer, modifier = Modifier.size(18.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NowCard(
    item: TodayItem,
    onDone: () -> Unit,
    onNotes: () -> Unit,
    onSnooze: () -> Unit,
    onSkip: () -> Unit,
    onCheck: () -> Unit
) {
    val colors = LuminaTheme.colors
    val shape = VxShape.medium
    Column(
        Modifier.fillMaxWidth().clip(shape).background(colors.primaryContainer)
            .border(1.dp, colors.primary.copy(alpha = 0.3f), shape)
            .padding(start = VxSpace.xs, end = VxSpace.lg, top = VxSpace.xs, bottom = VxSpace.lg)
            .animateContentSize()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CheckCircle(CheckState.ACTIVE, onClick = onCheck, label = "${item.habit.title}, now")
            Spacer(Modifier.width(VxSpace.xs))
            Column(Modifier.weight(1f)) {
                Text(
                    item.habit.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.accentOnContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    item.progressLabel ?: item.habit.subtitle(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
            Text(item.timeLabel, style = MaterialTheme.typography.labelLarge, color = colors.accentOnContainer)
        }
        if (item.progressFraction != null) {
            LinearBar(item.progressFraction, Modifier.padding(start = 52.dp, top = VxSpace.xs), height = 6.dp)
        }
        Spacer(Modifier.height(VxSpace.md))
        FlowRow(
            Modifier.padding(start = 52.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val action = CheckInAction.of(item.habit)
            val label = if (action == CheckInAction.Done) "Mark done" else action.label
            PillAction(label, action.icon, onDone, filled = true, haptic = action.haptic)
            PillAction(stringResource(Res.string.today_snooze), VxIcons.Alarm, onSnooze)
            PillAction(stringResource(Res.string.today_skip), VxIcons.SkipForward, onSkip)
            PillAction(stringResource(Res.string.today_notes), VxIcons.Pencil, onNotes)
        }
    }
}

@Composable
private fun HabitRow(item: TodayItem, onCheck: () -> Unit, onOpen: () -> Unit) {
    val colors = LuminaTheme.colors
    val state = when (item.phase) {
        TodayPhase.DONE -> CheckState.DONE
        TodayPhase.SKIPPED -> CheckState.SKIPPED
        TodayPhase.WEEKLY_MET -> CheckState.DONE_MUTED
        else -> CheckState.OPEN
    }
    val secondary = when (item.phase) {
        TodayPhase.SKIPPED -> "Skipped" + (item.occurrence.skipReason?.let { " · $it" } ?: "")
        TodayPhase.WEEKLY_MET -> "Weekly target met"
        TodayPhase.OPEN_EARLIER -> item.progressLabel ?: "Still open"
        else -> item.progressLabel
    }
    Row(
        Modifier.fillMaxWidth().clip(VxShape.control)
            .hapticClickable(onClick = onOpen)
            .padding(end = VxSpace.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CheckCircle(state, onClick = onCheck, label = item.habit.title)
        Spacer(Modifier.width(VxSpace.xs))
        Icon(
            VxIcons.forKey(item.habit.icon), null,
            tint = habitAccent(item.habit.color, colors.isDark).copy(alpha = if (state == CheckState.OPEN) 1f else 0.6f),
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(VxSpace.sm))
        Column(Modifier.weight(1f).padding(vertical = VxSpace.sm)) {
            Text(
                item.habit.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (item.phase == TodayPhase.SKIPPED) colors.onSurfaceVariant else colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (secondary != null) {
                Text(secondary, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(VxSpace.sm))
        Text(item.timeLabel, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}
