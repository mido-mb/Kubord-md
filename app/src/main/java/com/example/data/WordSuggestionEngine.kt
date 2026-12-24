package com.example.data

object WordSuggestionEngine {

    private val defaultEnglish = listOf("I'm", "I", "The")
    private val defaultArabic = listOf("أنا", "في", "مرحباً")

    private val englishWords: List<String> = listOf(
        "the", "be", "to", "of", "and", "a", "in", "that", "have", "I", "it", "for", "not", "on", "with",
        "he", "as", "you", "do", "at", "this", "but", "his", "by", "from", "they", "we", "say", "her",
        "she", "or", "an", "will", "my", "one", "all", "would", "there", "their", "what", "so", "up",
        "out", "if", "about", "who", "get", "which", "go", "me", "when", "make", "can", "like", "time",
        "no", "just", "him", "know", "take", "people", "into", "year", "your", "good", "some", "could",
        "them", "see", "other", "than", "then", "now", "look", "only", "come", "its", "over", "think",
        "also", "back", "after", "use", "two", "how", "our", "work", "first", "well", "way", "even",
        "new", "want", "because", "any", "these", "give", "day", "most", "us", "hello", "hey", "hi",
        "thanks", "thank", "please", "sorry", "great", "awesome", "amazing", "love", "happy", "nice",
        "cool", "beautiful", "today", "tomorrow", "yesterday", "morning", "night", "evening", "friend",
        "friends", "family", "home", "phone", "keyboard", "typewriter", "retro", "vintage", "dark",
        "light", "mode", "theme", "app", "android", "settings", "arabic", "english", "language", "emoji",
        "sound", "click", "message", "call", "meet", "meeting", "ready", "done", "yes", "sure", "okay",
        "maybe", "never", "always", "really", "very", "much", "more", "best", "better", "need", "help",
        "find", "send", "share", "copy", "paste", "open", "close", "start", "stop", "check", "update",
        "photo", "video", "music", "game", "play", "read", "write", "typing", "text", "word", "words",
        "name", "number", "email", "address", "place", "city", "country", "world", "life", "mind",
        "heart", "dream", "hope", "peace", "smile", "laugh", "wait", "later", "soon", "right", "left",
        "here", "where", "why", "before", "after", "between", "around", "again", "still", "every",
        "each", "both", "many", "few", "little", "big", "small", "fast", "slow", "old", "young",
        "long", "short", "high", "low", "true", "false", "real", "perfect", "simple", "easy", "hard",
        "strong", "bright", "clean", "classic", "modern", "style", "design", "color", "black", "white",
        "red", "silver", "gold", "steel", "I'm", "I'll", "I've", "don't", "can't", "won't", "it's",
        "that's", "we're", "you're", "they're", "isn't", "didn't", "let's", "what's", "how's",
        "welcome", "enjoy", "congrats", "brilliant", "wonderful", "fantastic", "excellent", "coffee",
        "food", "water", "sleep", "weather", "rain", "sunny", "weekend", "monday", "friday", "sunday",
        "party", "travel", "flight", "hotel", "book", "movie", "watch", "listen", "talk", "remember"
    )

