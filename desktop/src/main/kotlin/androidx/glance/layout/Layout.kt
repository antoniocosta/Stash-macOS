package androidx.glance.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.InertModifier

/* Glance's layout (inert on macOS: see androidx/glance/Glance.kt). */

class Alignment(val horizontal: Horizontal, val vertical: Vertical) {
    class Horizontal private constructor() {
        companion object {
            val Start = Horizontal()
            val CenterHorizontally = Horizontal()
            val End = Horizontal()
        }
    }

    class Vertical private constructor() {
        companion object {
            val Top = Vertical()
            val CenterVertically = Vertical()
            val Bottom = Vertical()
        }
    }

    companion object {
        val TopStart = Alignment(Horizontal.Start, Vertical.Top)
        val Center = Alignment(Horizontal.CenterHorizontally, Vertical.CenterVertically)
        val BottomStart = Alignment(Horizontal.Start, Vertical.Bottom)
        val Top = Vertical.Top
        val CenterVertically = Vertical.CenterVertically
        val Bottom = Vertical.Bottom
        val Start = Horizontal.Start
        val CenterHorizontally = Horizontal.CenterHorizontally
        val End = Horizontal.End
    }
}

class ContentScale private constructor() {
    companion object {
        val Crop = ContentScale()
        val Fit = ContentScale()
        val FillBounds = ContentScale()
    }
}

interface RowScope {
    fun GlanceModifier.defaultWeight(): GlanceModifier = then(InertModifier)
}

interface ColumnScope {
    fun GlanceModifier.defaultWeight(): GlanceModifier = then(InertModifier)
}

private object InertRowScope : RowScope
private object InertColumnScope : ColumnScope

@Composable
fun Box(
    modifier: GlanceModifier = GlanceModifier,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable () -> Unit,
) = content()

@Composable
fun Row(
    modifier: GlanceModifier = GlanceModifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    content: @Composable RowScope.() -> Unit,
) = InertRowScope.content()

@Composable
fun Column(
    modifier: GlanceModifier = GlanceModifier,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) = InertColumnScope.content()

@Composable
fun Spacer(modifier: GlanceModifier = GlanceModifier) {}

fun GlanceModifier.fillMaxSize(): GlanceModifier = then(InertModifier)
fun GlanceModifier.fillMaxWidth(): GlanceModifier = then(InertModifier)
fun GlanceModifier.fillMaxHeight(): GlanceModifier = then(InertModifier)
fun GlanceModifier.wrapContentHeight(): GlanceModifier = then(InertModifier)
fun GlanceModifier.wrapContentWidth(): GlanceModifier = then(InertModifier)
fun GlanceModifier.size(size: Dp): GlanceModifier = then(InertModifier)
fun GlanceModifier.size(width: Dp, height: Dp): GlanceModifier = then(InertModifier)
fun GlanceModifier.width(width: Dp): GlanceModifier = then(InertModifier)
fun GlanceModifier.height(height: Dp): GlanceModifier = then(InertModifier)
fun GlanceModifier.padding(all: Dp): GlanceModifier = then(InertModifier)
fun GlanceModifier.padding(horizontal: Dp = 0.dp, vertical: Dp = 0.dp): GlanceModifier = then(InertModifier)
fun GlanceModifier.padding(start: Dp = 0.dp, top: Dp = 0.dp, end: Dp = 0.dp, bottom: Dp = 0.dp): GlanceModifier =
    then(InertModifier)
