package com.vajrax.ui.features.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vajrax.core.time.Dates
import com.vajrax.core.time.TimeFormat
import com.vajrax.domain.model.ActionStatus
import com.vajrax.resources.*
import com.vajrax.ui.designsystem.*
import com.vajrax.ui.theme.LuminaTheme
import com.vajrax.ui.theme.VxShape
import com.vajrax.ui.theme.VxSpace
import com.vajrax.ui.theme.habitAccent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
fun CalendarScreen(
    state: CalendarUiState,
    effects: Flow<CalendarEffect>,
    onIntent: (CalendarIntent) -> Unit,
    onOpenDiscover: () -> Unit
) {
    val colors = LuminaTheme.colors
    val snackbar = LocalVxSnackbar.current
    val scope = rememberCoroutineScope()
    var correction by remember { mutableStateOf<Pair<MatrixCell, String>?>(null) }

    LaunchedEffect(effects) {
        effects.collect { e ->
            if (e is CalendarEffect.ShowMessage) scope.launch {
                snackbar.currentSnackbarData?.dismiss()
                val result = snackbar.showSnackbar(e.message, actionLabel = if (e.undo != null) getString(Res.string.today_undo) else null)
                if (result == androidx.compose.material3.SnackbarResult.ActionPerformed && e.undo != null) {
                    onIntent(CalendarIntent.Undo(e.undo))
                }
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background)) {
        // Wide landscape windows (tablets): the month and the chosen day side by side.
        val sideBySide = twoPanes(maxWidth, maxHeight)
        Column(
            Modifier.align(Alignment.TopCenter).widthIn(max = if (sideBySide) CALENDAR_WIDE_MAX_WIDTH else ReadableWidth)
                .fillMaxSize().statusBarsPadding()
        ) {
            Spacer(Modifier.height(VxSpace.lg))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = VxSpace.gutter),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScreenTitle(stringResource(Res.string.calendar_calendar), Modifier.weight(1f))
                SegmentedToggle(
                    options = listOf(stringResource(Res.string.today_week), stringResource(Res.string.calendar_month)),
                    selectedIndex = state.mode.ordinal,
                    onSelect = { onIntent(CalendarIntent.SetMode(CalendarMode.entries[it])) }
                )
            }
            Spacer(Modifier.height(VxSpace.lg))

            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = VxSpace.lg)
            ) {
                if (state.isLoading) {
                    LoadingSkeleton()
                } else if (!state.hasTracker && state.rows.isEmpty()) {
                    EmptyState(VxIcons.Calendar, stringResource(Res.string.calendar_your_calendar_is_empty), stringResource(Res.string.calendar_start_a_routine_to_see), actionLabel = stringResource(Res.string.today_choose_a_template), onAction = onOpenDiscover)
                } else if (state.mode == CalendarMode.WEEK) {
                    WeekMatrix(
                        state = state,
                        onIntent = onIntent,
                        onPastTap = { scope.launch { snackbar.showSnackbar(getString(Res.string.calendar_long_press_to_correct_a)) } },
                        onPastLongPress = { cell, title -> correction = cell to title }
                    )
                    Spacer(Modifier.height(VxSpace.md))
                    Legend(
                        listOf(
                            LegendItem(colors.primary, stringResource(Res.string.calendar_done_today), filled = true),
                            LegendItem(colors.outline, stringResource(Res.string.calendar_done), filled = false, check = true),
                            LegendItem(colors.outline, stringResource(Res.string.calendar_missed), filled = false, minus = true),
                            LegendItem(colors.outlineVariant, stringResource(Res.string.calendar_upcoming), filled = false)
                        )
                    )
                } else {
                    MonthView(state, onIntent, sideBySide)
                }
                Spacer(Modifier.height(LocalNavClearance.current))
            }
        }
    }

    correction?.let { (cell, title) ->
        val markDone = cell.kind != CellKind.DONE_PAST
        ConfirmDialog(
            title = stringResource(Res.string.calendar_correct_this_record),
            message = "$title · ${Dates.shortLabel(cell.date)} → ${if (markDone) "done" else "not done"}",
            confirmLabel = if (markDone) stringResource(Res.string.calendar_mark_done) else stringResource(Res.string.calendar_mark_not_done),
            onConfirm = {
                cell.occurrenceId?.let { onIntent(CalendarIntent.CorrectPast(it, markDone)) }
                correction = null
            },
            onDismiss = { correction = null }
        )
    }
}

