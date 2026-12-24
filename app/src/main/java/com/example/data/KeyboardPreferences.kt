package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Shared singleton repository backing both the companion app and the system InputMethodService
 * so changes made in Themes, Settings, or inside the keyboard toolbar sync instantaneously.
 */
class KeyboardPreferences private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<KeyboardSettings> = _settings.asStateFlow()

    private val _recentEmojis = MutableStateFlow(loadRecentEmojis())
    val recentEmojis: StateFlow<List<String>> = _recentEmojis.asStateFlow()

    private val _clipboardHistory = MutableStateFlow(loadClipboardHistory())
    val clipboardHistory: StateFlow<List<ClipboardEntry>> = _clipboardHistory.asStateFlow()

    private val _learnedWords = MutableStateFlow(loadLearnedWords())
    val learnedWords: StateFlow<Map<String, Int>> = _learnedWords.asStateFlow()

    fun updateSettings(transform: (KeyboardSettings) -> KeyboardSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        saveSettings(next)
    }

    fun toggleDarkLightQuick() {
        updateSettings { current ->
            val nextMode = if (current.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
            current.copy(themeMode = nextMode)
        }
    }

    fun toggleTypewriterText() {
        updateSettings { current ->
            current.copy(typewriterTextEnabled = !current.typewriterTextEnabled)
        }
    }

    fun cycleLanguage() {
        updateSettings { current ->
            val next = when {
                current.arabicEnabled && current.englishEnabled -> current.activeLanguage.next()
                current.arabicEnabled -> KeyboardLanguage.ARABIC
                else -> KeyboardLanguage.ENGLISH
            }
            current.copy(activeLanguage = next)
        }
    }

    fun recordEmoji(emoji: String) {
        val current = _recentEmojis.value.toMutableList()
        current.remove(emoji)
        current.add(0, emoji)
        val trimmed = current.take(28)
        _recentEmojis.value = trimmed
        prefs.edit().putString(KEY_RECENT_EMOJIS, JSONArray(trimmed).toString()).apply()
    }

    fun addClipboardText(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || text.length > 500) return
        val current = _clipboardHistory.value.toMutableList()
        val existing = current.firstOrNull { it.text == text }
        if (existing != null) {
            if (!existing.pinned) {
                current.remove(existing)
                current.add(0, existing.copy(timestamp = System.currentTimeMillis()))
            }
        } else {
            val pinnedCount = current.count { it.pinned }
            val insertIndex = pinnedCount.coerceAtMost(current.size)
            current.add(
                insertIndex,
                ClipboardEntry(
                    id = "${System.currentTimeMillis()}_${text.hashCode()}",
                    text = text,
                    pinned = false,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
        val trimmed = current.sortedByDescending { it.pinned }.take(24)
        _clipboardHistory.value = trimmed
        saveClipboardHistory(trimmed)
    }

    fun togglePinClipboard(id: String) {
        val updated = _clipboardHistory.value
            .map { if (it.id == id) it.copy(pinned = !it.pinned) else it }
            .sortedWith(compareByDescending<ClipboardEntry> { it.pinned }.thenByDescending { it.timestamp })
        _clipboardHistory.value = updated
        saveClipboardHistory(updated)
    }

    fun deleteClipboard(id: String) {
        val updated = _clipboardHistory.value.filterNot { it.id == id }
        _clipboardHistory.value = updated
        saveClipboardHistory(updated)
    }

    fun clearUnpinnedClipboard() {
        val updated = _clipboardHistory.value.filter { it.pinned }
        _clipboardHistory.value = updated
        saveClipboardHistory(updated)
    }

    fun learnWord(word: String) {
        val cleaned = word.trim()
        if (cleaned.length < 2 || cleaned.length > 24) return
        val map = _learnedWords.value.toMutableMap()
        map[cleaned] = (map[cleaned] ?: 0) + 1
        // Cap learned words for lean storage
        val finalMap = if (map.size > 200) {
            map.entries.sortedByDescending { it.value }.take(200).associate { it.key to it.value }
        } else {
            map
        }
        _learnedWords.value = finalMap
        val json = JSONObject()
        finalMap.forEach { (k, v) -> json.put(k, v) }
        prefs.edit().putString(KEY_LEARNED_WORDS, json.toString()).apply()
    }

    private fun loadSettings(): KeyboardSettings {
        return KeyboardSettings(
            themeMode = ThemeMode.SYSTEM,
            accentStyle = prefs.getString(KEY_ACCENT_STYLE, null)
                ?.let { runCatching { AccentStyle.valueOf(it) }.getOrNull() } ?: AccentStyle.CRIMSON,
            keycapStyle = prefs.getString(KEY_KEYCAP_STYLE, null)
                ?.let { runCatching { KeycapStyle.valueOf(it) }.getOrNull() } ?: KeycapStyle.CLASSIC_CONCAVE,
            activeLanguage = prefs.getString(KEY_ACTIVE_LANG, null)
                ?.let { runCatching { KeyboardLanguage.valueOf(it) }.getOrNull() } ?: KeyboardLanguage.ENGLISH,
            englishEnabled = prefs.getBoolean(KEY_EN_ENABLED, true),
            arabicEnabled = prefs.getBoolean(KEY_AR_ENABLED, true),
            appLocale = prefs.getString(KEY_APP_LOCALE, null)
                ?.let { runCatching { AppLocale.valueOf(it) }.getOrNull() } ?: AppLocale.ARABIC,
            showMechanicalLevers = prefs.getBoolean(KEY_SHOW_LEVERS, true),
            showNumberRow = prefs.getBoolean(KEY_SHOW_NUMBERS, false),
            showSuggestions = prefs.getBoolean(KEY_SHOW_SUGGESTIONS, true),
            showKeyPopup = prefs.getBoolean(KEY_SHOW_POPUP, true),
            keySoundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
            carriageBellEnabled = prefs.getBoolean(KEY_BELL_ENABLED, true),
            soundVolume = prefs.getFloat(KEY_SOUND_VOLUME, 0.72f).coerceIn(0f, 1f),
            hapticEnabled = prefs.getBoolean(KEY_HAPTIC_ENABLED, true),
            hapticStrength = prefs.getFloat(KEY_HAPTIC_STRENGTH, 0.65f).coerceIn(0.1f, 1f),
            autoCapitalize = prefs.getBoolean(KEY_AUTO_CAP, true),
            doubleSpacePeriod = prefs.getBoolean(KEY_DOUBLE_SPACE, true),
            spacebarSwipeAction = prefs.getString(KEY_SPACEBAR_SWIPE, null)
                ?.let { runCatching { SpacebarSwipeAction.valueOf(it) }.getOrNull() }
                ?: SpacebarSwipeAction.MOVE_CURSOR,
            keyboardHeightScale = prefs.getFloat(KEY_HEIGHT_SCALE, 1.0f).coerceIn(0.85f, 1.25f),
            typewriterTextEnabled = prefs.getBoolean(KEY_TYPEWRITER_TEXT, false)
        )
    }

    private fun saveSettings(s: KeyboardSettings) {
        prefs.edit()
            .putString(KEY_THEME_MODE, s.themeMode.name)
            .putString(KEY_ACCENT_STYLE, s.accentStyle.name)
            .putString(KEY_KEYCAP_STYLE, s.keycapStyle.name)
            .putString(KEY_ACTIVE_LANG, s.activeLanguage.name)
            .putBoolean(KEY_EN_ENABLED, s.englishEnabled)
            .putBoolean(KEY_AR_ENABLED, s.arabicEnabled)
            .putString(KEY_APP_LOCALE, s.appLocale.name)
            .putBoolean(KEY_SHOW_LEVERS, s.showMechanicalLevers)
            .putBoolean(KEY_SHOW_NUMBERS, s.showNumberRow)
            .putBoolean(KEY_SHOW_SUGGESTIONS, s.showSuggestions)
            .putBoolean(KEY_SHOW_POPUP, s.showKeyPopup)
            .putBoolean(KEY_SOUND_ENABLED, s.keySoundEnabled)
            .putBoolean(KEY_BELL_ENABLED, s.carriageBellEnabled)
            .putFloat(KEY_SOUND_VOLUME, s.soundVolume)
            .putBoolean(KEY_HAPTIC_ENABLED, s.hapticEnabled)
            .putFloat(KEY_HAPTIC_STRENGTH, s.hapticStrength)
            .putBoolean(KEY_AUTO_CAP, s.autoCapitalize)
            .putBoolean(KEY_DOUBLE_SPACE, s.doubleSpacePeriod)
            .putString(KEY_SPACEBAR_SWIPE, s.spacebarSwipeAction.name)
            .putFloat(KEY_HEIGHT_SCALE, s.keyboardHeightScale)
            .putBoolean(KEY_TYPEWRITER_TEXT, s.typewriterTextEnabled)
            .apply()
    }

    private fun loadRecentEmojis(): List<String> {
        val raw = prefs.getString(KEY_RECENT_EMOJIS, null) ?: return DEFAULT_RECENT_EMOJIS
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.getString(it) }.ifEmpty { DEFAULT_RECENT_EMOJIS }
        }.getOrDefault(DEFAULT_RECENT_EMOJIS)
    }

    private fun loadClipboardHistory(): List<ClipboardEntry> {
        val raw = prefs.getString(KEY_CLIPBOARD, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                ClipboardEntry(
                    id = obj.getString("id"),
                    text = obj.getString("text"),
                    pinned = obj.optBoolean("pinned", false),
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveClipboardHistory(items: List<ClipboardEntry>) {
        val arr = JSONArray()
        items.forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("text", entry.text)
                    put("pinned", entry.pinned)
                    put("timestamp", entry.timestamp)
                }
            )
        }
        prefs.edit().putString(KEY_CLIPBOARD, arr.toString()).apply()
    }

    private fun loadLearnedWords(): Map<String, Int> {
        val raw = prefs.getString(KEY_LEARNED_WORDS, null) ?: return emptyMap()
        return runCatching {
            val json = JSONObject(raw)
            val result = mutableMapOf<String, Int>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = json.optInt(key, 1)
            }
            result
        }.getOrDefault(emptyMap())
    }

    companion object {
        private const val PREFS_NAME = "retrotype_keyboard_prefs"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_ACCENT_STYLE = "accent_style"
        private const val KEY_KEYCAP_STYLE = "keycap_style"
        private const val KEY_ACTIVE_LANG = "active_lang"
        private const val KEY_EN_ENABLED = "en_enabled"
        private const val KEY_AR_ENABLED = "ar_enabled"
        private const val KEY_APP_LOCALE = "app_locale"
        private const val KEY_SHOW_LEVERS = "show_levers"
        private const val KEY_SHOW_NUMBERS = "show_numbers"
        private const val KEY_SHOW_SUGGESTIONS = "show_suggestions"
        private const val KEY_SHOW_POPUP = "show_popup"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_BELL_ENABLED = "bell_enabled"
        private const val KEY_SOUND_VOLUME = "sound_volume"
        private const val KEY_HAPTIC_ENABLED = "haptic_enabled"
        private const val KEY_HAPTIC_STRENGTH = "haptic_strength"
        private const val KEY_AUTO_CAP = "auto_cap"
        private const val KEY_DOUBLE_SPACE = "double_space"
        private const val KEY_SPACEBAR_SWIPE = "spacebar_swipe"
        private const val KEY_HEIGHT_SCALE = "height_scale"
        private const val KEY_TYPEWRITER_TEXT = "typewriter_text_enabled"
        private const val KEY_RECENT_EMOJIS = "recent_emojis"
        private const val KEY_CLIPBOARD = "clipboard_history"
        private const val KEY_LEARNED_WORDS = "learned_words"

        private val DEFAULT_RECENT_EMOJIS = listOf(
            "😂", "❤️", "😍", "🔥", "👍", "✨", "😊", "🙏", "🎉", "😭", "🥰", "🤩", "👏", "💯"
        )

        @Volatile
        private var instance: KeyboardPreferences? = null

        fun getInstance(context: Context): KeyboardPreferences {
            return instance ?: synchronized(this) {
                instance ?: KeyboardPreferences(context.applicationContext).also { instance = it }
            }
        }
    }
}
