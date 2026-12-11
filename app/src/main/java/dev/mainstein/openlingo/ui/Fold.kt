package dev.mainstein.openlingo.ui

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo

/** Posture of a foldable device. [hingeDp] is the width of a physical hinge that content must avoid. */
data class FoldState(val tabletop: Boolean = false, val book: Boolean = false, val hingeDp: Dp = 0.dp)

val LocalFold = staticCompositionLocalOf { FoldState() }

@Composable
fun rememberFoldState(): FoldState {
    val activity = LocalContext.current as? Activity ?: return FoldState()
    val flow = remember(activity) { WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity) }
    val info by flow.collectAsState(initial = WindowLayoutInfo(emptyList()))
    val density = LocalDensity.current
    val fold = info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull() ?: return FoldState()
    val split = fold.state == FoldingFeature.State.HALF_OPENED || fold.isSeparating
    if (!split) return FoldState()
    val horizontal = fold.orientation == FoldingFeature.Orientation.HORIZONTAL
    val hingePx = if (horizontal) fold.bounds.height() else fold.bounds.width()
    val hinge = with(density) { hingePx.toDp() }
    return FoldState(tabletop = horizontal, book = !horizontal, hingeDp = hinge)
}