@Composable
private fun WeekMatrix(
    state: CalendarUiState,
    onIntent: (CalendarIntent) -> Unit,
    onPastTap: () -> Unit,
    onPastLongPress: (MatrixCell, String) -> Unit
) {
    val colors = LuminaTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        RoundIconButton(VxIcons.ChevronLeft, stringResource(Res.string.calendar_previous_days), onClick = { onIntent(CalendarIntent.Shift(-5)) })
        Text(state.rangeLabel, style = MaterialTheme.typography.labelLarge, color = colors.onSurface, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        if (state.selected != state.today) {
            TextButton(onClick = { onIntent(CalendarIntent.GoToday) }) { Text(stringResource(Res.string.today_today)) }
        }
        RoundIconButton(VxIcons.ChevronRight, stringResource(Res.string.calendar_next_days), onClick = { onIntent(CalendarIntent.Shift(5)) })
    }
    Spacer(Modifier.height(VxSpace.sm))
    var dragTotal by remember { mutableStateOf(0f) }
    VxCard(
        elevated = true,
        contentPadding = PaddingValues(vertical = VxSpace.lg),
        modifier = Modifier.pointerInput(Unit) {
            detectHorizontalDragGestures(
                onDragEnd = {
                    if (dragTotal > 120f) onIntent(CalendarIntent.Shift(-5)) else if (dragTotal < -120f) onIntent(CalendarIntent.Shift(5))
                    dragTotal = 0f
                },
                onHorizontalDrag = { _, amount -> dragTotal += amount }
            )
        }
    ) {
        // Every day and check-in cell is a full 48 dp touch target. Side by side (name, then the five
        // days) only where that still leaves the habit name room; on narrower phones each habit's name
        // sits above its row of days, which then share the full width.
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val layout = when {
                maxWidth >= WIDE_MATRIX_MIN_WIDTH -> MatrixLayout.WIDE
                maxWidth >= COMPACT_MATRIX_MIN_WIDTH -> MatrixLayout.COMPACT
                else -> MatrixLayout.STACKED
            }
            val sideBySide = layout != MatrixLayout.STACKED
            Column(Modifier.fillMaxWidth()) {
                val title = state.trackerName.ifBlank { "Your habits" }
                if (sideBySide) {
                    Row(Modifier.fillMaxWidth().padding(start = VxSpace.lg, end = VxSpace.sm), verticalAlignment = Alignment.Top) {
                        MatrixTitle(title, Modifier.weight(1f).padding(top = 6.dp, end = VxSpace.sm))
                        state.weekDays.forEach { d -> DayHeaderCell(d, onIntent, Modifier.width(DAY_COLUMN)) }
                    }
                } else {
                    MatrixTitle(title, Modifier.padding(horizontal = VxSpace.lg))
                    Spacer(Modifier.height(VxSpace.sm))
                    Row(Modifier.fillMaxWidth().padding(horizontal = VxSpace.md)) {
                        state.weekDays.forEach { d -> DayHeaderCell(d, onIntent, Modifier.weight(1f)) }
                    }
                }
                Spacer(Modifier.height(VxSpace.md))
                HorizontalDivider(Modifier.padding(horizontal = VxSpace.lg), color = colors.outlineVariant.copy(alpha = 0.7f))
                if (state.rows.isEmpty()) {
                    Text(
                        stringResource(Res.string.calendar_no_habits_in_this_range),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(VxSpace.lg)
                    )
                }
                state.rows.forEachIndexed { index, row ->
                    MatrixRowView(row, layout, onIntent, onPastTap, onPastLongPress)
                    if (index != state.rows.lastIndex) {
                        HorizontalDivider(Modifier.padding(horizontal = VxSpace.lg), color = colors.outlineVariant.copy(alpha = 0.4f))
                    }
                }
            }
        }
    }
}

