package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.AccentStyle

// Signature Brand & App Colors (Industrial Silver / Obsidian / Carriage Red)
val CarriageRed = Color(0xFFD92D2D)
val CarriageRedLight = Color(0xFFEF4444)
val CarriageRedDark = Color(0xFF9E1C1C)

// Light App Palette
val LightBackground = Color(0xFFEEF0F3)
val LightSurface = Color(0xFFF8F9FB)
val LightSurfaceVariant = Color(0xFFE3E6EC)
val LightSurfaceContainerLow = Color(0xFFF4F6F8)
val LightSurfaceContainerHigh = Color(0xFFE0E4EB)
val LightPrimary = Color(0xFF23272F)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD9DDE4)
val LightOnPrimaryContainer = Color(0xFF13161B)
val LightSecondary = Color(0xFFD92D2D)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFCE2E2)
val LightOnSecondaryContainer = Color(0xFF6B1111)
val LightTertiary = Color(0xFF475569)
val LightOnBackground = Color(0xFF16191E)
val LightOnSurface = Color(0xFF16191E)
val LightOnSurfaceVariant = Color(0xFF535B68)
val LightOutline = Color(0xFFB9C0CC)
val LightOutlineVariant = Color(0xFFD5DAE2)

// Dark App Palette
val DarkBackground = Color(0xFF0E1014)
val DarkSurface = Color(0xFF15181E)
val DarkSurfaceVariant = Color(0xFF212630)
val DarkSurfaceContainerLow = Color(0xFF13161C)
val DarkSurfaceContainerHigh = Color(0xFF242934)
val DarkPrimary = Color(0xFFE6EAF0)
val DarkOnPrimary = Color(0xFF14171D)
val DarkPrimaryContainer = Color(0xFF2B313D)
val DarkOnPrimaryContainer = Color(0xFFF1F4F8)
val DarkSecondary = Color(0xFFEF4444)
val DarkOnSecondary = Color(0xFF1F0606)
val DarkSecondaryContainer = Color(0xFF4D1A1A)
val DarkOnSecondaryContainer = Color(0xFFFFD6D6)
val DarkTertiary = Color(0xFF94A3B8)
val DarkOnBackground = Color(0xFFEDF0F5)
val DarkOnSurface = Color(0xFFEDF0F5)
val DarkOnSurfaceVariant = Color(0xFF9BA4B4)
val DarkOutline = Color(0xFF3E4654)
val DarkOutlineVariant = Color(0xFF282E38)

/**
 * Exact mechanical typewriter surface palette used by the live keyboard chassis,
 * steel typebar arms, circular keycaps, suggestion bar, emoji panel, and clipboard panel.
 */
data class TypewriterKeyboardPalette(
    val isDark: Boolean,
    val chassisTop: Color,
    val chassisBottom: Color,
    val toolbarBackground: Color,
    val toolbarDivider: Color,
    val toolbarIcon: Color,
    val suggestionText: Color,
    val suggestionPrimaryText: Color,
    val slotHousingDark: Color,
    val slotHousingMid: Color,
    val slotHighlight: Color,
    val leverBase: Color,
    val leverHighlight: Color,
    val leverEdge: Color,
    val leverShadow: Color,
    val leverActiveGlow: Color,
    val rivetFill: Color,
    val keyFaceTop: Color,
    val keyFaceBottom: Color,
    val keyFacePressedTop: Color,
    val keyFacePressedBottom: Color,
    val keyRimOuter: Color,
    val keyRimInner: Color,
    val keyShadow: Color,
    val keyLabel: Color,
    val keySubLabel: Color,
    val specialKeyFaceTop: Color,
    val specialKeyFaceBottom: Color,
    val specialKeyLabel: Color,
    val shiftActiveFaceTop: Color,
    val shiftActiveFaceBottom: Color,
    val shiftActiveIcon: Color,
    val backspaceTop: Color,
    val backspaceBottom: Color,
    val backspaceRim: Color,
    val backspaceIcon: Color,
    val utilityBarBackground: Color,
    val utilityIcon: Color,
    val popupBackground: Color,
    val popupBorder: Color,
    val popupText: Color,
    val panelSurface: Color,
    val panelCard: Color,
    val panelChipSelected: Color,
    val accent: Color,
    val accentSubtle: Color
)

