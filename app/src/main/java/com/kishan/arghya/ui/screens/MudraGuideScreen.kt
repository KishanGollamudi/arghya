package com.kishan.arghya.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.kishan.arghya.data.local.MudraCatalog
import com.kishan.arghya.data.model.MudraGroup
import com.kishan.arghya.data.model.MudraItem
import com.kishan.arghya.domain.IndicLanguage
import com.kishan.arghya.domain.IndicScriptFamily
import com.kishan.arghya.domain.IndicScriptTransliterator
import com.kishan.arghya.domain.LocalAppStrings
import com.kishan.arghya.ui.components.LanguageChip
import com.kishan.arghya.ui.components.LanguagePickerSheet
import com.kishan.arghya.ui.components.MudraArtwork
import com.kishan.arghya.ui.components.PaperCard
import com.kishan.arghya.ui.theme.DevanagariSerifFont

/**
 * Interactive offline visual guide to all 24 Purva Mudras (pre-Japa) and
 * 8 Uttara Mudras (post-Japa) with verbatim shlokas, monoline Compose Canvas
 * artwork, step-by-step finger placement, symbolism, List/Deck toggle, and
 * persisted practice tracker.
 */
@Composable
fun MudraGuideScreen(
    catalog: MudraCatalog,
    initialGroup: MudraGroup,
    practicedIds: Set<String>,
    preferredLanguage: IndicLanguage,
    showBilingualSideBySide: Boolean,
    onSelectLanguage: (String) -> Unit,
    onToggleBilingual: (Boolean) -> Unit,
    onTogglePracticed: (String) -> Unit,
    onResetGroupProgress: (MudraGroup) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current

    var selectedGroup by rememberSaveable { mutableStateOf(initialGroup) }
    var deckMode by rememberSaveable { mutableStateOf(false) }
    var keepScreenOn by rememberSaveable { mutableStateOf(true) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    val view = LocalView.current
    DisposableEffect(view, keepScreenOn) {
        val window = (view.context as? Activity)?.window
        if (keepScreenOn) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    val activeMudras = if (selectedGroup == MudraGroup.PURVA) catalog.purvaMudras else catalog.uttaraMudras
    val practicedCount = remember(activeMudras, practicedIds) {
        activeMudras.count { it.id in practicedIds }
    }
    val progressFraction = if (activeMudras.isEmpty()) 0f else practicedCount.toFloat() / activeMudras.size.toFloat()
    val shlokaDev = if (selectedGroup == MudraGroup.PURVA) catalog.purvaShlokaDevanagari else catalog.uttaraShlokaDevanagari
    val shlokaIast = if (selectedGroup == MudraGroup.PURVA) catalog.purvaShlokaIast else catalog.uttaraShlokaIast

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("mudra_guide_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.mudraGuideTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = preferredLanguage.fontFamily),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.mudraGuideSubtitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = preferredLanguage.fontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    LanguageChip(
                        selectedLanguage = preferredLanguage,
                        onClick = { showLanguageSheet = true },
                        compact = true
                    )
                    IconButton(
                        onClick = { keepScreenOn = !keepScreenOn },
                        modifier = Modifier.testTag("mudra_keep_screen_on")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LightMode,
                            contentDescription = "Toggle keep screen on",
                            tint = if (keepScreenOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { deckMode = !deckMode },
                        modifier = Modifier.testTag("mudra_view_mode_toggle")
                    ) {
                        Icon(
                            imageVector = if (deckMode) Icons.AutoMirrored.Outlined.ViewList else Icons.Outlined.ViewCarousel,
                            contentDescription = if (deckMode) "Switch to list view" else "Switch to swipe deck",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                TabRow(
                    selectedTabIndex = if (selectedGroup == MudraGroup.PURVA) 0 else 1,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(
                                positions[if (selectedGroup == MudraGroup.PURVA) 0 else 1]
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                ) {
                    Tab(
                        selected = selectedGroup == MudraGroup.PURVA,
                        onClick = { selectedGroup = MudraGroup.PURVA },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mudra_tab_purva"),
                        text = {
                            Text(
                                text = strings.purvaTabLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = preferredLanguage.fontFamily)
                            )
                        }
                    )
                    Tab(
                        selected = selectedGroup == MudraGroup.UTTARA,
                        onClick = { selectedGroup = MudraGroup.UTTARA },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mudra_tab_uttara"),
                        text = {
                            Text(
                                text = strings.uttaraTabLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = preferredLanguage.fontFamily)
                            )
                        }
                    )
                }

                // Practice tracker progress strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.practicedCount(practicedCount, activeMudras.size),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = preferredLanguage.fontFamily),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    )
                    if (practicedCount > 0) {
                        TextButton(
                            onClick = { onResetGroupProgress(selectedGroup) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("mudra_reset_progress")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = strings.reset,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.reset, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (deckMode && activeMudras.isNotEmpty()) {
                val pagerState = rememberPagerState(
                    initialPage = 0,
                    pageCount = { activeMudras.size }
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.mudraOf(pagerState.currentPage + 1, activeMudras.size),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = preferredLanguage.fontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        pageSpacing = 12.dp,
                        modifier = Modifier.weight(1f)
                    ) { page ->
                        val mudra = activeMudras[page]
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            MudraDetailCard(
                                mudra = mudra,
                                isPracticed = mudra.id in practicedIds,
                                preferredLanguage = preferredLanguage,
                                showBilingual = showBilingualSideBySide,
                                expandedArtwork = true,
                                onTogglePracticed = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTogglePracticed(mudra.id)
                                }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (shlokaDev.isNotBlank()) {
                        item(key = "shloka_${selectedGroup.key}") {
                            MudraShlokaCard(
                                title = if (selectedGroup == MudraGroup.PURVA) strings.purvaShlokaTitle else strings.uttaraShlokaTitle,
                                shlokaDevanagari = shlokaDev,
                                shlokaIast = shlokaIast,
                                language = preferredLanguage,
                                showBilingual = showBilingualSideBySide
                            )
                        }
                    }
                    items(activeMudras, key = { it.id }) { mudra ->
                        MudraDetailCard(
                            mudra = mudra,
                            isPracticed = mudra.id in practicedIds,
                            preferredLanguage = preferredLanguage,
                            showBilingual = showBilingualSideBySide,
                            expandedArtwork = false,
                            onTogglePracticed = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePracticed(mudra.id)
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }
    }

    if (showLanguageSheet) {
        LanguagePickerSheet(
            selectedLanguage = preferredLanguage,
            showBilingualSideBySide = showBilingualSideBySide,
            onSelectLanguage = onSelectLanguage,
            onToggleBilingual = onToggleBilingual,
            onDismiss = { showLanguageSheet = false }
        )
    }
}

@Composable
private fun MudraShlokaCard(
    title: String,
    shlokaDevanagari: String,
    shlokaIast: String,
    language: IndicLanguage,
    showBilingual: Boolean
) {
    val renderedPrimary = remember(shlokaDevanagari, shlokaIast, language) {
        IndicScriptTransliterator.render(shlokaDevanagari, shlokaIast, language)
    }
    val dir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    PaperCard(contentPadding = PaddingValues(16.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        CompositionLocalProvider(LocalLayoutDirection provides dir) {
            Text(
                text = renderedPrimary,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = language.fontFamily,
                    fontSize = 16.sp,
                    lineHeight = 1.75.em,
                    platformStyle = PlatformTextStyle(includeFontPadding = true)
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (showBilingual && language.scriptFamily != IndicScriptFamily.LATIN_IAST && shlokaIast.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = shlokaIast,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = DevanagariSerifFont,
                    lineHeight = 1.6.em
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MudraDetailCard(
    mudra: MudraItem,
    isPracticed: Boolean,
    preferredLanguage: IndicLanguage,
    showBilingual: Boolean,
    expandedArtwork: Boolean,
    onTogglePracticed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val renderedName = remember(mudra, preferredLanguage) {
        IndicScriptTransliterator.render(mudra.nameDevanagari, mudra.nameIast, preferredLanguage)
    }
    val renderedPhrase = remember(mudra, preferredLanguage) {
        IndicScriptTransliterator.render(mudra.mantraPhraseDevanagari, mudra.mantraPhraseIast, preferredLanguage)
    }
    val dir = if (preferredLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mudra_card_${mudra.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isPracticed) 1.5.dp else 1.dp,
            color = if (isPracticed) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (expandedArtwork) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    MudraArtwork(
                        gestureType = mudra.gestureType,
                        mudraName = "${mudra.number}. ${mudra.nameIast}",
                        drawableName = mudra.drawableName,
                        zoomSubtitle = mudra.meaning,
                        modifier = Modifier
                            .widthIn(max = 220.dp)
                            .fillMaxWidth(0.72f)
                            .heightIn(min = 200.dp, max = 300.dp)
                    )
                }
            } else if (mudra.drawableName.isNotBlank()) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    MudraArtwork(
                        gestureType = mudra.gestureType,
                        mudraName = "${mudra.number}. ${mudra.nameIast}",
                        drawableName = mudra.drawableName,
                        zoomSubtitle = mudra.meaning,
                        modifier = Modifier
                            .widthIn(max = 176.dp)
                            .fillMaxWidth(0.56f)
                            .heightIn(min = 180.dp, max = 250.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!expandedArtwork && mudra.drawableName.isBlank()) {
                    MudraArtwork(
                        gestureType = mudra.gestureType,
                        mudraName = "${mudra.number}. ${mudra.nameIast}",
                        drawableName = mudra.drawableName,
                        zoomSubtitle = mudra.meaning,
                        modifier = Modifier.size(96.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${mudra.number}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides dir) {
                            Text(
                                text = renderedName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = preferredLanguage.fontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        IconButton(
                            onClick = onTogglePracticed,
                            modifier = Modifier.testTag("mudra_check_${mudra.id}")
                        ) {
                            Icon(
                                imageVector = if (isPracticed) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = if (isPracticed) "Marked practiced" else "Mark practiced",
                                tint = if (isPracticed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (showBilingual && preferredLanguage.scriptFamily != IndicScriptFamily.LATIN_IAST) {
                        Text(
                            text = mudra.nameIast,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = mudra.meaning,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (renderedPhrase.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)
                        ) {
                            Text(
                                text = "${strings.shlokaLabel}: $renderedPhrase" + if (showBilingual && preferredLanguage.scriptFamily != IndicScriptFamily.LATIN_IAST) " (${mudra.mantraPhraseIast})" else "",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = preferredLanguage.fontFamily),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.handFingerPlacement,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = preferredLanguage.fontFamily),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                mudra.placementInstructions.forEachIndexed { idx, line ->
                    Text(
                        text = "${idx + 1}. $line",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 1.45.em),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (mudra.symbolism.isNotBlank()) {
                Text(
                    text = "${strings.symbolismLabel}: ${mudra.symbolism}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
