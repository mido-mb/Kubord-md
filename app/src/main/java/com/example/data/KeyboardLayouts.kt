package com.example.data

object KeyboardLayouts {

    val numberRowEnglish = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val numberRowArabic = listOf("١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "٠")

    // English QWERTY
    val englishRow1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
    val englishRow2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
    val englishRow3 = listOf("z", "x", "c", "v", "b", "n", "m")

    // Complete 33-letter Arabic layout so every primary letter is 1 tap away
    val arabicRow1 = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د")
    val arabicRow2 = listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط")
    val arabicRow3 = listOf("ذ", "ئ", "ء", "ؤ", "ر", "ى", "ة", "و", "ز", "ظ")

    // Arabic Extra Layer: Eastern numerals + Hamza/Lam-Alef + Tashkeel/Harakat
    val arabicExtraRow1 = listOf("١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "٠")
    val arabicExtraRow2 = listOf("أ", "إ", "آ", "ٱ", "لا", "لأ", "لإ", "لآ", "ـ", "«")
    val arabicExtraRow3 = listOf("َ", "ُ", "ِ", "ّ", "ْ", "ً", "ٌ", "ٍ", "؛", "»")

    // Symbols Layer 1
    val symbols1Row1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val symbols1Row2En = listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/")
    val symbols1Row2Ar = listOf("@", "#", "﷼", "_", "&", "-", "+", "(", ")", "/")
    val symbols1Row3En = listOf("*", "\"", "'", ":", ";", "!", "?")
    val symbols1Row3Ar = listOf("*", "\"", "'", ":", "؛", "!", "؟")

    // Symbols Layer 2
    val symbols2Row1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "△")
    val symbols2Row2 = listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\")
    val symbols2Row3 = listOf("%", "©", "®", "™", "✓", "[", "]")

    val longPressVariants: Map<String, List<String>> = mapOf(
        // English letters & digits
        "a" to listOf("á", "à", "â", "ä", "ã", "å", "æ"),
        "c" to listOf("ç", "ć", "č"),
        "e" to listOf("é", "è", "ê", "ë", "ē"),
        "i" to listOf("í", "ì", "î", "ï", "ī"),
        "n" to listOf("ñ", "ń"),
        "o" to listOf("ó", "ò", "ô", "ö", "õ", "ø", "œ"),
        "s" to listOf("ß", "ś", "š"),
        "u" to listOf("ú", "ù", "û", "ü", "ū"),
        "y" to listOf("ý", "ÿ"),
        "q" to listOf("1"),
        "w" to listOf("2"),
        "r" to listOf("4"),
        "t" to listOf("5"),
        "p" to listOf("0"),
        // Arabic letters & harakat
        "ا" to listOf("أ", "إ", "آ", "ٱ", "1", "١"),
        "أ" to listOf("إ", "آ", "ٱ", "ا"),
        "ل" to listOf("لا", "لأ", "لإ", "لآ"),
        "ه" to listOf("ة", "ھ"),
        "ة" to listOf("ه"),
        "ي" to listOf("ى", "ئ", "ے"),
        "ى" to listOf("ي", "ئ"),
        "و" to listOf("ؤ"),
        "د" to listOf("ذ"),
        "ذ" to listOf("د"),
        "ر" to listOf("ز"),
        "ز" to listOf("ر"),
        "ص" to listOf("ض"),
        "ض" to listOf("ص"),
        "ط" to listOf("ظ"),
        "ظ" to listOf("ط"),
        "ع" to listOf("غ"),
        "غ" to listOf("ع"),
        "ح" to listOf("خ", "ج"),
        "ك" to listOf("گ", "ڭ"),
        "ف" to listOf("ڤ"),
        "ب" to listOf("پ"),
        "ت" to listOf("ث", "ة"),
        "َ" to listOf("ً"),
        "ُ" to listOf("ٌ"),
        "ِ" to listOf("ٍ"),
        // Punctuation
        "." to listOf(",", "!", "?", "…", ":", ";", "'", "\""),
        "،" to listOf(".", "؟", "!", "؛", "…", ":", "«", "»"),
        "-" to listOf("_", "–", "—", "•"),
        "$" to listOf("€", "£", "¥", "﷼", "¢"),
        "?" to listOf("؟", "¿"),
        "!" to listOf("¡"),
        "1" to listOf("١", "¹", "½"),
        "2" to listOf("٢", "²"),
        "3" to listOf("٣", "³"),
        "0" to listOf("٠", "°", "∅")
    )

    fun primaryHintForKey(key: String, language: KeyboardLanguage): String? {
        if (language == KeyboardLanguage.ENGLISH) {
            return when (key) {
                "q" -> "1"
                "w" -> "2"
                "e" -> "3"
                "r" -> "4"
                "t" -> "5"
                "y" -> "6"
                "u" -> "7"
                "i" -> "8"
                "o" -> "9"
                "p" -> "0"
                else -> null
            }
        } else {
            return when (key) {
                "ا" -> "أ"
                "ل" -> "لا"
                "ه" -> "ة"
                "ي" -> "ى"
                "و" -> "ؤ"
                else -> null
            }
        }
    }

    fun getVariants(key: String, shiftActive: Boolean): List<String> {
        val base = longPressVariants[key.lowercase()] ?: return emptyList()
        return if (shiftActive && key.length == 1 && key[0] in 'a'..'z') {
            base.map { it.uppercase() }
        } else {
            base
        }
    }
}
