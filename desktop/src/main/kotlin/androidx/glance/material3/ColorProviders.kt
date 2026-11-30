package androidx.glance.material3

import androidx.compose.material3.ColorScheme
import androidx.glance.unit.ColorProvider

/** Glance's Material 3 colour roles (inert on macOS: see androidx/glance/Glance.kt). */
class ColorProviders internal constructor() {
    val primary: ColorProvider = InertColor
    val onPrimary: ColorProvider = InertColor
    val surface: ColorProvider = InertColor
    val onSurface: ColorProvider = InertColor
    val onSurfaceVariant: ColorProvider = InertColor
    val background: ColorProvider = InertColor
    val onBackground: ColorProvider = InertColor

    private object InertColor : ColorProvider

    companion object {
        internal val Inert = ColorProviders()
    }
}

fun ColorProviders(light: ColorScheme, dark: ColorScheme): ColorProviders = ColorProviders.Inert