fun typewriterPalette(isDark: Boolean, accentStyle: AccentStyle): TypewriterKeyboardPalette {
    val accentPair = when (accentStyle) {
        AccentStyle.CRIMSON -> if (isDark) {
            Triple(Color(0xFFEF4444), Color(0xFFB91C1C), Color(0xFFFF7A7A))
        } else {
            Triple(Color(0xFFF03E3E), Color(0xFFC92A2A), Color(0xFF8C1414))
        }
        AccentStyle.BRASS -> if (isDark) {
            Triple(Color(0xFFD9A441), Color(0xFF9C6F1E), Color(0xFFF2CF80))
        } else {
            Triple(Color(0xFFC8922E), Color(0xFF996B19), Color(0xFF5D3E08))
        }
        AccentStyle.COBALT -> if (isDark) {
            Triple(Color(0xFF3B82F6), Color(0xFF1D4ED8), Color(0xFF93C5FD))
        } else {
            Triple(Color(0xFF2563EB), Color(0xFF1E40AF), Color(0xFF172554))
        }
        AccentStyle.EMERALD -> if (isDark) {
            Triple(Color(0xFF14B8A6), Color(0xFF0F766E), Color(0xFF5EEAD4))
        } else {
            Triple(Color(0xFF0D9488), Color(0xFF115E59), Color(0xFF064E3B))
        }
    }

    return if (!isDark) {
        // Faithful Light Silver Vintage Typewriter matching the reference screenshot
        TypewriterKeyboardPalette(
            isDark = false,
            chassisTop = Color(0xFFDEE2E6),
            chassisBottom = Color(0xFFECEFF2),
            toolbarBackground = Color(0xFFE7EAEF),
            toolbarDivider = Color(0xFFC8CFD8),
            toolbarIcon = Color(0xFF2F3640),
            suggestionText = Color(0xFF343B46),
            suggestionPrimaryText = Color(0xFF111418),
            slotHousingDark = Color(0xFF252A32),
            slotHousingMid = Color(0xFF5A6270),
            slotHighlight = Color(0xFFF8FAFC),
            leverBase = Color(0xFF98A0AB),
            leverHighlight = Color(0xFFF4F6F9),
            leverEdge = Color(0xFF3A414B),
            leverShadow = Color(0x5522272F),
            leverActiveGlow = accentPair.first,
            rivetFill = Color(0xFFCBD2DC),
            keyFaceTop = Color(0xFFFCFDFF),
            keyFaceBottom = Color(0xFFD9DEE5),
            keyFacePressedTop = Color(0xFFC9CFD8),
            keyFacePressedBottom = Color(0xFFE4E8EE),
            keyRimOuter = Color(0xFF2C323B),
            keyRimInner = Color(0xFFFFFFFF),
            keyShadow = Color(0x661C2026),
            keyLabel = Color(0xFF1B1F24),
            keySubLabel = Color(0xFF66707E),
            specialKeyFaceTop = Color(0xFFF5F7FA),
            specialKeyFaceBottom = Color(0xFFD0D6DF),
            specialKeyLabel = Color(0xFF242932),
            shiftActiveFaceTop = Color(0xFF2C323B),
            shiftActiveFaceBottom = Color(0xFF1A1E24),
            shiftActiveIcon = Color(0xFFFFFFFF),
            backspaceTop = accentPair.first,
            backspaceBottom = accentPair.second,
            backspaceRim = accentPair.third,
            backspaceIcon = Color(0xFFFFFFFF),
            utilityBarBackground = Color(0xFFE8EBEE),
            utilityIcon = Color(0xFF3A414B),
            popupBackground = Color(0xFFFFFFFF),
            popupBorder = Color(0xFF2C323B),
            popupText = Color(0xFF14171D),
            panelSurface = Color(0xFFE3E7EC),
            panelCard = Color(0xFFF7F9FB),
            panelChipSelected = accentPair.first.copy(alpha = 0.14f),
            accent = accentPair.first,
            accentSubtle = accentPair.first.copy(alpha = 0.12f)
        )
    } else {
        // Sleek Midnight Gunmetal Obsidian Typewriter (Dark Mode)
        TypewriterKeyboardPalette(
            isDark = true,
            chassisTop = Color(0xFF14171C),
            chassisBottom = Color(0xFF1B1F26),
            toolbarBackground = Color(0xFF181B21),
            toolbarDivider = Color(0xFF2C323D),
            toolbarIcon = Color(0xFFD8DEE9),
            suggestionText = Color(0xFFCBD2DF),
            suggestionPrimaryText = Color(0xFFFFFFFF),
            slotHousingDark = Color(0xFF090B0E),
            slotHousingMid = Color(0xFF2E3440),
            slotHighlight = Color(0xFF6A7385),
            leverBase = Color(0xFF454D5B),
            leverHighlight = Color(0xFF9EA8BA),
            leverEdge = Color(0xFF12151A),
            leverShadow = Color(0xAA000000),
            leverActiveGlow = accentPair.first,
            rivetFill = Color(0xFF7D8696),
            keyFaceTop = Color(0xFF363C47),
            keyFaceBottom = Color(0xFF1C2027),
            keyFacePressedTop = Color(0xFF171A20),
            keyFacePressedBottom = Color(0xFF2B313B),
            keyRimOuter = Color(0xFF8892A4),
            keyRimInner = Color(0xFF565F70),
            keyShadow = Color(0x99000000),
            keyLabel = Color(0xFFF2F5FA),
            keySubLabel = Color(0xFF8F99AA),
            specialKeyFaceTop = Color(0xFF2C323C),
            specialKeyFaceBottom = Color(0xFF181B21),
            specialKeyLabel = Color(0xFFE5EAF2),
            shiftActiveFaceTop = Color(0xFFE5EAF2),
            shiftActiveFaceBottom = Color(0xFFBFC8D6),
            shiftActiveIcon = Color(0xFF111419),
            backspaceTop = accentPair.first,
            backspaceBottom = accentPair.second,
            backspaceRim = accentPair.third,
            backspaceIcon = Color(0xFFFFFFFF),
            utilityBarBackground = Color(0xFF16191F),
            utilityIcon = Color(0xFFB9C2D0),
            popupBackground = Color(0xFF272C35),
            popupBorder = Color(0xFF9AA5B8),
            popupText = Color(0xFFFFFFFF),
            panelSurface = Color(0xFF14171D),
            panelCard = Color(0xFF20252E),
            panelChipSelected = accentPair.first.copy(alpha = 0.22f),
            accent = accentPair.first,
            accentSubtle = accentPair.first.copy(alpha = 0.18f)
        )
    }
}
