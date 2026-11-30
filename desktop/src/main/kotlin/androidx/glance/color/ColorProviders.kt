package androidx.glance.color

import androidx.compose.ui.graphics.Color
import androidx.glance.unit.ColorProvider

private class DayNightColorProvider(val day: Color, val night: Color) : ColorProvider

fun ColorProvider(day: Color, night: Color): ColorProvider = DayNightColorProvider(day, night)
