package android.widget

/** RemoteViews, inert: only upstream's home screen widget builds them, and macOS hosts none. */
class RemoteViews(val packageName: String, val layoutId: Int) {
    fun setTextViewText(viewId: Int, text: CharSequence) {}
    fun setTextColor(viewId: Int, color: Int) {}
    fun setColorInt(viewId: Int, methodName: String, notNight: Int, night: Int) {}
}
