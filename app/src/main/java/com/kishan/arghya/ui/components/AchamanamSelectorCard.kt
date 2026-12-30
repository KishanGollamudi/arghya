package com.kishan.arghya.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.kishan.arghya.data.local.AchamanamCatalog
import com.kishan.arghya.data.model.AchamanamType
import com.kishan.arghya.domain.IndicLanguage
import com.kishan.arghya.domain.IndicScriptFamily
import com.kishan.arghya.domain.IndicScriptTransliterator
import com.kishan.arghya.domain.LocalAppStrings
import com.kishan.arghya.ui.theme.DevanagariSerifFont
import com.kishan.arghya.ui.theme.LocalSwaraPalette

/**
 * Reusable Āchamanam card with a subtle 3-chip selector (Purāṇa · Smṛti · Śrauta),
 * optional 24-name vs 12-name (Acyuta/Ananta/Govinda) toggle inside Purāṇa,
 * Swara-color-coded Vedic Śrauta mantras, interactive touch cues, and instant
 * app-wide 22+1 Indic language switching.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AchamanamSelectorCard(
    selectedType: AchamanamType,
    onSelectType: (AchamanamType) -> Unit,
    checkedIds: Map<String, Boolean>,
    onToggleCue: (String) -> Unit,
    language: IndicLanguage,
    showBilingual: Boolean,
    fontScale: Float,
    swaraColorCodingEnabled: Boolean,
    onOpenLanguageSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var puranaTwelveName by rememberSaveable { mutableStateOf(false) }

    val sequence = remember(selectedType, puranaTwelveName) {
        AchamanamCatalog.sequenceFor(selectedType, puranaTwelveNameVariant = puranaTwelveName)
    }

    val renderedTitle = remember(sequence, language) {
        IndicScriptTransliterator.render(sequence.titleDevanagari, sequence.titleIast, language)
    }
    val renderedMantra = remember(sequence, language) {
        IndicScriptTransliterator.render(sequence.mantraDevanagari, sequence.mantraIast, language)
    }
    val swaraPalette = LocalSwaraPalette.current
    val hasSwara = remember(renderedMantra) { containsVedicSwara(renderedMantra) }
    val annotatedMantra = remember(renderedMantra, swaraColorCodingEnabled, swaraPalette, hasSwara, language) {
        if (swaraColorCodingEnabled && IndicScriptTransliterator.supportsVedicSwaras(language) && hasSwara) {
            buildSwaraAnnotatedString(renderedMantra, swaraPalette)
        } else {
            AnnotatedString(renderedMantra)
        }
    }
    val dir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val doneCount = sequence.touchCues.count { checkedIds[it.id] == true }

    PaperCard(
        modifier = modifier.testTag("achamanam_selector_card"),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = strings.achamanamTradition,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = language.fontFamily),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            // Subtle 3-chip selector: Purāṇa · Smṛti · Śrauta
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AchamanamType.entries.forEach { type ->
                    val selected = type == selectedType
                    val chipText = when (type) {
                        AchamanamType.PURANA -> strings.achamanamPurana
                        AchamanamType.SMRITI -> strings.achamanamSmriti
                        AchamanamType.SRAUTA -> strings.achamanamSrauta
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectType(type) },
                        label = {
                            Text(
                                text = chipText,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = language.fontFamily,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("achamanam_chip_${type.key}")
                    )
                }
            }

            // Optional 24 vs 12 regional toggle for Purāṇācamanam
            if (selectedType == AchamanamType.PURANA) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = !puranaTwelveName,
                        onClick = { puranaTwelveName = false },
                        label = {
                            Text(
                                text = strings.purana24Label,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = language.fontFamily)
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("achamanam_purana_24")
                    )
                    FilterChip(
                        selected = puranaTwelveName,
                        onClick = { puranaTwelveName = true },
                        label = {
                            Text(
                                text = strings.purana12Label,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = language.fontFamily)
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("achamanam_purana_12")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = renderedTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = language.fontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (showBilingual && language.scriptFamily != IndicScriptFamily.LATIN_IAST) {
                    Text(
                        text = sequence.titleIast,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = sequence.instruction,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 1.45.em),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Action instruction badges
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                sequence.actionBadges.forEach { badge ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Mantra card with Swara color coding on Vedic Srauta mantras
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (sequence.hasSwaraMarks && swaraColorCodingEnabled && IndicScriptTransliterator.supportsVedicSwaras(language)) {
                        Text(
                            text = strings.swaraColorsActiveLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = language.fontFamily),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    SelectionContainer {
                        CompositionLocalProvider(LocalLayoutDirection provides dir) {
                            Text(
                                text = annotatedMantra,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = language.fontFamily,
                                    fontSize = (17f * fontScale).sp,
                                    lineHeight = 1.75.em,
                                    platformStyle = PlatformTextStyle(includeFontPadding = true)
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    if (showBilingual && language.scriptFamily != IndicScriptFamily.LATIN_IAST) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Text(
                            text = sequence.mantraIast,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = DevanagariSerifFont,
                                lineHeight = 1.55.em
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Step-by-step interactive finger & body-touch cues
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.touchSequenceTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = language.fontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$doneCount / ${sequence.touchCues.size}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                sequence.touchCues.forEach { cue ->
                    val done = checkedIds[cue.id] == true
                    val cueRaw = IndicScriptTransliterator.render(cue.nameDevanagari, cue.nameIast, language)
                    val cueHasSwara = remember(cueRaw) { containsVedicSwara(cueRaw) }
                    val cueText = remember(cueRaw, swaraColorCodingEnabled, swaraPalette, cueHasSwara, language) {
                        if (swaraColorCodingEnabled && IndicScriptTransliterator.supportsVedicSwaras(language) && cueHasSwara) {
                            buildSwaraAnnotatedString(cueRaw, swaraPalette)
                        } else {
                            AnnotatedString(cueRaw)
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { onToggleCue(cue.id) },
                        shape = MaterialTheme.shapes.small,
                        color = if (done) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                        } else {
                            MaterialTheme.colorScheme.background
                        },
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
                                contentDescription = if (done) "Done" else "Mark done",
                                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                CompositionLocalProvider(LocalLayoutDirection provides dir) {
                                    Text(
                                        text = cueText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = language.fontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 1.5.em,
                                            platformStyle = PlatformTextStyle(includeFontPadding = true)
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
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

            Spacer(modifier = Modifier.height(2.dp))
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
