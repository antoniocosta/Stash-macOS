package android.appwidget

import android.content.ComponentName
import android.content.Context

/** macOS has no launcher widgets: no provider ever has an instance placed. */
class AppWidgetManager private constructor() {
    fun getAppWidgetIds(provider: ComponentName): IntArray = IntArray(0)

    companion object {
        private val instance = AppWidgetManager()

        @JvmStatic fun getInstance(context: Context): AppWidgetManager = instance
    }
}
