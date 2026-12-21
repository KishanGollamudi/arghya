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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.kishan.arghya.R
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.ui.components.ScriptTogglePill
import com.kishan.arghya.ui.components.buildSwaraAnnotatedString
import com.kishan.arghya.ui.components.containsVedicSwara
import com.kishan.arghya.ui.theme.DevanagariSerifFont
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
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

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

    val activeTitle = if (scriptMode == ScriptMode.DEVANAGARI) titleDevanagari else titleIast
    val activeContent = if (scriptMode == ScriptMode.DEVANAGARI) contentDevanagari else contentIast
    val hasSwaraMarks = remember(contentDevanagari) { containsVedicSwara(contentDevanagari) }
    val showSwaraControls = scriptMode == ScriptMode.DEVANAGARI && hasSwaraMarks
    val swaraPalette = LocalSwaraPalette.current

    val renderedContent = remember(activeContent, scriptMode, swaraColorCodingEnabled, swaraPalette) {
        if (scriptMode == ScriptMode.DEVANAGARI && swaraColorCodingEnabled && hasSwaraMarks) {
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
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = DevanagariSerifFont),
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
                                    text = stringResource(R.string.reader_swara_colors),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Palette,
                                    contentDescription = "Toggle Vedic Swara color coding",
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

                    ScriptTogglePill(
                        scriptMode = scriptMode,
                        onSelect = onSelectScript
                    )
                }

                AnimatedVisibility(visible = showSwaraControls && swaraColorCodingEnabled) {
                    val legend = remember(swaraPalette) {
                        buildAnnotatedString {
                            pushStyle(SpanStyle(color = swaraPalette.anudatta, fontWeight = FontWeight.SemiBold))
                            append("अ॒ Anudātta")
                            pop()
                            append("  ·  ")
                            pushStyle(SpanStyle(color = swaraPalette.svarita, fontWeight = FontWeight.SemiBold))
                            append("अ॑ Svarita")
                            pop()
                            append("  ·  ")
                            pushStyle(SpanStyle(color = swaraPalette.dirghaSvarita, fontWeight = FontWeight.SemiBold))
                            append("अ᳚ Dīrgha")
                            pop()
                        }
                    }
                    Text(
                        text = legend,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = DevanagariSerifFont),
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
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = DevanagariSerifFont),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (scriptMode == ScriptMode.DEVANAGARI) titleIast else titleDevanagari,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(22.dp))

                    // Generous 1.75em line-height Devanagari serif typography so Vedic Swara marks (॒ ॑ ᳚) never clip
                    Text(
                        text = renderedContent,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = DevanagariSerifFont,
                            fontSize = fontSizeSp.sp,
                            lineHeight = 1.75.em,
                            platformStyle = PlatformTextStyle(includeFontPadding = true)
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reader_content_text")
                    )

                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }
}
