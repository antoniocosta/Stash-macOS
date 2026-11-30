package androidx.glance.appwidget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.InertModifier

/** Glance's app widget (inert on macOS: no launcher hosts widgets, so content is never provided). */
abstract class GlanceAppWidget {
    open val sizeMode: SizeMode = SizeMode.Single

    abstract suspend fun provideGlance(context: Context, id: GlanceId)
}

/** Never composes on macOS. */
suspend fun GlanceAppWidget.provideContent(content: @Composable () -> Unit): Nothing =
    kotlinx.coroutines.awaitCancellation()

/** No widget is ever placed on macOS, so there is nothing to update. */
suspend fun GlanceAppWidget.updateAll(context: Context) {}

sealed interface SizeMode {
    object Single : SizeMode
    object Exact : SizeMode
}

abstract class GlanceAppWidgetReceiver : BroadcastReceiver() {
    abstract val glanceAppWidget: GlanceAppWidget

    override fun onReceive(context: Context, intent: Intent) {}
}

@Composable
fun AndroidRemoteViews(remoteViews: RemoteViews, modifier: GlanceModifier = GlanceModifier) {}

fun GlanceModifier.appWidgetBackground(): GlanceModifier = then(InertModifier)
fun GlanceModifier.cornerRadius(radius: Dp): GlanceModifier = then(InertModifier)
