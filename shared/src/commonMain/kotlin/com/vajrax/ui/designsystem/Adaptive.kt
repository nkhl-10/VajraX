package com.vajrax.ui.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vajrax.ui.theme.VxSpace

/*
 * Large screens (tablets, unfolded foldables). Phones in portrait are narrower than [RailMinWidth]
 * and keep the phone layout unchanged. [RailMinWidth] is compared with the window width; the other
 * widths with a screen's own width, which next to the rail is about 100 dp less than the window.
 */

/** Window width from which the floating bottom bar becomes a rail at the left edge (Material: medium width). */
val RailMinWidth = 600.dp

/** Widest single column: lists of rows, settings and forms stay readable instead of stretching. */
val ReadableWidth = 640.dp

/** Width from which card screens (Report, Discover) show two columns side by side. */
val TwoColumnMinWidth = 680.dp

/** Width from which a landscape window splits a screen into two panes (Today, Calendar month). */
val TwoPaneMinWidth = 720.dp

/** Widest a multi-column screen grows; wider windows keep it centred. */
val WideContentMaxWidth = 1120.dp

/** Bottom room a screen keeps free for the navigation: the floating bar on phones, only the system bar next to a rail. */
val LocalNavClearance = staticCompositionLocalOf { VxSpace.navClearance }

/** Two panes only where the window is wide and landscape: in portrait a tall single column reads better. */
fun twoPanes(maxWidth: Dp, maxHeight: Dp): Boolean = maxWidth >= TwoPaneMinWidth && maxWidth > maxHeight

/** [content] at most [maxWidth] wide, centred horizontally, filling the height. */
@Composable
fun CenteredPane(maxWidth: Dp, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = maxWidth).fillMaxSize(), content = content)
    }
}
