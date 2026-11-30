package androidx.glance

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.DpSize
import androidx.glance.layout.ContentScale
import androidx.glance.material3.ColorProviders
import androidx.glance.unit.ColorProvider

/*
 * Jetpack Glance (home screen widgets), inert. macOS has no launcher to host an app widget, so
 * nothing ever asks upstream's NowPlayingWidget for content: these types only let it compile.
 */

/** An immutable chain of modifiers, as Glance's: [then] appends. */
interface GlanceModifier {
    fun then(other: GlanceModifier): GlanceModifier = if (other === GlanceModifier) this else Combined(this, other)

    interface Element : GlanceModifier

    companion object : GlanceModifier {
        override fun then(other: GlanceModifier): GlanceModifier = other
    }

    private class Combined(val outer: GlanceModifier, val inner: GlanceModifier) : GlanceModifier
}

internal object InertModifier : GlanceModifier.Element

interface GlanceId

interface ImageProvider

private class InertImageProvider : ImageProvider

fun ImageProvider(resId: Int): ImageProvider = InertImageProvider()
fun ImageProvider(bitmap: Bitmap): ImageProvider = InertImageProvider()

class ColorFilter private constructor() {
    companion object {
        fun tint(colorProvider: ColorProvider): ColorFilter = ColorFilter()
    }
}

fun GlanceModifier.background(imageProvider: ImageProvider, colorFilter: ColorFilter? = null): GlanceModifier = then(InertModifier)
fun GlanceModifier.background(colorProvider: ColorProvider): GlanceModifier = then(InertModifier)
fun GlanceModifier.background(color: androidx.compose.ui.graphics.Color): GlanceModifier = then(InertModifier)

@Composable
fun Image(
    provider: ImageProvider,
    contentDescription: String?,
    modifier: GlanceModifier = GlanceModifier,
    contentScale: ContentScale = ContentScale.Fit,
    colorFilter: ColorFilter? = null,
) {}

val LocalContext = staticCompositionLocalOf<Context> { error("no Glance composition on macOS") }
val LocalSize = staticCompositionLocalOf { DpSize.Zero }

object GlanceTheme {
    val colors: ColorProviders
        @Composable get() = ColorProviders.Inert
}

@Composable
fun GlanceTheme(colors: ColorProviders = GlanceTheme.colors, content: @Composable () -> Unit) = content()
