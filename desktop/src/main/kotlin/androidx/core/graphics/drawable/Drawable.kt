package androidx.core.graphics.drawable

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable

/** core-ktx's Drawable.toBitmap: the drawable at [width] x [height] (its own size by default). */
fun Drawable.toBitmap(width: Int = intrinsicWidth, height: Int = intrinsicHeight, config: Bitmap.Config? = null): Bitmap {
    val bitmap = (this as BitmapDrawable).bitmap
    return if (bitmap.width == width && bitmap.height == height) bitmap else Bitmap.createScaledBitmap(bitmap, width, height, true)
}
