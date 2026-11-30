package android.icu.text

import java.util.Locale

/** android.icu.text.MessageFormat: ICU4J's (plural, select and selectordinal arguments included). */
class MessageFormat(pattern: String, locale: Locale = Locale.getDefault()) {
    private val format = com.ibm.icu.text.MessageFormat(pattern, locale)

    fun format(arguments: Array<out Any?>): String = format.format(arguments)

    fun format(arguments: Map<String, Any?>): String = format.format(arguments)

    companion object {
        @JvmStatic
        fun format(pattern: String, vararg arguments: Any?): String = com.ibm.icu.text.MessageFormat.format(pattern, *arguments)
    }
}