/** Width of one day column when the matrix is side by side: a full touch target. */
private val DAY_COLUMN = 48.dp

/** Card width from which five 48 dp days still leave the habit name (with its icon) about 120 dp. */
private val WIDE_MATRIX_MIN_WIDTH = 424.dp

/** Card width from which, without the icon and with two-line names, the name still gets about 96 dp. */
private val COMPACT_MATRIX_MIN_WIDTH = 356.dp

/**
 * WIDE: icon, name, five 48 dp days. COMPACT (most 390–455 dp phones): the same row without the
 * icon, names on up to two lines. STACKED (narrower phones): the name above a full-width row of days.
 */
/** Calendar width in wide landscape windows: room for the month and the day card side by side. */
private val CALENDAR_WIDE_MAX_WIDTH = 960.dp

private enum class MatrixLayout { WIDE, COMPACT, STACKED }

@Composable
private fun MatrixTitle(title: String, modifier: Modifier) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = LuminaTheme.colors.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
private fun DayHeaderCell(d: DayHeader, onIntent: (CalendarIntent) -> Unit, modifier: Modifier) {
    val colors = LuminaTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.heightIn(min = 48.dp).clip(VxShape.tile)
            .hapticClickable(kind = VxHaptic.Select) { onIntent(CalendarIntent.Select(d.date)) }
            .semantics { contentDescription = "${d.dayName} ${d.dayNumber}${if (d.isToday) ", today" else ""}" }
    ) {
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(if (d.isSelected) colors.primary else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(Res.string.calendar_value_fmt, d.dayNumber),
                style = MaterialTheme.typography.labelLarge,
                color = when {
                    d.isSelected -> colors.onPrimary
                    d.isToday -> colors.primary
                    else -> colors.onSurfaceVariant
                }
            )
        }
        Text(
            d.dayName,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (d.isSelected) FontWeight.Bold else FontWeight.Normal),
            color = if (d.isSelected) colors.primary else colors.onSurfaceVariant
        )
    }
}

