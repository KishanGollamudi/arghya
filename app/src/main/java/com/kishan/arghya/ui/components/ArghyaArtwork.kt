package com.kishan.arghya.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kishan.arghya.R
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.domain.TeluguTransliterator
import com.kishan.arghya.ui.theme.DevanagariSerifFont
import com.kishan.arghya.ui.theme.SwaraAccentPalette
import com.kishan.arghya.ui.theme.TeluguSerifFont
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

const val SWARA_SVARITA = '\u0951'
const val SWARA_ANUDATTA = '\u0952'
const val SWARA_DIRGHA_SVARITA = '\u1CDA'

fun containsVedicSwara(text: String): Boolean =
    text.any { it == SWARA_SVARITA || it == SWARA_ANUDATTA || it == SWARA_DIRGHA_SVARITA }

/**
 * Produces an [AnnotatedString] that subtly tints Devanagari syllables carrying Vedic Swara
 * diacritics (Udatta/Svarita ॑, Anudatta ॒, Dirgha Svarita ᳚) without breaking HarfBuzz
 * ligature shaping.
 */
fun buildSwaraAnnotatedString(
    text: String,
    palette: SwaraAccentPalette
): AnnotatedString {
    if (!containsVedicSwara(text)) return AnnotatedString(text)

    return buildAnnotatedString {
        append(text)
        var i = 0
        val n = text.length
        while (i < n) {
            val ch = text[i]
            val swaraColor = when (ch) {
                SWARA_SVARITA -> palette.svarita
                SWARA_ANUDATTA -> palette.anudatta
                SWARA_DIRGHA_SVARITA -> palette.dirghaSvarita
                else -> null
            }
            if (swaraColor != null) {
                // Walk backward across trailing Devanagari combining marks + immediate base glyph(s)
                var start = i - 1
                while (start >= 0 && isDevanagariMarkOrModifier(text[start])) {
                    start--
                }
                if (start < 0) start = 0
                addStyle(
                    style = SpanStyle(color = swaraColor, fontWeight = FontWeight.Medium),
                    start = start,
                    end = i + 1
                )
            }
            i++
        }
    }
}

private fun isDevanagariMarkOrModifier(ch: Char): Boolean {
    val c = ch.code
    return c in 0x0900..0x0903 || // Chandrabindu, anusvara, visarga
        c == 0x093C ||            // Nukta
        c in 0x093E..0x094F ||    // Vowel signs & virama
        c in 0x0951..0x0957 ||    // Swara & tone marks
        c in 0x0962..0x0963
}

/**
 * Serene monoline Solar Arc visualizing Sunrise -> Solar Noon -> Sunset progress
 * with a glowing sun marker during daylight and a resting horizon state after dusk.
 */
