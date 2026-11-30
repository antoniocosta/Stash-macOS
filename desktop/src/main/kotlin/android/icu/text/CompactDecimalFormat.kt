package android.icu.text

import java.util.Locale

/** android.icu.text.CompactDecimalFormat: ICU4J's, which the Android framework repackages. */
class CompactDecimalFormat private constructor(private val format: com.ibm.icu.text.CompactDecimalFormat) {
    enum class CompactStyle { SHORT, LONG }

    var maximumFractionDigits: Int
        get() = format.maximumFractionDigits
        set(value) { format.maximumFractionDigits = value }

    var minimumFractionDigits: Int
        get() = format.minimumFractionDigits
        set(value) { format.minimumFractionDigits = value }

    var maximumSignificantDigits: Int
        get() = format.maximumSignificantDigits
        set(value) { format.maximumSignificantDigits = value }

    var minimumSignificantDigits: Int
        get() = format.minimumSignificantDigits
        set(value) { format.minimumSignificantDigits = value }

    val decimalFormatSymbols: com.ibm.icu.text.DecimalFormatSymbols get() = format.decimalFormatSymbols

    fun format(number: Long): String = format.format(number)
    fun format(number: Double): String = format.format(number)
    fun format(number: Any): String = format.format(number)

    companion object {
        @JvmStatic
        fun getInstance(locale: Locale, style: CompactStyle): CompactDecimalFormat = CompactDecimalFormat(
            com.ibm.icu.text.CompactDecimalFormat.getInstance(
                locale,
                if (style == CompactStyle.LONG) com.ibm.icu.text.CompactDecimalFormat.CompactStyle.LONG
                else com.ibm.icu.text.CompactDecimalFormat.CompactStyle.SHORT,
            ),
        )
    }
}
