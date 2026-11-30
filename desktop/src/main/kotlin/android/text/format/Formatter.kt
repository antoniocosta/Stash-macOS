package android.text.format

import android.content.Context
import java.util.Locale

/**
 * android.text.format.Formatter's file sizes, as AOSP formats them: SI units (1000-based, as
 * Android has since 8.0), switching unit above 900, and the "shorter" rounding for
 * [formatShortFileSize] (one decimal under 10, none from 10).
 */
object Formatter {
    @JvmStatic
    fun formatFileSize(context: Context?, sizeBytes: Long): String = format(context, sizeBytes, shorter = false)

    @JvmStatic
    fun formatShortFileSize(context: Context?, sizeBytes: Long): String = format(context, sizeBytes, shorter = true)

    private val UNITS = listOf("B", "kB", "MB", "GB", "TB", "PB")

    private fun format(context: Context?, sizeBytes: Long, shorter: Boolean): String {
        val negative = sizeBytes < 0
        var result = if (negative) -sizeBytes.toDouble() else sizeBytes.toDouble()
        var unit = 0
        while (result > 900 && unit < UNITS.size - 1) {
            result /= 1000
            unit++
        }
        val pattern = when {
            unit == 0 || result >= 100 -> "%.0f"
            result < 1 -> "%.2f"
            result < 10 -> if (shorter) "%.1f" else "%.2f"
            else -> if (shorter) "%.0f" else "%.2f"
        }
        val locale = context?.resources?.configuration?.locales?.get(0) ?: Locale.getDefault()
        val number = String.format(locale, pattern, if (negative) -result else result)
        return "$number ${UNITS[unit]}"
    }
}
