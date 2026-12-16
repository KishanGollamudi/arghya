package com.kishan.arghya.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kishan.arghya.R
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.domain.DevanagariTransliterator
import com.kishan.arghya.ui.theme.DevanagariSerifFont
import kotlin.math.roundToInt

private enum class ReaderScript { DEVANAGARI, TELUGU, IAST }

@Composable
fun SlokaReaderScreen(
    titleDevanagari: String,
    titleIast: String,
    subtitle: String,
    contentDevanagari: String,
    contentIast: String,
    scriptMode: ScriptMode,
    fontSizeSp: Float,
    isFavorite: Boolean?,
    onToggleFavorite: (() -> Unit)?,
    onSelectScript: (ScriptMode) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val view = LocalView.current
    var keepScreenOn by rememberSaveable { mutableStateOf(true) }
    DisposableEffect(view, keepScreenOn) {
        val window = (view.context as? Activity)?.window
        if (keepScreenOn) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            if (keepScreenOn) window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val scrollState = rememberScrollState()
    var readerScript by remember(scriptMode) {
        mutableStateOf(
            if (scriptMode == ScriptMode.DEVANAGARI) ReaderScript.DEVANAGARI else ReaderScript.IAST
        )
    }
    var fontScale by rememberSaveable { mutableFloatStateOf(1f) }
    var japaExpanded by rememberSaveable { mutableStateOf(false) }
    var japaCount by rememberSaveable { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    val animationTarget: Float = fontScale
    val animatedFontScale: Float by animateFloatAsState(
        targetValue = animationTarget,
        animationSpec = tween(180),
        label = "reader_font_scale"
    )
    val scrollProgress by remember {
        derivedStateOf {
            if (scrollState.maxValue <= 0) 0f
            else (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
        }
    }
    val activeTitle = when (readerScript) {
        ReaderScript.DEVANAGARI -> titleDevanagari
        ReaderScript.TELUGU -> DevanagariTransliterator.devanagariToTelugu(titleDevanagari)
        ReaderScript.IAST -> titleIast
    }
    val activeContent = when (readerScript) {
        ReaderScript.DEVANAGARI -> contentDevanagari
        ReaderScript.TELUGU -> DevanagariTransliterator.devanagariToTelugu(contentDevanagari)
        ReaderScript.IAST -> contentIast
    }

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
                        modifier = Modifier.size(48.dp).testTag("reader_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.reader_back),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = DevanagariSerifFont),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isFavorite != null && onToggleFavorite != null) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(48.dp).testTag("reader_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(R.string.reader_bookmark),
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                LinearProgressIndicator(
                    progress = { scrollProgress },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            SelectionContainer {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                        .padding(bottom = 190.dp)
                ) {
                    Text(
                        text = activeTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = DevanagariSerifFont),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (readerScript == ReaderScript.IAST) titleDevanagari else titleIast,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = activeContent,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = DevanagariSerifFont,
                            fontSize = (fontSizeSp * animatedFontScale).sp,
                            lineHeight = (fontSizeSp * animatedFontScale * 1.75f).sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = true)
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.fillMaxWidth().testTag("reader_content_text")
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .widthIn(max = 680.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JapaCounter(
                    expanded = japaExpanded,
                    count = japaCount,
                    onToggleExpanded = {
                        japaExpanded = !japaExpanded
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onTap = {
                        if (japaCount < 108) {
                            val next = japaCount + 1
                            japaCount = next
                            haptics.performHapticFeedback(
                                if (next == 27 || next == 54 || next == 108) {
                                    HapticFeedbackType.LongPress
                                } else {
                                    HapticFeedbackType.TextHandleMove
                                }
                            )
                        }
                    },
                    onReset = {
                        japaCount = 0
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                )
                ReaderToolbar(
                    readerScript = readerScript,
                    fontScale = fontScale,
                    keepScreenOn = keepScreenOn,
                    onScript = { next ->
                        readerScript = next
                        when (next) {
                            ReaderScript.DEVANAGARI -> onSelectScript(ScriptMode.DEVANAGARI)
                            ReaderScript.IAST -> onSelectScript(ScriptMode.IAST)
                            ReaderScript.TELUGU -> Unit
                        }
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onFontScale = { delta ->
                        fontScale = (fontScale + delta).coerceIn(0.9f, 1.6f)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onToggleKeepScreenOn = {
                        keepScreenOn = !keepScreenOn
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                )
            }
        }
    }
}

@Composable
private fun ReaderToolbar(
    readerScript: ReaderScript,
    fontScale: Float,
    keepScreenOn: Boolean,
    onScript: (ReaderScript) -> Unit,
    onFontScale: (Float) -> Unit,
    onToggleKeepScreenOn: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 4.dp,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    ReaderScript.DEVANAGARI to "देवनागरी",
                    ReaderScript.TELUGU to "తెలుగు",
                    ReaderScript.IAST to "IAST"
                ).forEach { (script, label) ->
                    FilterChip(
                        selected = readerScript == script,
                        onClick = { onScript(script) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = { onFontScale(-0.1f) },
                        modifier = Modifier.testTag("reader_font_decrease")
                    ) { Text("A−", fontWeight = FontWeight.Bold) }
                    Text(
                        text = "${(fontScale * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = { onFontScale(0.1f) },
                        modifier = Modifier.testTag("reader_font_increase")
                    ) { Text("A+", fontWeight = FontWeight.Bold) }
                }
                FilterChip(
                    selected = keepScreenOn,
                    onClick = onToggleKeepScreenOn,
                    label = { Text("Keep screen on", style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("reader_keep_screen_on_toggle")
                )
            }
        }
    }
}

@Composable
private fun JapaCounter(
    expanded: Boolean,
    count: Int,
    onToggleExpanded: () -> Unit,
    onTap: () -> Unit,
    onReset: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 3.dp,
        modifier = Modifier.animateContentSize(animationSpec = spring())
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "108 Japa",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "$count / 108",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onTap, modifier = Modifier.testTag("japa_count_button")) {
                    Text("Tap")
                }
                IconButton(
                    onClick = onToggleExpanded,
                    modifier = Modifier.size(36.dp).testTag("japa_expand_button")
                ) {
                    Icon(
                        if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse japa counter" else "Expand japa counter"
                    )
                }
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = spring()),
                exit = shrinkVertically(animationSpec = tween(180))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { count / 108f },
                        modifier = Modifier.fillMaxWidth().height(4.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tap once for each mantra", style = MaterialTheme.typography.labelSmall)
                        TextButton(onClick = onReset, modifier = Modifier.testTag("japa_reset_button")) {
                            Text("Reset")
                        }
                    }
                }
            }
        }
    }
}