@Composable
fun SolarArcCanvas(
    sunriseEpochMillis: Long,
    sunsetEpochMillis: Long,
    nowEpochMillis: Long,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val isDaylight = sunriseEpochMillis < sunsetEpochMillis &&
        nowEpochMillis in sunriseEpochMillis..sunsetEpochMillis
    val progress = if (sunsetEpochMillis > sunriseEpochMillis) {
        ((nowEpochMillis - sunriseEpochMillis).toFloat() / (sunsetEpochMillis - sunriseEpochMillis).toFloat())
            .coerceIn(0f, 1f)
    } else 0.5f

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
    ) {
        val w = size.width
        val h = size.height
        val horizontalPadding = 18.dp.toPx()
        val horizonY = h - 14.dp.toPx()
        val arcWidth = (w - horizontalPadding * 2f).coerceAtLeast(10f)
        val radiusX = arcWidth / 2f
        val radiusY = (horizonY - 12.dp.toPx()).coerceAtLeast(12f)
        val centerX = w / 2f

        // Subtle horizon baseline
        drawLine(
            color = trackColor,
            start = Offset(horizontalPadding - 6.dp.toPx(), horizonY),
            end = Offset(w - horizontalPadding + 6.dp.toPx(), horizonY),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Full dashed sky trajectory
        val dashedPath = Path().apply {
            val steps = 40
            for (step in 0..steps) {
                val t = step / steps.toFloat()
                val angle = PI * (1.0 - t)
                val x = centerX + (cos(angle) * radiusX).toFloat()
                val y = horizonY - (sin(angle) * radiusY).toFloat()
                if (step == 0) moveTo(x, y) else lineTo(x, y)
            }
        }
        drawPath(
            path = dashedPath,
            color = trackColor,
            style = Stroke(
                width = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            )
        )

        // Elapsed saffron arc
        val activeEndT = if (isDaylight) progress else if (nowEpochMillis >= sunsetEpochMillis) 1f else 0f
        if (activeEndT > 0.01f) {
            val activePath = Path().apply {
                val steps = (40 * activeEndT).toInt().coerceAtLeast(2)
                for (step in 0..steps) {
                    val t = (step / steps.toFloat()) * activeEndT
                    val angle = PI * (1.0 - t)
                    val x = centerX + (cos(angle) * radiusX).toFloat()
                    val y = horizonY - (sin(angle) * radiusY).toFloat()
                    if (step == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            drawPath(
                path = activePath,
                color = primary.copy(alpha = if (isDaylight) 0.92f else 0.38f),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Sunrise & sunset anchor ticks on horizon
        drawCircle(color = primary.copy(alpha = 0.7f), radius = 3.dp.toPx(), center = Offset(horizontalPadding, horizonY))
        drawCircle(color = primary.copy(alpha = 0.7f), radius = 3.dp.toPx(), center = Offset(w - horizontalPadding, horizonY))

        // Solar position dot during daylight, quiet resting dot at dusk/night
        if (isDaylight) {
            val angle = PI * (1.0 - progress)
            val sunX = centerX + (cos(angle) * radiusX).toFloat()
            val sunY = horizonY - (sin(angle) * radiusY).toFloat()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(sunX, sunY),
                    radius = 16.dp.toPx()
                ),
                radius = 16.dp.toPx(),
                center = Offset(sunX, sunY)
            )
            drawCircle(color = primary, radius = 6.dp.toPx(), center = Offset(sunX, sunY))
            drawCircle(color = surfaceColor, radius = 2.2.dp.toPx(), center = Offset(sunX, sunY))
        }
    }
}

/**
 * Minimal monoline saffron & parchment Diya illustration for quiet empty states.
 */
@Composable
fun DiyaEmptyIllustration(
    modifier: Modifier = Modifier
) {
    val saffron = MaterialTheme.colorScheme.primary
    val softFill = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    val ink = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier.size(88.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Halo around flame
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(saffron.copy(alpha = 0.24f), Color.Transparent),
                center = Offset(cx, h * 0.31f),
                radius = w * 0.28f
            ),
            radius = w * 0.28f,
            center = Offset(cx, h * 0.31f)
        )

        // Monoline flame teardrop
        val flame = Path().apply {
            moveTo(cx, h * 0.14f)
            cubicTo(cx + w * 0.13f, h * 0.28f, cx + w * 0.11f, h * 0.43f, cx, h * 0.46f)
            cubicTo(cx - w * 0.11f, h * 0.43f, cx - w * 0.13f, h * 0.28f, cx, h * 0.14f)
            close()
        }
        drawPath(path = flame, color = softFill)
        drawPath(
            path = flame,
            color = saffron,
            style = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
        )

        // Inner wick line
        drawLine(
            color = saffron,
            start = Offset(cx, h * 0.46f),
            end = Offset(cx, h * 0.54f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Shallow clay diya bowl
        val bowl = Path().apply {
            moveTo(w * 0.16f, h * 0.54f)
            quadraticTo(cx, h * 0.62f, w * 0.84f, h * 0.54f)
            cubicTo(w * 0.80f, h * 0.77f, w * 0.64f, h * 0.82f, cx, h * 0.82f)
            cubicTo(w * 0.36f, h * 0.82f, w * 0.20f, h * 0.77f, w * 0.16f, h * 0.54f)
            close()
        }
        drawPath(path = bowl, color = softFill.copy(alpha = 0.45f))
        drawPath(
            path = bowl,
            color = ink,
            style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
        )

        // Subtle stand base line
        drawLine(
            color = saffron.copy(alpha = 0.65f),
            start = Offset(w * 0.32f, h * 0.88f),
            end = Offset(w * 0.68f, h * 0.88f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

/**
 * Minimal monoline palm-leaf manuscript (Tālapatra) illustration for empty search / profile states.
 */
@Composable
fun ManuscriptEmptyIllustration(
    modifier: Modifier = Modifier
) {
    val saffron = MaterialTheme.colorScheme.primary
    val softFill = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
    val ink = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier.size(88.dp)) {
        val w = size.width
        val h = size.height

        // Back offset leaf
        drawRoundRect(
            color = softFill,
            topLeft = Offset(w * 0.14f, h * 0.30f),
            size = Size(w * 0.74f, h * 0.36f),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
        )
        // Front palm leaf
        drawRoundRect(
            color = ink,
            topLeft = Offset(w * 0.10f, h * 0.36f),
            size = Size(w * 0.76f, h * 0.36f),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )

        // Two binding punch-holes
        drawCircle(color = saffron, radius = 3.2.dp.toPx(), center = Offset(w * 0.28f, h * 0.54f))
        drawCircle(color = saffron, radius = 3.2.dp.toPx(), center = Offset(w * 0.68f, h * 0.54f))

        // Vertical saffron ribbon cord
        drawLine(
            color = saffron.copy(alpha = 0.85f),
            start = Offset(w * 0.48f, h * 0.24f),
            end = Offset(w * 0.48f, h * 0.78f),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Subtle inscribed script lines
        drawLine(
            color = ink.copy(alpha = 0.7f),
            start = Offset(w * 0.34f, h * 0.48f),
            end = Offset(w * 0.62f, h * 0.48f),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = ink.copy(alpha = 0.7f),
            start = Offset(w * 0.34f, h * 0.60f),
            end = Offset(w * 0.58f, h * 0.60f),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

/**
 * Compact live Sankalpa identity line preview embedded inside Onboarding & Profile forms
 * to immediately confirm Devanagari, Telugu, and IAST transliteration as the user types.
 */
@Composable
fun InlineSankalpaPreviewCard(
    nameIast: String,
    nameDevanagari: String,
    nameTelugu: String,
    suffixIast: String,
    suffixDevanagari: String,
    vedaDevanagari: String,
    vedaIast: String,
    gotraDevanagari: String,
    gotraIast: String,
    pravaraDevanagari: String,
    pravaraIast: String,
    modifier: Modifier = Modifier
) {
    val cleanNameDev = listOf(nameDevanagari.trim(), suffixDevanagari.trim())
        .filter { it.isNotEmpty() }.joinToString(" ").ifBlank { "साधकः" }
    val cleanNameIast = listOf(nameIast.trim(), suffixIast.trim())
        .filter { it.isNotEmpty() }.joinToString(" ").ifBlank { "Devotee" }
    val cleanNameTel = nameTelugu.trim().ifBlank {
        TeluguTransliterator.devanagariToTelugu(cleanNameDev)
    }

    val devLine = buildString {
        if (vedaDevanagari.isNotBlank()) append("${vedaDevanagari.trim()} अध्ययिनः, ")
        val lineage = listOf(pravaraDevanagari.trim(), gotraDevanagari.trim()).filter { it.isNotEmpty() }.joinToString(", ")
        if (lineage.isNotEmpty()) append("$lineage उत्पन्नस्य, ")
        append("$cleanNameDev नामधेयस्य मम")
    }
    val telLine = rememberLineForTelugu(
        vedaDevanagari = vedaDevanagari,
        gotraDevanagari = gotraDevanagari,
        pravaraDevanagari = pravaraDevanagari,
        cleanNameDev = cleanNameDev,
        cleanNameTel = cleanNameTel
    )
    val iastLine = buildString {
        if (vedaIast.isNotBlank()) append("${vedaIast.trim()} adhyayinaḥ, ")
        val lineage = listOf(pravaraIast.trim(), gotraIast.trim()).filter { it.isNotEmpty() }.joinToString(", ")
        if (lineage.isNotEmpty()) append("$lineage utpannasya, ")
        append("$cleanNameIast nāmadheyasya mama")
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("inline_sankalpa_preview"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.32f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Live Sankalpa Preview",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = devLine,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = DevanagariSerifFont,
                    lineHeight = 22.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = telLine,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = TeluguSerifFont,
                    lineHeight = 22.sp
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
            )
            Text(
                text = iastLine,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun rememberLineForTelugu(
    vedaDevanagari: String,
    gotraDevanagari: String,
    pravaraDevanagari: String,
    cleanNameDev: String,
    cleanNameTel: String
): String {
    val sb = StringBuilder()
    if (vedaDevanagari.isNotBlank()) {
        sb.append(TeluguTransliterator.devanagariToTelugu("${vedaDevanagari.trim()} अध्ययिनः, "))
    }
    val lineage = listOf(pravaraDevanagari.trim(), gotraDevanagari.trim()).filter { it.isNotEmpty() }.joinToString(", ")
    if (lineage.isNotEmpty()) {
        sb.append(TeluguTransliterator.devanagariToTelugu("$lineage उत्पन्नस्य, "))
    }
    val nameForTel = cleanNameTel.ifBlank { TeluguTransliterator.devanagariToTelugu(cleanNameDev) }
    sb.append("$nameForTel ").append(TeluguTransliterator.devanagariToTelugu("नामधेयस्य मम"))
    return sb.toString()
}

/**
 * Quick modal bottom sheet triggered from the Today header avatar/name pill so users
 * can switch Sankalpa lineage across family profiles without leaving Today.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyProfileSwitcherSheet(
    familyProfiles: List<FamilyProfileEntity>,
    activeFamilyProfileId: Long,
    onSelectProfile: (FamilyProfileEntity) -> Unit,
    onManageProfiles: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.today_family_switcher_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.today_family_switcher_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            if (familyProfiles.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ManuscriptEmptyIllustration(modifier = Modifier.size(64.dp))
                    Text(
                        text = "No saved family profiles yet. Add your profile to personalize Sankalpa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(familyProfiles, key = { it.id }) { member ->
                        val isActive = member.id == activeFamilyProfileId
                        val initial = member.displayTitle.firstOrNull()?.uppercaseChar()?.toString() ?: "S"
                        val lineageSub = listOfNotNull(
                            member.relationLabel.takeIf { it.isNotBlank() },
                            member.gotraIast.takeIf { it.isNotBlank() },
                            member.janmaRashiIast.takeIf { it.isNotBlank() }?.let { "$it Rāśi" }
                        ).joinToString(" · ")

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable {
                                    onSelectProfile(member)
                                    onDismiss()
                                }
                                .testTag("family_sheet_member_${member.id}"),
                            shape = MaterialTheme.shapes.medium,
                            color = if (isActive) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isActive) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.primaryContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initial,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isActive) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        }
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = member.displayTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (lineageSub.isNotBlank()) {
                                        Text(
                                            text = lineageSub,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (isActive) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Active profile",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = {
                    onDismiss()
                    onManageProfiles()
                },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("family_sheet_manage_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Manage Family Profiles",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
