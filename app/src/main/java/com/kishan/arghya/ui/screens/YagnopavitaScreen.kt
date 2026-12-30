package com.kishan.arghya.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.kishan.arghya.data.local.RitualRepository
import com.kishan.arghya.data.model.AchamanamType
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.RitualDocument
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.IndicLanguage
import com.kishan.arghya.domain.IndicScriptFamily
import com.kishan.arghya.domain.IndicScriptTransliterator
import com.kishan.arghya.domain.LocalAppStrings
import com.kishan.arghya.ui.components.AchamanamSelectorCard
import com.kishan.arghya.ui.components.LanguageChip
import com.kishan.arghya.ui.components.LanguagePickerSheet
import com.kishan.arghya.ui.components.PaperCard
import com.kishan.arghya.ui.theme.DevanagariSerifFont

/**
 * Upgraded 12-step Yagnopavita Dharana Vidhi backed by ritual_yagnopavita.json:
 * - Tab 1: Guided Ritual (12 steps, 16-item Shodashopachara checklist, Brahmachari 1-thread
 *   vs Grihastha 2+1-thread toggle, personalized Sankalpa, Gayatri Japa counter)
 * - Tab 2: Significance & Story (Yagnopavita meaning, Brahmin & King story, Upakarma)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YagnopavitaScreen(
    ritual: RitualDocument,
    profile: UserProfile,
    panchang: PanchangInfo,
    preferredLanguage: IndicLanguage,
    showBilingualSideBySide: Boolean,
    swaraColorCodingEnabled: Boolean,
    threadMode: String,
    achamanamType: AchamanamType,
    onAchamanamTypeChange: (AchamanamType) -> Unit,
    onThreadModeChange: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleBilingual: (Boolean) -> Unit,
    onToggleSwara: (Boolean) -> Unit,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current

    val steps = ritual.steps
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var fontScale by rememberSaveable { mutableFloatStateOf(1.05f) }
    var showFontSlider by rememberSaveable { mutableStateOf(false) }
    var keepScreenOn by rememberSaveable { mutableStateOf(true) }
    var showJumpSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    val checkedIds = remember { mutableStateMapOf<String, Boolean>() }
    val counterValues = remember { mutableStateMapOf<String, Int>() }
    val counterTargets = remember { mutableStateMapOf<String, Int>() }
    val scrollState = rememberScrollState()
    val haptics = LocalHapticFeedback.current

    val view = LocalView.current
    DisposableEffect(view, keepScreenOn) {
        val window = (view.context as? Activity)?.window
        if (keepScreenOn) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    val safeIndex = if (steps.isEmpty()) 0 else stepIndex.coerceIn(0, steps.lastIndex)
    val progress by animateFloatAsState(
        targetValue = if (steps.isEmpty()) 0f else (safeIndex + 1).toFloat() / steps.size.toFloat(),
        animationSpec = tween(240),
        label = "yagnopavita_progress"
    )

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
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("yagnopavita_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (preferredLanguage.scriptFamily == IndicScriptFamily.LATIN_IAST) {
                                ritual.titleIast.ifBlank { "Yajñopavīta Dhāraṇam" }
                            } else {
                                IndicScriptTransliterator.render(
                                    ritual.titleDevanagari.ifBlank { "यज्ञोपवीत धारणम्" },
                                    ritual.titleIast,
                                    preferredLanguage
                                )
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = preferredLanguage.fontFamily),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (selectedTab == 0 && steps.isNotEmpty()) {
                            Text(
                                text = "${strings.stepOf(safeIndex + 1, steps.size)} · ${steps[safeIndex].chipLabel}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = preferredLanguage.fontFamily),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = strings.significanceStory,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = preferredLanguage.fontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    LanguageChip(
                        selectedLanguage = preferredLanguage,
                        onClick = { showLanguageSheet = true },
                        compact = true
                    )
                    IconButton(onClick = { showFontSlider = !showFontSlider }) {
                        Icon(
                            imageVector = Icons.Outlined.FormatSize,
                            contentDescription = "Adjust font size",
                            tint = if (showFontSlider) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selectedTab == 0 && steps.isNotEmpty()) {
                        IconButton(
                            onClick = { showJumpSheet = true },
                            modifier = Modifier.testTag("yagnopavita_jump_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.FormatListBulleted,
                                contentDescription = "Jump to step",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("yagnopavita_tab_ritual"),
                        text = { Text("${strings.guidedRitual} (${steps.size})", maxLines = 1) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("yagnopavita_tab_significance"),
                        text = { Text(strings.significanceStory, maxLines = 1) }
                    )
                }

                if (selectedTab == 0 && steps.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = keepScreenOn,
                            onClick = { keepScreenOn = !keepScreenOn },
                            label = { Text(strings.screenOn, style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = { Icon(Icons.Outlined.LightMode, null, Modifier.size(16.dp)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        if (IndicScriptTransliterator.supportsVedicSwaras(preferredLanguage)) {
                            FilterChip(
                                selected = swaraColorCodingEnabled,
                                onClick = { onToggleSwara(!swaraColorCodingEnabled) },
                                label = { Text(strings.swaraColors, style = MaterialTheme.typography.labelSmall) },
                                leadingIcon = { Icon(Icons.Outlined.Palette, null, Modifier.size(16.dp)) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                        FilterChip(
                            selected = showBilingualSideBySide,
                            onClick = { onToggleBilingual(!showBilingualSideBySide) },
                            label = { Text(strings.plusIast, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                    AnimatedVisibility(visible = showFontSlider) {
                        RitualFontScaleRow(fontScale = fontScale, onFontScaleChange = { fontScale = it })
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface
                    )
                } else {
                    AnimatedVisibility(visible = showFontSlider) {
                        RitualFontScaleRow(fontScale = fontScale, onFontScaleChange = { fontScale = it })
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }
            }
        },
        bottomBar = {
            if (selectedTab == 0 && steps.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { if (safeIndex > 0) stepIndex = safeIndex - 1 },
                                enabled = safeIndex > 0,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("yagnopavita_prev_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.previous)
                            }
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (safeIndex < steps.lastIndex) stepIndex = safeIndex + 1 else onComplete()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .heightIn(min = 48.dp)
                                    .testTag("yagnopavita_next_button")
                            ) {
                                Text(if (safeIndex < steps.lastIndex) strings.nextStep else strings.complete)
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    if (safeIndex < steps.lastIndex) Icons.AutoMirrored.Filled.ArrowForward else Icons.Filled.CheckCircle,
                                    null,
                                    Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(if (selectedTab == 1) Modifier.navigationBarsPadding() else Modifier),
            contentAlignment = Alignment.TopCenter
        ) {
            if (selectedTab == 1) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ritual.significance, key = { it.id }) { section ->
                        val title = IndicScriptTransliterator.render(
                            section.titleDevanagari,
                            section.titleIast,
                            preferredLanguage
                        )
                        val body = if (preferredLanguage.scriptFamily == IndicScriptFamily.LATIN_IAST || section.bodyDevanagari.isBlank()) {
                            section.bodyIast
                        } else {
                            IndicScriptTransliterator.render(section.bodyDevanagari, section.bodyIast, preferredLanguage)
                        }
                        val dir = if (preferredLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                        PaperCard(contentPadding = PaddingValues(18.dp)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = preferredLanguage.fontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (showBilingualSideBySide && preferredLanguage.scriptFamily != IndicScriptFamily.LATIN_IAST && section.titleIast.isNotBlank()) {
                                Text(
                                    text = section.titleIast,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides dir) {
                                Text(
                                    text = body,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = preferredLanguage.fontFamily,
                                        fontSize = (15.5f * fontScale).sp,
                                        lineHeight = 1.65.em,
                                        platformStyle = PlatformTextStyle(includeFontPadding = true)
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (showBilingualSideBySide && section.bodyDevanagari.isNotBlank() && preferredLanguage.scriptFamily != IndicScriptFamily.LATIN_IAST) {
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = section.bodyIast,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = DevanagariSerifFont,
                                        lineHeight = 1.55.em
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            } else if (steps.isNotEmpty()) {
                val currentStep = steps[safeIndex]
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "yagnopavita_step"
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 700.dp)
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = IndicScriptTransliterator.render(step.titleDevanagari, step.titleIast, preferredLanguage),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = preferredLanguage.fontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (showBilingualSideBySide && preferredLanguage.scriptFamily != IndicScriptFamily.LATIN_IAST) {
                                Text(
                                    text = step.titleIast,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (step.actionBadges.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                step.actionBadges.forEach { badge ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Brahmachari (1 thread) vs Grihastha (2+1 threads) toggle
                        if (step.hasThreadModeToggle) {
                            PaperCard(contentPadding = PaddingValues(14.dp)) {
                                Text(
                                    text = strings.sacredThreadMode,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = preferredLanguage.fontFamily),
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = threadMode == "brahmachari",
                                        onClick = { onThreadModeChange("brahmachari") },
                                        label = { Text(strings.brahmachariMode) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("yagnopavita_mode_brahmachari")
                                    )
                                    FilterChip(
                                        selected = threadMode != "brahmachari",
                                        onClick = { onThreadModeChange("grihastha") },
                                        label = { Text(strings.grihasthaMode) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("yagnopavita_mode_grihastha")
                                    )
                                }
                            }
                        }

                        if (step.instruction.isNotBlank()) {
                            Text(
                                text = step.instruction,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 1.5.em),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val isAchamanamStep = step.id.endsWith("_achamanam") && !step.id.contains("mantrachamanam")

                        if (isAchamanamStep) {
                            AchamanamSelectorCard(
                                selectedType = achamanamType,
                                onSelectType = { type ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAchamanamTypeChange(type)
                                },
                                checkedIds = checkedIds,
                                onToggleCue = { id ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    checkedIds[id] = !(checkedIds[id] ?: false)
                                },
                                language = preferredLanguage,
                                showBilingual = showBilingualSideBySide,
                                fontScale = fontScale,
                                swaraColorCodingEnabled = swaraColorCodingEnabled,
                                onOpenLanguageSheet = { showLanguageSheet = true }
                            )
                        } else {
                            val activeDevRaw = if (step.hasThreadModeToggle && threadMode == "brahmachari" && step.alternateBrahmachariDevanagari.isNotBlank()) {
                                step.alternateBrahmachariDevanagari
                            } else {
                                step.mantraDevanagari
                            }
                            val activeIastRaw = if (step.hasThreadModeToggle && threadMode == "brahmachari" && step.alternateBrahmachariIast.isNotBlank()) {
                                step.alternateBrahmachariIast
                            } else {
                                step.mantraIast
                            }

                            if (activeDevRaw.isNotBlank() || activeIastRaw.isNotBlank()) {
                                val resolvedDev = remember(activeDevRaw, panchang, profile) {
                                    RitualRepository.resolvePlaceholders(activeDevRaw, panchang, profile, isIast = false)
                                }
                                val resolvedIast = remember(activeIastRaw, panchang, profile) {
                                    RitualRepository.resolvePlaceholders(activeIastRaw, panchang, profile, isIast = true)
                                }
                                RitualMantraBlock(
                                    label = if (step.hasThreadModeToggle && threadMode == "brahmachari") "${strings.mantraLabel} · ${strings.brahmachariMode}" else strings.mantraLabel,
                                    devanagari = resolvedDev,
                                    iast = resolvedIast,
                                    language = preferredLanguage,
                                    showBilingual = showBilingualSideBySide,
                                    fontScale = fontScale,
                                    swaraColorCodingEnabled = swaraColorCodingEnabled
                                )
                            }

                            if (step.touchCues.isNotEmpty()) {
                                RitualTouchCuesCard(
                                    touchCues = step.touchCues,
                                    checkedIds = checkedIds,
                                    language = preferredLanguage,
                                    showBilingual = showBilingualSideBySide,
                                    onToggle = { id ->
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        checkedIds[id] = !(checkedIds[id] ?: false)
                                    }
                                )
                            }
                        }

                        if (step.checklist.isNotEmpty()) {
                            RitualChecklistCard(
                                title = if (step.checklist.size >= 16) strings.upacharasTitle else strings.interactiveChecklist,
                                items = step.checklist,
                                checkedIds = checkedIds,
                                language = preferredLanguage,
                                showBilingual = showBilingualSideBySide,
                                onToggle = { id ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    checkedIds[id] = !(checkedIds[id] ?: false)
                                }
                            )
                        }

                        if (step.defaultCounterTarget > 0) {
                            val options = if (step.counterTargetOptions.isNotEmpty()) step.counterTargetOptions else listOf(step.defaultCounterTarget)
                            val target = counterTargets[step.id] ?: step.defaultCounterTarget
                            val count = counterValues[step.id] ?: 0
                            RitualCounterCard(
                                label = step.counterLabel.ifBlank { strings.japaCounterTitle },
                                count = count,
                                target = target,
                                targetOptions = options,
                                onSelectTarget = { newTarget ->
                                    counterTargets[step.id] = newTarget
                                    if (count > newTarget) counterValues[step.id] = newTarget
                                },
                                onIncrement = {
                                    val next = (count + 1).coerceAtMost(target)
                                    counterValues[step.id] = next
                                    if (next == target) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    else haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                },
                                onReset = { counterValues[step.id] = 0 }
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    if (showJumpSheet) {
        RitualJumpSheet(
            title = ritual.titleIast.ifBlank { "Yajñopavīta Dhāraṇam" },
            steps = steps,
            currentIndex = safeIndex,
            onSelectStep = { idx ->
                stepIndex = idx
                showJumpSheet = false
            },
            onDismiss = { showJumpSheet = false }
        )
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
