package androidx.glance.semantics

import androidx.glance.GlanceModifier
import androidx.glance.InertModifier

/** Glance's semantics (inert on macOS: see androidx/glance/Glance.kt). */
class SemanticsPropertyReceiver internal constructor()

var SemanticsPropertyReceiver.contentDescription: String
    get() = ""
    set(@Suppress("UNUSED_PARAMETER") value) {}

fun GlanceModifier.semantics(properties: SemanticsPropertyReceiver.() -> Unit): GlanceModifier = then(InertModifier)
