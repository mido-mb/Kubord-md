package com.example.data

/**
 * Converts plain Latin letters/digits into universal Unicode Typewriter Monospace glyphs
 * (Mathematical Monospace block U+1D670..U+1D6A3, U+1D7F6..U+1D7FF) and optionally applies
 * graceful connected Arabic tatweel/kashida styling so typed text carries the vintage
 * typewriter aesthetic across WhatsApp, Instagram, Notes, and all Android apps.
 */
object TypewriterTextStyler {

    // Arabic letters that connect to the following letter (dual-joining)
    private val arabicDualJoining: Set<Char> = setOf(
        'ب', 'ت', 'ث', 'ج', 'ح', 'خ', 'س', 'ش', 'ص', 'ض', 'ط', 'ظ',
        'ع', 'غ', 'ف', 'ق', 'ك', 'ل', 'م', 'ن', 'ه', 'ي', 'ئ', 'پ', 'ڤ', 'گ'
    )

    // Arabic letters that can be joined from the previous letter
    private val arabicConnectableFromPrev: Set<Char> = arabicDualJoining + setOf(
        'ا', 'أ', 'إ', 'آ', 'ٱ', 'د', 'ذ', 'ر', 'ز', 'و', 'ؤ', 'ة', 'ى', 'ـ'
    )

    fun styleCharacter(
        raw: String,
        prevChar: Char?,
        language: KeyboardLanguage
    ): String {
        if (raw.isEmpty()) return raw
        if (language == KeyboardLanguage.ARABIC) {
            if (raw.length == 1) {
                val ch = raw[0]
                if (prevChar != null &&
                    prevChar in arabicDualJoining &&
                    ch in arabicConnectableFromPrev &&
                    ch != 'ـ'
                ) {
                    return "ـ$ch"
                }
            }
            return raw
        }
        return styleText(raw, decorateArabic = false)
    }

    fun styleText(input: String, decorateArabic: Boolean = true): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length * 2)
        var prevPlain: Char? = null
        var i = 0
        while (i < input.length) {
            val cp = input.codePointAt(i)
            val charCount = Character.charCount(cp)
            when (cp) {
                in 'A'.code..'Z'.code -> {
                    sb.appendCodePoint(0x1D670 + (cp - 'A'.code))
                    prevPlain = cp.toChar()
                }
                in 'a'.code..'z'.code -> {
                    sb.appendCodePoint(0x1D68A + (cp - 'a'.code))
                    prevPlain = cp.toChar()
                }
                in '0'.code..'9'.code -> {
                    sb.appendCodePoint(0x1D7F6 + (cp - '0'.code))
                    prevPlain = cp.toChar()
                }
                else -> {
                    val ch = if (charCount == 1) input[i] else null
                    if (decorateArabic && ch != null &&
                        prevPlain != null &&
                        prevPlain in arabicDualJoining &&
                        ch in arabicConnectableFromPrev &&
                        ch != 'ـ'
                    ) {
                        sb.append('ـ')
                    }
                    sb.appendCodePoint(cp)
                    prevPlain = ch
                }
            }
            i += charCount
        }
        return sb.toString()
    }

    /**
     * Normalizes Unicode typewriter monospace glyphs and Arabic tatweel back into plain characters
     * so dictionary word suggestions still match accurately while typewriter output is active.
     */
    fun toPlainText(input: String): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length)
        var i = 0
        while (i < input.length) {
            val cp = input.codePointAt(i)
            val charCount = Character.charCount(cp)
            when (cp) {
                in 0x1D670..0x1D689 -> sb.append(('A'.code + (cp - 0x1D670)).toChar())
                in 0x1D68A..0x1D6A3 -> sb.append(('a'.code + (cp - 0x1D68A)).toChar())
                in 0x1D7F6..0x1D7FF -> sb.append(('0'.code + (cp - 0x1D7F6)).toChar())
                'ـ'.code -> { /* skip tatweel for lookup */ }
                else -> sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString()
    }
}