    private val arabicWords: List<String> = listOf(
        "أنا", "أنت", "أنتِ", "نحن", "هو", "هي", "هم", "في", "من", "إلى", "على", "عن", "مع", "هذا",
        "هذه", "ذلك", "تلك", "التي", "الذي", "الذين", "ما", "ماذا", "لماذا", "كيف", "متى", "أين",
        "هل", "نعم", "لا", "ليس", "لكن", "أو", "ثم", "بل", "إن", "أن", "كان", "كانت", "يكون", "تكون",
        "مرحباً", "أهلاً", "السلام", "عليكم", "ورحمة", "الله", "وبركاته", "صباح", "الخير", "مساء",
        "النور", "شكراً", "جزيلاً", "عفواً", "من", "فضلك", "آسف", "حسناً", "تمام", "ممتاز", "رائع",
        "جميل", "جداً", "أحسنت", "مبروك", "بالتوفيق", "إن شاء الله", "ما شاء الله", "الحمد", "لله",
        "اليوم", "غداً", "أمس", "الآن", "قريباً", "لاحقاً", "دائماً", "أبداً", "أحياناً", "هنا", "هناك",
        "كل", "بعض", "معظم", "كثير", "قليل", "جديد", "قديم", "كبير", "صغير", "سريع", "بطيء", "سهل",
        "صعب", "مهم", "حقيقي", "خاص", "عام", "أفضل", "أكثر", "أقل", "أول", "آخر", "قبل", "بعد",
        "بين", "حول", "فوق", "تحت", "أمام", "خلف", "يمين", "يسار", "فقط", "أيضاً", "حتى", "إذا",
        "لو", "عندما", "لأن", "مثل", "بدون", "خلال", "حياة", "وقت", "يوم", "سنة", "شهر", "أسبوع",
        "ساعة", "دقيقة", "عمل", "شغل", "دراسة", "مدرسة", "جامعة", "بيت", "منزل", "مدينة", "بلد",
        "عالم", "طريق", "سفر", "طعام", "قهوة", "شاي", "ماء", "نوم", "صحة", "قلب", "حب", "سلام",
        "سعادة", "أمل", "حلم", "فكرة", "رسالة", "مكالمة", "صورة", "فيديو", "موسيقى", "صوت", "كتابة",
        "كيبورد", "لوحة", "مفاتيح", "آلة", "كاتبة", "كلاسيكي", "احترافي", "وضع", "داكن", "فاتح",
        "لغة", "عربي", "العربية", "إنجليزي", "الإنجليزية", "إعدادات", "مظهر", "ألوان", "خط", "زر",
        "شاشة", "تطبيق", "هاتف", "جوال", "أندرويد", "أريد", "أحب", "أعرف", "أعتقد", "أشعر", "أذهب",
        "أعمل", "أكتب", "أقرأ", "أسمع", "أرى", "أنتظر", "تفضل", "تحدث", "ساعدني", "أرسل", "انسخ",
        "الصق", "افتح", "أغلق", "ابحث", "حفظ", "تعديل", "مشاركة", "صديق", "أصدقاء", "عائلة", "أمي",
        "أبي", "أخي", "أختي", "شباب", "بنات", "واحد", "اثنين", "ثلاثة", "كلام", "كلمة", "كلمات",
        "سؤال", "جواب", "قصة", "كتاب", "صفحة", "موضوع", "موعد", "اجتماع", "عطلة", "الجمعة", "مبارك",
        "كل عام", "وأنت", "بخير", "رمضان", "عيد", "سعيد", "تصبح", "على خير", "كيف حالك", "الحمدلله"
    )

    fun suggest(
        currentWord: String,
        language: KeyboardLanguage,
        learnedWords: Map<String, Int>
    ): List<String> {
        val trimmed = TypewriterTextStyler.toPlainText(currentWord).trim()
        if (trimmed.isEmpty()) {
            return if (language == KeyboardLanguage.ARABIC) defaultArabic else defaultEnglish
        }

        val lower = trimmed.lowercase()
        val dict = if (language == KeyboardLanguage.ARABIC) arabicWords else englishWords
        val isCapitalized = language == KeyboardLanguage.ENGLISH &&
            trimmed.firstOrNull()?.isUpperCase() == true

        val learnedMatches = learnedWords.entries
            .filter { (word, _) ->
                word.lowercase().startsWith(lower) && word.lowercase() != lower
            }
            .sortedByDescending { it.value }
            .map { it.key }

        val dictMatches = dict.filter { word ->
            val wl = word.lowercase()
            wl.startsWith(lower) && wl != lower
        }

        val combined = (learnedMatches + dictMatches).distinctBy { it.lowercase() }.take(3)
        val result = if (combined.isEmpty()) {
            if (language == KeyboardLanguage.ARABIC) {
                listOf(trimmed, "في", "على").distinct().take(3)
            } else {
                listOf(trimmed, "the", "and").distinct().take(3)
            }
        } else {
            val formatted = if (isCapitalized) {
                combined.map { w -> w.replaceFirstChar { it.uppercase() } }
            } else {
                combined
            }
            formatted
        }

        return result.take(3)
    }
}
