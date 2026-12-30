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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.kishan.arghya.data.local.MudraCatalog
import com.kishan.arghya.data.local.RitualRepository
import com.kishan.arghya.data.model.AchamanamType
import com.kishan.arghya.data.model.BodyTouchCue
import com.kishan.arghya.data.model.MudraGroup
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.RitualChecklistItem
import com.kishan.arghya.data.model.RitualDocument
import com.kishan.arghya.data.model.RitualStep
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.IndicLanguage
import com.kishan.arghya.domain.IndicScriptFamily
import com.kishan.arghya.domain.IndicScriptTransliterator
import com.kishan.arghya.domain.LocalAppStrings
import com.kishan.arghya.ui.components.AchamanamSelectorCard
import com.kishan.arghya.ui.components.LanguageChip
import com.kishan.arghya.ui.components.LanguagePickerSheet
import com.kishan.arghya.ui.components.MudraArtwork
import com.kishan.arghya.ui.components.PaperCard
import com.kishan.arghya.ui.components.buildSwaraAnnotatedString
import com.kishan.arghya.ui.components.containsVedicSwara
import com.kishan.arghya.ui.theme.DevanagariSerifFont
import com.kishan.arghya.ui.theme.LocalSwaraPalette
import kotlin.math.roundToInt

/**
 * Reusable step-by-step digital ritual engine powering the 20-step Krishna Yajurveda
 * Pratah Sandhya Vandanam and Sayam Sandhya Vandanam completely offline.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RitualRunnerScreen(
    ritual: RitualDocument,
    mudraCatalog: MudraCatalog,
    profile: UserProfile,
    panchang: PanchangInfo,
    preferredLanguage: IndicLanguage,
    showBilingualSideBySide: Boolean,
    swaraColorCodingEnabled: Boolean,
    practicedMudraIds: Set<String>,
    achamanamType: AchamanamType,
    onAchamanamTypeChange: (AchamanamType) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleBilingual: (Boolean) -> Unit,
    onToggleSwara: (Boolean) -> Unit,
    onOpenMudraGuide: (MudraGroup) -> Unit,
    onToggleMudraPracticed: (String) -> Unit,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current

    val steps = ritual.steps
    if (steps.isEmpty()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = ritual.titleIast.ifBlank { "Loading ritual…" },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        ) { pad ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        return
    }

    var stepIndex by rememberSaveable(ritual.id) { mutableIntStateOf(0) }
    var fontScale by rememberSaveable { mutableFloatStateOf(1.05f) }
    var showFontSlider by rememberSaveable { mutableStateOf(false) }
    var keepScreenOn by rememberSaveable { mutableStateOf(true) }
    var showJumpSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    val checkedIds = remember(ritual.id) { mutableStateMapOf<String, Boolean>() }
    val counterValues = remember(ritual.id) { mutableStateMapOf<String, Int>() }
    val counterTargets = remember(ritual.id) { mutableStateMapOf<String, Int>() }
    val scrollState = rememberScrollState()
    val haptics = LocalHapticFeedback.current

    val view = LocalView.current
    DisposableEffect(view, keepScreenOn) {
        val window = (view.context as? Activity)?.window
        if (keepScreenOn) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    val safeIndex = stepIndex.coerceIn(0, steps.lastIndex)
    val currentStep = steps[safeIndex]
    val progress by animateFloatAsState(
        targetValue = (safeIndex + 1).toFloat() / steps.size.toFloat(),
        animationSpec = tween(260),
        label = "ritual_progress"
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
                        modifier = Modifier.testTag("ritual_back_button")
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
                                ritual.titleIast
                            } else {
                                IndicScriptTransliterator.render(ritual.titleDevanagari, ritual.titleIast, preferredLanguage)
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = preferredLanguage.fontFamily),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${strings.stepOf(safeIndex + 1, steps.size)} · ${currentStep.chipLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = preferredLanguage.fontFamily),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    LanguageChip(
                        selectedLanguage = preferredLanguage,
                        onClick = { showLanguageSheet = true },
                        compact = true
                    )
                    IconButton(
                        onClick = { showFontSlider = !showFontSlider },
                        modifier = Modifier.testTag("ritual_font_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FormatSize,
                            contentDescription = "Adjust font size",
                            tint = if (showFontSlider) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { showJumpSheet = true },
                        modifier = Modifier.testTag("ritual_jump_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.FormatListBulleted,
                            contentDescription = "Jump to step",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Compact utility controls row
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
                        leadingIcon = {
                            Icon(Icons.Outlined.LightMode, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    if (IndicScriptTransliterator.supportsVedicSwaras(preferredLanguage)) {
                        FilterChip(
                            selected = swaraColorCodingEnabled,
                            onClick = { onToggleSwara(!swaraColorCodingEnabled) },
                            label = { Text(strings.swaraColors, style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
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
                    RitualFontScaleRow(
                        fontScale = fontScale,
                        onFontScaleChange = { fontScale = it }
                    )
                }

                // Scrollable step pill navigator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    steps.forEachIndexed { idx, step ->
                        val active = idx == safeIndex
                        FilterChip(
                            selected = active,
                            onClick = { stepIndex = idx },
                            label = {
                                Text(
                                    text = "${step.number}. ${step.chipLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("ritual_step_chip_${step.number}")
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface
                )
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (safeIndex > 0) stepIndex = safeIndex - 1 },
                            enabled = safeIndex > 0,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ritual_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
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
                                .testTag("ritual_next_button")
                        ) {
                            Text(if (safeIndex < steps.lastIndex) strings.nextStep else strings.completeRitual)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (safeIndex < steps.lastIndex) Icons.AutoMirrored.Filled.ArrowForward else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "ritual_step_content"
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 700.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Step Title Header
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

                    // Inline action badges (Face East/West, Offer water, etc.)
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
                        // Main Mantra Block
                        if (step.mantraDevanagari.isNotBlank() || step.mantraIast.isNotBlank()) {
                            val resolvedDev = remember(step.mantraDevanagari, panchang, profile) {
                                RitualRepository.resolvePlaceholders(step.mantraDevanagari, panchang, profile, isIast = false)
                            }
                            val resolvedIast = remember(step.mantraIast, panchang, profile) {
                                RitualRepository.resolvePlaceholders(step.mantraIast, panchang, profile, isIast = true)
                            }
                            RitualMantraBlock(
                                label = strings.mantraLabel,
                                devanagari = resolvedDev,
                                iast = resolvedIast,
                                language = preferredLanguage,
                                showBilingual = showBilingualSideBySide,
                                fontScale = fontScale,
                                swaraColorCodingEnabled = swaraColorCodingEnabled
                            )
                        }

                        // Optional Shloka Block (e.g. 24 Purva Mudras / 8 Uttara Mudras verbatim verses)
                        if (step.shlokaDevanagari.isNotBlank() || step.shlokaIast.isNotBlank()) {
                            RitualMantraBlock(
                                label = strings.shlokaLabel,
                                devanagari = step.shlokaDevanagari,
                                iast = step.shlokaIast,
                                language = preferredLanguage,
                                showBilingual = showBilingualSideBySide,
                                fontScale = fontScale,
                                swaraColorCodingEnabled = false
                            )
                        }

                        // Interactive Body-Touch Cues (24 Keshava names, Karanyasa, Anganyasa)
                        if (step.touchCues.isNotEmpty()) {
                            RitualTouchCuesCard(
                                touchCues = step.touchCues,
                                checkedIds = checkedIds,
                                language = preferredLanguage,
                                showBilingual = showBilingualSideBySide,
                                onOpenLanguageSheet = { showLanguageSheet = true },
                                onToggle = { id ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    checkedIds[id] = !(checkedIds[id] ?: false)
                                }
                            )
                        }
                    }

                    // Interactive Checklist (9 Marjana, 4 Tarpanam, 7 Digdevata, 16 Upacharas)
                    if (step.checklist.isNotEmpty()) {
                        RitualChecklistCard(
                            title = strings.interactiveChecklist,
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

                    // Inline Interactive Mudra Carousel + Full Guide Button
                    if (step.mudraGroup.isNotBlank()) {
                        val group = MudraGroup.fromKey(step.mudraGroup)
                        val groupMudras = if (group == MudraGroup.PURVA) mudraCatalog.purvaMudras else mudraCatalog.uttaraMudras
                        InlineMudraCarouselCard(
                            group = group,
                            mudras = groupMudras,
                            practicedIds = practicedMudraIds,
                            language = preferredLanguage,
                            onOpenLanguageSheet = { showLanguageSheet = true },
                            onTogglePracticed = { id ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleMudraPracticed(id)
                            },
                            onOpenFullGuide = { onOpenMudraGuide(group) }
                        )
                    }

                    // Built-in Haptic Counter (e.g. Gayatri Japa 10/28/108, Narayana Ashtakshari 11)
                    if (step.defaultCounterTarget > 0) {
                        val options = if (step.counterTargetOptions.isNotEmpty()) step.counterTargetOptions else listOf(step.defaultCounterTarget)
                        val target = counterTargets[step.id] ?: step.defaultCounterTarget
                        val count = counterValues[step.id] ?: 0
                        RitualCounterCard(
                            label = step.counterLabel.ifBlank { "Japa Counter" },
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

    if (showJumpSheet) {
        RitualJumpSheet(
            title = ritual.titleIast,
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

@Composable
fun RitualFontScaleRow(
    fontScale: Float,
    onFontScaleChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("A−", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Slider(
            value = fontScale,
            onValueChange = onFontScaleChange,
            valueRange = 0.9f..1.6f,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("ritual_font_slider")
        )
        Text("${(fontScale * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun RitualMantraBlock(
    label: String,
    devanagari: String,
    iast: String,
    language: IndicLanguage,
    showBilingual: Boolean,
    fontScale: Float,
    swaraColorCodingEnabled: Boolean
) {
    val primaryRaw = remember(devanagari, iast, language) {
        IndicScriptTransliterator.render(devanagari, iast, language)
    }
    val swaraPalette = LocalSwaraPalette.current
    val hasSwara = remember(primaryRaw) { containsVedicSwara(primaryRaw) }
    val annotated = remember(primaryRaw, swaraColorCodingEnabled, swaraPalette, hasSwara, language) {
        if (swaraColorCodingEnabled && IndicScriptTransliterator.supportsVedicSwaras(language) && hasSwara) {
            buildSwaraAnnotatedString(primaryRaw, swaraPalette)
        } else {
            AnnotatedString(primaryRaw)
        }
    }
    val dir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val scaledSp = (18.5f * fontScale).sp

    PaperCard(contentPadding = PaddingValues(18.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(10.dp))
        SelectionContainer {
            CompositionLocalProvider(LocalLayoutDirection provides dir) {
                Text(
                    text = annotated,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = language.fontFamily,
                        fontSize = scaledSp,
                        lineHeight = 1.75.em,
                        platformStyle = PlatformTextStyle(includeFontPadding = true)
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        if (showBilingual && language.scriptFamily != IndicScriptFamily.LATIN_IAST && iast.isNotBlank()) {
            val strings = LocalAppStrings.current
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = strings.englishIastLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            SelectionContainer {
                Text(
                    text = iast,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = DevanagariSerifFont,
                        fontSize = (15f * fontScale).sp,
                        lineHeight = 1.6.em
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun RitualTouchCuesCard(
    touchCues: List<BodyTouchCue>,
    checkedIds: Map<String, Boolean>,
    language: IndicLanguage,
    showBilingual: Boolean,
    onOpenLanguageSheet: (() -> Unit)? = null,
    onToggle: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val doneCount = touchCues.count { checkedIds[it.id] == true }
    PaperCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = strings.bodyTouchCuesTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = language.fontFamily),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$doneCount / ${touchCues.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            touchCues.forEach { cue ->
                val done = checkedIds[cue.id] == true
                val renderedName = IndicScriptTransliterator.render(cue.nameDevanagari, cue.nameIast, language)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onToggle(cue.id) },
                    shape = MaterialTheme.shapes.small,
                    color = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f) else MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        1.dp,
                        if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (cue.drawableName.isNotBlank()) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                MudraArtwork(
                                    gestureType = "anjali",
                                    mudraName = cue.nameIast,
                                    drawableName = cue.drawableName,
                                    zoomSubtitle = cue.action,
                                    modifier = Modifier
                                        .widthIn(max = 176.dp)
                                        .fillMaxWidth(0.56f)
                                        .heightIn(min = 170.dp, max = 235.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = if (done) "Done" else "Mark done",
                                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = renderedName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = language.fontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (showBilingual && language.scriptFamily != IndicScriptFamily.LATIN_IAST && cue.nameIast.isNotBlank()) {
                                    Text(
                                        text = cue.nameIast,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = cue.action,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
        if (onOpenLanguageSheet != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.switchScriptHint,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = language.fontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                LanguageChip(
                    selectedLanguage = language,
                    onClick = onOpenLanguageSheet,
                    compact = true
                )
            }
        }
    }
}

@Composable
fun RitualChecklistCard(
    title: String,
    items: List<RitualChecklistItem>,
    checkedIds: Map<String, Boolean>,
    language: IndicLanguage,
    showBilingual: Boolean,
    onToggle: (String) -> Unit
) {
    val doneCount = items.count { checkedIds[it.id] == true }
    PaperCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$doneCount / ${items.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { if (items.isEmpty()) 0f else doneCount.toFloat() / items.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items.forEach { item ->
                val done = checkedIds[item.id] == true
                val renderedTitle = IndicScriptTransliterator.render(item.titleDevanagari, item.titleIast, language)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onToggle(item.id) },
                    shape = MaterialTheme.shapes.small,
                    color = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        1.dp,
                        if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (done) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = if (done) "Completed" else "Mark complete",
                            tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = renderedTitle,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = language.fontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (showBilingual && language.scriptFamily != IndicScriptFamily.LATIN_IAST && item.titleIast.isNotBlank()) {
                                Text(
                                    text = item.titleIast,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (item.detail.isNotBlank()) {
                                Text(
                                    text = item.detail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineMudraCarouselCard(
    group: MudraGroup,
    mudras: List<com.kishan.arghya.data.model.MudraItem>,
    practicedIds: Set<String>,
    language: IndicLanguage,
    onOpenLanguageSheet: () -> Unit,
    onTogglePracticed: (String) -> Unit,
    onOpenFullGuide: () -> Unit
) {
    val strings = LocalAppStrings.current
    PaperCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (group == MudraGroup.PURVA) strings.purvaTabLabel else strings.uttaraTabLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = language.fontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = strings.mudraGuideSubtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = language.fontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(
                onClick = onOpenFullGuide,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("ritual_open_full_mudra_guide")
            ) {
                Text(strings.fullGuide, style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(mudras, key = { it.id }) { mudra ->
                val done = mudra.id in practicedIds
                Surface(
                    modifier = Modifier
                        .width(146.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onTogglePracticed(mudra.id) },
                    shape = MaterialTheme.shapes.medium,
                    color = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MudraArtwork(
                            gestureType = mudra.gestureType,
                            mudraName = "${mudra.number}. ${mudra.nameIast}",
                            drawableName = mudra.drawableName,
                            zoomSubtitle = mudra.meaning,
                            modifier = Modifier
                                .width(110.dp)
                                .heightIn(min = 110.dp, max = 148.dp)
                        )
                        Text(
                            text = "${mudra.number}. ${IndicScriptTransliterator.render(mudra.nameDevanagari, mudra.nameIast, language)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = language.fontFamily),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = mudra.meaning,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = strings.tapPlateToZoom,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = language.fontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            LanguageChip(
                selectedLanguage = language,
                onClick = onOpenLanguageSheet,
                compact = true
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RitualCounterCard(
    label: String,
    count: Int,
    target: Int,
    targetOptions: List<Int>,
    onSelectTarget: (Int) -> Unit,
    onIncrement: () -> Unit,
    onReset: () -> Unit
) {
    val strings = LocalAppStrings.current
    val progress = if (target <= 0) 0f else (count.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    PaperCard(contentPadding = PaddingValues(18.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("ritual_counter_reset")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Reset counter",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (targetOptions.size > 1) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    targetOptions.forEach { opt ->
                        FilterChip(
                            selected = target == opt,
                            onClick = { onSelectTarget(opt) },
                            label = { Text("$opt×") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(164.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, radius = 82.dp),
                        onClick = onIncrement
                    )
                    .testTag("ritual_counter_tap_ring"),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 9.dp,
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.ofTargetTap(target),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (count >= target && target > 0) {
                Text(
                    text = strings.completedShubham,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RitualJumpSheet(
    title: String,
    steps: List<RitualStep>,
    currentIndex: Int,
    onSelectStep: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "${strings.jumpToStep} · $title",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(steps, key = { _, s -> s.id }) { idx, step ->
                    val active = idx == currentIndex
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { onSelectStep(idx) }
                            .testTag("ritual_jump_step_${step.number}"),
                        shape = MaterialTheme.shapes.small,
                        color = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${step.number}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.chipLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = step.titleIast,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
