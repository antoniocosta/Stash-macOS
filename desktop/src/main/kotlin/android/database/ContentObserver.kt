package android.database

import android.net.Uri
import android.os.Handler

/** Desktop shim for android.database.ContentObserver (see ContentResolver.registerContentObserver). */
abstract class ContentObserver(private val handler: Handler?) {
    open fun deliverSelfNotifications(): Boolean = false

    open fun onChange(selfChange: Boolean) {}

    open fun onChange(selfChange: Boolean, uri: Uri?) = onChange(selfChange)

    fun dispatchChange(selfChange: Boolean, uri: Uri?) {
        if (handler == null) onChange(selfChange, uri) else handler.post { onChange(selfChange, uri) }
    }
}
