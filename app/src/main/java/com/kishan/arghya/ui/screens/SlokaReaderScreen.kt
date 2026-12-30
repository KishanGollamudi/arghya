package com.kishan.arghya.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Palette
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.kishan.arghya.R
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.domain.IndicLanguage
import com.kishan.arghya.domain.IndicScriptFamily
import com.kishan.arghya.domain.IndicScriptTransliterator
import com.kishan.arghya.domain.LocalAppLanguage
import com.kishan.arghya.domain.LocalAppStrings
import com.kishan.arghya.ui.components.LanguageChip
import com.kishan.arghya.ui.components.buildSwaraAnnotatedString
import com.kishan.arghya.ui.components.containsVedicSwara
import com.kishan.arghya.ui.theme.LocalSwaraPalette
import kotlin.math.roundToInt

/**
 * Full-screen, distraction-free manuscript Reader view with:
 * - 1.75em line-height Devanagari serif typography so Vedic Swara marks never clip
 * - Optional in-verse Swara color coding (Svarita, Anudatta, Dirgha Svarita)
 * - Inline A- / A+ font size controls persisted across sessions
 * - Devanagari / English IAST toggle with 48dp touch targets & FlowRow wrapping
 * - WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON while reading
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SlokaReaderScreen(
    titleDevanagari: String,
    titleIast: String,
    subtitle: String,
    contentDevanagari: String,
    contentIast: String,
    scriptMode: ScriptMode,
    fontSizeSp: Float,
    swaraColorCodingEnabled: Boolean,
    isFavorite: Boolean?,
    onToggleFavorite: (() -> Unit)?,
    onToggleSwaraColorCoding: (Boolean) -> Unit,
    onSelectScript: (ScriptMode) -> Unit,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onBack: () -> Unit,
    preferredLanguage: IndicLanguage = LocalAppLanguage.current,
    showBilingualSideBySide: Boolean = false,
    onOpenLanguagePicker: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current
    val dir = if (preferredLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Keep screen awake during chanting / reading
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val scrollState = rememberScrollState()
    val scrollProgress by remember {
        derivedStateOf {
            if (scrollState.maxValue <= 0) 0f
            else (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
        }
    }

    val activeTitle = remember(titleDevanagari, titleIast, preferredLanguage) {
        IndicScriptTransliterator.render(titleDevanagari, titleIast, preferredLanguage)
    }
    val activeContent = remember(contentDevanagari, contentIast, preferredLanguage) {
        IndicScriptTransliterator.render(contentDevanagari, contentIast, preferredLanguage)
    }
    val hasSwaraMarks = remember(activeContent) { containsVedicSwara(activeContent) }
    val showSwaraControls = IndicScriptTransliterator.supportsVedicSwaras(preferredLanguage) && hasSwaraMarks
    val swaraPalette = LocalSwaraPalette.current

    val renderedContent = remember(activeContent, showSwaraControls, swaraColorCodingEnabled, swaraPalette) {
        if (showSwaraControls && swaraColorCodingEnabled) {
            buildSwaraAnnotatedString(activeContent, swaraPalette)
        } else {
            AnnotatedString(activeContent)
        }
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
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.reader_back),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = preferredLanguage.fontFamily),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = stringResource(R.string.reader_keep_screen_on),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    if (isFavorite != null && onToggleFavorite != null) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("reader_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(R.string.reader_bookmark),
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Inline Reading Controls Bar (wraps cleanly under large Android system fonts)
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = onDecreaseFont,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reader_font_decrease")
                            ) {
                                Text(
                                    text = "A−",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${fontSizeSp.roundToInt()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = onIncreaseFont,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reader_font_increase")
                            ) {
                                Text(
                                    text = "A+",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (showSwaraControls) {
                        FilterChip(
                            selected = swaraColorCodingEnabled,
                            onClick = { onToggleSwaraColorCoding(!swaraColorCodingEnabled) },
                            label = {
                                Text(
                                    text = strings.swaraColors,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = preferredLanguage.fontFamily)
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Palette,
                                    contentDescription = strings.swaraColors,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = swaraColorCodingEnabled,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reader_swara_toggle")
                        )
                    }

                    if (onOpenLanguagePicker != null) {
                        LanguageChip(
                            selectedLanguage = preferredLanguage,
                            onClick = onOpenLanguagePicker,
                            compact = false
                        )
                    }
                }

                AnimatedVisibility(visible = showSwaraControls && swaraColorCodingEnabled) {
                    val legend = remember(swaraPalette, strings) {
                        buildAnnotatedString {
                            pushStyle(SpanStyle(color = swaraPalette.anudatta, fontWeight = FontWeight.SemiBold))
                            append(strings.swaraAnudatta)
                            pop()
                            append("  ·  ")
                            pushStyle(SpanStyle(color = swaraPalette.svarita, fontWeight = FontWeight.SemiBold))
                            append(strings.swaraSvarita)
                            pop()
                            append("  ·  ")
                            pushStyle(SpanStyle(color = swaraPalette.dirghaSvarita, fontWeight = FontWeight.SemiBold))
                            append(strings.swaraDirgha)
                            pop()
                        }
                    }
                    Text(
                        text = legend,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = preferredLanguage.fontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 8.dp)
                            .testTag("reader_swara_legend")
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                LinearProgressIndicator(
                    progress = { scrollProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface
                )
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
            SelectionContainer {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                ) {
                    Text(
                        text = activeTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = preferredLanguage.fontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (showBilingualSideBySide && preferredLanguage.scriptFamily != IndicScriptFamily.LATIN_IAST && titleIast.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = titleIast,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(22.dp))

                    // Generous 1.75em line-height serif typography so Vedic Swara marks (॒ ॑ ᳚) never clip
                    CompositionLocalProvider(LocalLayoutDirection provides dir) {
                        Text(
                            text = renderedContent,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = preferredLanguage.fontFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = 1.75.em,
                                platformStyle = PlatformTextStyle(includeFontPadding = true)
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reader_content_text")
                        )
                    }

                    if (showBilingualSideBySide && preferredLanguage.scriptFamily != IndicScriptFamily.LATIN_IAST && contentIast.isNotBlank()) {
                        Spacer(modifier = Modifier.height(22.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = strings.englishIastLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = contentIast,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = (fontSizeSp * 0.85f).sp,
                                lineHeight = 1.65.em
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }
}
