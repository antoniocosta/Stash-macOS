package androidx.compose.ui.window

import android.view.Window

/**
 * Compose's Android-only DialogWindowProvider (the view a dialog's content sits in). Desktop
 * dialogs are AWT windows with no android.view.Window, so no view in a desktop hierarchy is one:
 * upstream's lookup finds none, as it would for content that isn't in a dialog.
 */
interface DialogWindowProvider {
    val window: Window
}
