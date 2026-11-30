package android.graphics.drawable

import android.graphics.Bitmap

/** Desktop shim for android.graphics.drawable.Drawable: only bitmap drawables exist (the app icon). */
abstract class Drawable {
    abstract val intrinsicWidth: Int
    abstract val intrinsicHeight: Int
}

class BitmapDrawable(val bitmap: Bitmap) : Drawable() {
    override val intrinsicWidth: Int get() = bitmap.width
    override val intrinsicHeight: Int get() = bitmap.height
}
