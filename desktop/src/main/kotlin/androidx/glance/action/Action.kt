package androidx.glance.action

import androidx.glance.GlanceModifier
import androidx.glance.InertModifier

/** Glance's click action (inert on macOS: see androidx/glance/Glance.kt). */
interface Action

fun GlanceModifier.clickable(onClick: Action): GlanceModifier = then(InertModifier)