@Composable
private fun MatrixRowView(
    row: MatrixRow,
    layout: MatrixLayout,
    onIntent: (CalendarIntent) -> Unit,
    onPastTap: () -> Unit,
    onPastLongPress: (MatrixCell, String) -> Unit
) {
    val colors = LuminaTheme.colors
    val compact = layout == MatrixLayout.COMPACT
    val name = @Composable { modifier: Modifier ->
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            if (!compact) {
                IconBadge(VxIcons.forKey(row.habit.icon), habitAccent(row.habit.color, colors.isDark), size = 36.dp, iconSize = 18.dp)
                Spacer(Modifier.width(VxSpace.sm))
            }
            Column {
                Text(
                    row.habit.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                    maxLines = if (compact) 2 else 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(row.timeLabel, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal), color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
    if (layout != MatrixLayout.STACKED) {
        Row(Modifier.fillMaxWidth().padding(start = VxSpace.md, end = VxSpace.sm, top = 2.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            name(Modifier.weight(1f))
            row.cells.forEach { cell -> DayCell(row, cell, onIntent, onPastTap, onPastLongPress, Modifier.width(DAY_COLUMN)) }
        }
    } else {
        Column(Modifier.fillMaxWidth().padding(start = VxSpace.md, end = VxSpace.md, top = VxSpace.sm)) {
            name(Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth()) {
                row.cells.forEach { cell -> DayCell(row, cell, onIntent, onPastTap, onPastLongPress, Modifier.weight(1f)) }
            }
        }
    }
}

/** One habit on one day: a 48 dp tall cell, at least 48 dp wide. */
@Composable
private fun DayCell(
    row: MatrixRow,
    cell: MatrixCell,
    onIntent: (CalendarIntent) -> Unit,
    onPastTap: () -> Unit,
    onPastLongPress: (MatrixCell, String) -> Unit,
    modifier: Modifier
) {
    val label = "${row.habit.title}, ${Dates.shortLabel(cell.date)}"
    val toggleToday: () -> Unit = { cell.occurrenceId?.let { onIntent(CalendarIntent.ToggleToday(it)) } }
    val correct: () -> Unit = { onPastLongPress(cell, row.habit.title) }
    val circle = @Composable { state: CheckState, onClick: (() -> Unit)?, text: String, onLong: (() -> Unit)? ->
        CheckCircle(state, onClick, text, modifier, size = 24.dp, touchWidth = DAY_COLUMN, onLongClick = onLong)
    }
    when (cell.kind) {
        CellKind.DONE_TODAY -> circle(CheckState.DONE, toggleToday, label, null)
        CellKind.OPEN_TODAY -> circle(CheckState.OPEN, toggleToday, label, null)
        CellKind.DONE_PAST -> circle(CheckState.DONE_MUTED, onPastTap, label, correct)
        CellKind.MISSED -> circle(CheckState.MISSED, onPastTap, "$label, not done", correct)
        CellKind.SKIPPED -> circle(CheckState.SKIPPED, null, "$label, skipped", null)
        CellKind.FUTURE -> circle(CheckState.DISABLED, null, "$label, upcoming", null)
        CellKind.REST -> Box(
            modifier.width(DAY_COLUMN).height(48.dp).semantics { contentDescription = "$label, rest day" },
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.width(8.dp).height(2.dp).clip(VxShape.pill).background(LuminaTheme.colors.outlineVariant))
        }
    }
}

private data class LegendItem(val color: Color, val label: String, val filled: Boolean, val check: Boolean = false, val minus: Boolean = false)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legend(items: List<LegendItem>) {
    val colors = LuminaTheme.colors
    // Wraps on narrow phones instead of running off the edge.
    FlowRow(
        Modifier.fillMaxWidth().padding(horizontal = VxSpace.sm),
        horizontalArrangement = Arrangement.spacedBy(VxSpace.lg),
        verticalArrangement = Arrangement.spacedBy(VxSpace.xs)
    ) {
        items.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(12.dp).clip(CircleShape)
                        .background(if (item.filled) item.color else Color.Transparent)
                        .border(1.dp, item.color, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.check) Icon(VxIcons.Check, null, tint = item.color, modifier = Modifier.size(8.dp))
                    if (item.minus) Icon(VxIcons.Minus, null, tint = item.color, modifier = Modifier.size(8.dp))
                }
                Spacer(Modifier.width(6.dp))
                Text(item.label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal), color = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MonthView(state: CalendarUiState, onIntent: (CalendarIntent) -> Unit, sideBySide: Boolean) {
    if (sideBySide) {
        Row(horizontalArrangement = Arrangement.spacedBy(VxSpace.lg)) {
            Column(Modifier.weight(1.25f)) { MonthGridCard(state, onIntent) }
            Column(Modifier.weight(1f)) { DayCard(state) }
        }
    } else {
        MonthGridCard(state, onIntent)
        Spacer(Modifier.height(VxSpace.lg))
        DayCard(state)
    }
}

/** The month as a heat map, with month switching and the legend. */
@Composable
private fun MonthGridCard(state: CalendarUiState, onIntent: (CalendarIntent) -> Unit) {
    val colors = LuminaTheme.colors
    VxCard(elevated = true) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(VxIcons.ChevronLeft, stringResource(Res.string.calendar_previous_month), onClick = { onIntent(CalendarIntent.ShiftMonth(-1)) })
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(state.monthLabel, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                Text(
                    state.monthStats.rate?.let { "$it% completed · ${state.monthStats.completed} of ${state.monthStats.eligible}" } ?: stringResource(Res.string.calendar_no_completed_days_yet),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            RoundIconButton(VxIcons.ChevronRight, stringResource(Res.string.calendar_next_month), onClick = { onIntent(CalendarIntent.ShiftMonth(1)) })
        }
        Spacer(Modifier.height(VxSpace.md))
        Row(Modifier.fillMaxWidth()) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                Text(it, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.height(VxSpace.xs))
        state.monthCells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { cell -> HeatCell(cell, Modifier.weight(1f), onClick = { cell.date?.let { onIntent(CalendarIntent.Select(it)) } }) }
            }
        }
        Spacer(Modifier.height(VxSpace.md))
        Row(horizontalArrangement = Arrangement.spacedBy(VxSpace.md), verticalAlignment = Alignment.CenterVertically) {
            listOf(3 to "High", 2 to "Medium", 1 to "Low", 0 to "None").forEach { (level, label) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(heatColor(level)).border(1.dp, colors.outlineVariant, RoundedCornerShape(3.dp)))
                    Spacer(Modifier.width(4.dp))
                    Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal), color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

/** The selected day: what was scheduled and how each habit went. */
@Composable
private fun DayCard(state: CalendarUiState) {
    val colors = LuminaTheme.colors
    VxCard {
        Text(state.selectedLabel, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
        val s = state.selectedStats
        Text(
            when {
                state.selected != null && state.today != null && state.selected > state.today -> "Upcoming day"
                s.scheduled == 0 -> "Nothing was scheduled — rest day"
                else -> "${s.completed} of ${s.eligible + s.pending} done" + (if (s.skipped > 0) " · ${s.skipped} skipped" else "")
            },
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
        Spacer(Modifier.height(VxSpace.sm))
        state.selectedItems.forEach { item ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                val (icon, tint, text) = when (item.status) {
                    ActionStatus.COMPLETE, ActionStatus.MINIMUM -> Triple(VxIcons.Check, colors.statusSuccess, if (item.status == ActionStatus.MINIMUM) "Minimum" else "Done")
                    ActionStatus.SKIPPED -> Triple(VxIcons.SkipForward, colors.onSurfaceVariant, "Skipped")
                    else -> Triple(VxIcons.Clock, colors.onSurfaceVariant, if (item.isPast) "Not done" else "Open")
                }
                Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(VxSpace.sm))
                Text(item.habit.title, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(stringResource(Res.string.today_value_fmt_2, TimeFormat.display(item.habit.time), text), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun heatColor(level: Int): Color {
    val colors = LuminaTheme.colors
    return when (level) {
        3 -> colors.primary
        2 -> colors.primary.copy(alpha = 0.55f)
        1 -> colors.primary.copy(alpha = 0.22f)
        0 -> colors.surfaceContainerHigh
        else -> Color.Transparent
    }
}

@Composable
private fun HeatCell(cell: MonthCell, modifier: Modifier, onClick: () -> Unit) {
    val colors = LuminaTheme.colors
    Box(modifier.aspectRatio(1f).padding(3.dp), contentAlignment = Alignment.Center) {
        if (cell.date == null) return@Box
        val bg = heatColor(cell.level)
        val description = "${Dates.shortLabel(cell.date)}: " + when {
            cell.isFuture -> "upcoming"
            cell.level == -1 -> "nothing scheduled"
            else -> "${cell.rate ?: 0} percent completed"
        }
        Box(
            Modifier.fillMaxSize().clip(VxShape.small).background(bg)
                .then(if (cell.isSelected) Modifier.border(2.dp, colors.onSurface, VxShape.small) else if (cell.isToday) Modifier.border(1.5.dp, colors.primary, VxShape.small) else Modifier)
                .hapticClickable(onClick = onClick)
                .semantics { contentDescription = description },
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(Res.string.calendar_value_fmt, cell.date.day),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (cell.isToday) FontWeight.Bold else FontWeight.Medium),
                color = when {
                    cell.level == 3 || cell.level == 2 -> colors.onPrimary
                    cell.isFuture -> colors.textTertiary
                    else -> colors.onSurface
                }
            )
        }
    }
}
