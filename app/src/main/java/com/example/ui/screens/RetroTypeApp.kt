package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.AppLocale
import com.example.ui.theme.CourierPrimeFamily
import com.example.ui.theme.RetroTypeTheme
import com.example.ui.theme.resolveDarkTheme
import com.example.ui.viewmodel.MainViewModel

enum class AppTab(
    val titleAr: String,
    val titleEn: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val testTag: String
) {
    HOME("الكيبورد", "Studio", Icons.Rounded.Keyboard, Icons.Outlined.Keyboard, "nav_home"),
    THEME("المظهر", "Themes", Icons.Rounded.Palette, Icons.Outlined.Palette, "nav_themes"),
    SETTINGS("الإعدادات", "Settings", Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_settings")
}

@Composable
fun RetroTypeApp(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsState()
    val imeStatus by viewModel.imeStatus.collectAsState()
    val playground by viewModel.playground.collectAsState()
    val recentEmojis by viewModel.recentEmojis.collectAsState()
    val clipboardHistory by viewModel.clipboardHistory.collectAsState()
    val learnedWords by viewModel.learnedWords.collectAsState()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }

    // Re-check system IME status every time user returns from Android Settings!
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshImeStatus()
                viewModel.refreshClipboardFromSystem()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Back handler returns from secondary tabs to Studio/Home
    BackHandler(enabled = currentTab != AppTab.HOME) {
        currentTab = AppTab.HOME
    }

    val isAr = settings.appLocale == AppLocale.ARABIC
    val layoutDirection = if (isAr) LayoutDirection.Rtl else LayoutDirection.Ltr

    RetroTypeTheme(themeMode = settings.themeMode) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Tactile circular keycap emblem logo
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "R",
                                        fontFamily = CourierPrimeFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Column {
                                    Text(
                                        text = "RetroType",
                                        fontFamily = CourierPrimeFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = if (isAr) "كيبورد الآلة الكاتبة الكلاسيكية" else "Vintage Mechanical Keyboard",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // App locale switch pill (العربية / EN)
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                        .clickable {
                                            viewModel.setAppLocale(
                                                if (isAr) AppLocale.ENGLISH else AppLocale.ARABIC
                                            )
                                        }
                                        .padding(horizontal = 12.dp)
                                        .testTag("app_locale_toggle"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isAr) "EN" else "ع",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    },
                    bottomBar = {
                        if (!useNavRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp
                            ) {
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                                contentDescription = if (isAr) tab.titleAr else tab.titleEn
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = if (isAr) tab.titleAr else tab.titleEn,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(Modifier.height(16.dp))
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                                contentDescription = if (isAr) tab.titleAr else tab.titleEn
                                            )
                                        },
                                        label = { Text(if (isAr) tab.titleAr else tab.titleEn) },
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            when (currentTab) {
                                AppTab.HOME -> {
                                    HomeScreen(
                                        settings = settings,
                                        imeStatus = imeStatus,
                                        playground = playground,
                                        recentEmojis = recentEmojis,
                                        clipboardEntries = clipboardHistory,
                                        learnedWords = learnedWords,
                                        soundEngine = viewModel.soundEngine,
                                        hapticHelper = viewModel.hapticHelper,
                                        onCommitText = viewModel::commitPlaygroundText,
                                        onReplaceCurrentWord = viewModel::replacePlaygroundCurrentWord,
                                        onDeleteBackward = viewModel::deletePlaygroundBackward,
                                        onEnter = { viewModel.commitPlaygroundText("\n") },
                                        onMoveCursor = viewModel::movePlaygroundCursor,
                                        onClearPlayground = viewModel::clearPlayground,
                                        onCopyPlayground = viewModel::copyPlaygroundToClipboard,
                                        onSwitchLanguage = viewModel::cycleLanguage,
                                        onToggleDarkLight = viewModel::toggleDarkLightQuick,
                                        onToggleSound = { viewModel.setKeySoundEnabled(!settings.keySoundEnabled) },
                                        onToggleTypewriterText = viewModel::toggleTypewriterText,
                                        onOpenSettingsTab = { currentTab = AppTab.SETTINGS },
                                        onEmojiRecorded = viewModel::recordEmoji,
                                        onTogglePinClipboard = viewModel::togglePinClipboard,
                                        onDeleteClipboard = viewModel::deleteClipboard,
                                        onClearUnpinnedClipboard = viewModel::clearUnpinnedClipboard,
                                        onRefreshClipboard = viewModel::refreshClipboardFromSystem,
                                        onLearnWord = viewModel::learnWord
                                    )
                                }

                                AppTab.THEME -> {
                                    ThemeStudioScreen(
                                        settings = settings,
                                        onSelectThemeMode = viewModel::setThemeMode,
                                        onSelectAccentStyle = viewModel::setAccentStyle,
                                        onSelectKeycapStyle = viewModel::setKeycapStyle,
                                        onToggleLevers = viewModel::setShowLevers,
                                        onToggleNumberRow = viewModel::setShowNumberRow,
                                        onTogglePopup = viewModel::setShowKeyPopup,
                                        onToggleTypewriterText = viewModel::setTypewriterTextEnabled,
                                        onHeightScaleChange = viewModel::setKeyboardHeightScale
                                    )
                                }

                                AppTab.SETTINGS -> {
                                    SettingsScreen(
                                        settings = settings,
                                        onToggleEnglish = viewModel::setEnglishEnabled,
                                        onToggleArabic = viewModel::setArabicEnabled,
                                        onSetAppLocale = viewModel::setAppLocale,
                                        onToggleSound = viewModel::setKeySoundEnabled,
                                        onToggleBell = viewModel::setCarriageBellEnabled,
                                        onVolumeChange = viewModel::setSoundVolume,
                                        onTestBell = viewModel::testCarriageBell,
                                        onToggleHaptics = viewModel::setHapticEnabled,
                                        onHapticStrengthChange = viewModel::setHapticStrength,
                                        onToggleSuggestions = viewModel::setShowSuggestions,
                                        onTogglePopup = viewModel::setShowKeyPopup,
                                        onToggleTypewriterText = viewModel::setTypewriterTextEnabled,
                                        onToggleAutoCap = viewModel::setAutoCapitalize,
                                        onToggleDoubleSpace = viewModel::setDoubleSpacePeriod,
                                        onSetSpacebarSwipe = viewModel::setSpacebarSwipeAction
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
