package com.example.data

enum class KeyboardLanguage(val code: String, val displayLabel: String, val nativeLabel: String, val isRtl: Boolean) {
    ENGLISH("en", "EN", "English", false),
    ARABIC("ar", "ع", "العربية", true);

    fun next(): KeyboardLanguage = if (this == ENGLISH) ARABIC else ENGLISH
}

enum class KeyboardLayer {
    LETTERS,
    SYMBOLS_1,
    SYMBOLS_2,
    ARABIC_EXTRA
}

enum class KeyboardPanel {
    KEYS,
    EMOJI,
    CLIPBOARD
}

enum class ShiftState {
    OFF,
    SHIFTED,
    CAPS_LOCK
}

enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

enum class AccentStyle {
    CRIMSON,
    BRASS,
    COBALT,
    EMERALD
}

enum class KeycapStyle {
    CLASSIC_CONCAVE,
    BOLD_RIM,
    FLAT_MODERN
}

enum class SpacebarSwipeAction {
    MOVE_CURSOR,
    SWITCH_LANGUAGE
}

enum class AppLocale {
    ARABIC,
    ENGLISH
}

data class KeyboardSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentStyle: AccentStyle = AccentStyle.CRIMSON,
    val keycapStyle: KeycapStyle = KeycapStyle.CLASSIC_CONCAVE,
    val activeLanguage: KeyboardLanguage = KeyboardLanguage.ENGLISH,
    val englishEnabled: Boolean = true,
    val arabicEnabled: Boolean = true,
    val appLocale: AppLocale = AppLocale.ARABIC,
    val showMechanicalLevers: Boolean = true,
    val showNumberRow: Boolean = false,
    val showSuggestions: Boolean = true,
    val showKeyPopup: Boolean = true,
    val keySoundEnabled: Boolean = true,
    val carriageBellEnabled: Boolean = true,
    val soundVolume: Float = 0.72f,
    val hapticEnabled: Boolean = true,
    val hapticStrength: Float = 0.65f,
    val autoCapitalize: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val spacebarSwipeAction: SpacebarSwipeAction = SpacebarSwipeAction.MOVE_CURSOR,
    val keyboardHeightScale: Float = 1.0f, // 0.85f .. 1.25f
    val typewriterTextEnabled: Boolean = false
)

data class ClipboardEntry(
    val id: String,
    val text: String,
    val pinned: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class EmojiCategory(
    val id: String,
    val icon: String,
    val titleAr: String,
    val titleEn: String,
    val emojis: List<String>
)
