package com.kishan.arghya.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.kishan.arghya.R
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.RitualScriptMode
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.TeluguTransliterator
import com.kishan.arghya.ui.components.PaperCard
import com.kishan.arghya.ui.components.buildSwaraAnnotatedString
import com.kishan.arghya.ui.components.containsVedicSwara
import com.kishan.arghya.ui.theme.DevanagariSerifFont
import com.kishan.arghya.ui.theme.LocalSwaraPalette
import com.kishan.arghya.ui.theme.TeluguSerifFont
import com.kishan.arghya.ui.viewmodel.YagnopavitaMantraItem
import kotlin.math.roundToInt

private data class YagnopavitaStepDef(
    val number: Int,
    val chipLabel: String,
    val titleDev: String,
    val titleTel: String,
    val titleIast: String
)

private val yagnopavitaSteps = listOf(
    YagnopavitaStepDef(1, "1. Achamanam", "आचमनम् एवं प्राणायामः", "ఆచమనమ్ మరియు ప్రాణాయామః", "Ācamanam & Prāṇāyāmaḥ"),
    YagnopavitaStepDef(2, "2. Sankalpa", "यज्ञोपवीत सङ्कल्पः", "యజ్ఞోపవీత సంకల్పః", "Personalized Saṅkalpaḥ"),
    YagnopavitaStepDef(3, "3. Dharana", "नूतन यज्ञोपवीत धारणम्", "నూతన యజ్ఞోపవీత ధారణమ్", "Nūtana Dhāraṇa Mantraḥ"),
    YagnopavitaStepDef(4, "4. Japa", "गायत्री महामन्त्र जपः", "గాయత్రీ మహామంత్ర జపః", "Gāyatrī Japaḥ"),
    YagnopavitaStepDef(5, "5. Visarjana", "जीर्ण यज्ञोपवीत विसर्जनम्", "జీర్ణ యజ్ఞోపవీత విసర్జనమ్", "Jīrṇa Visarjana Mantraḥ")
)

private val japaTargetOptions = listOf(10, 28, 108)

@Composable
fun YagnopavitaScreen(
    profile: UserProfile,
    panchang: PanchangInfo,
    mantras: Map<String, YagnopavitaMantraItem>,
    initialScriptMode: ScriptMode,
    initialFontSizeSp: Float,
    onBack: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    BackHandler(onBack = onBack)

    var currentStepIndex by rememberSaveable { mutableIntStateOf(0) }
    var ritualScript by rememberSaveable {
        mutableStateOf(
            if (initialScriptMode == ScriptMode.DEVANAGARI) RitualScriptMode.DEVANAGARI
            else RitualScriptMode.IAST
        )
    }
    var fontSizeSp by rememberSaveable { mutableFloatStateOf(initialFontSizeSp.coerceIn(14f, 32f)) }
    var japaTarget by rememberSaveable { mutableIntStateOf(28) }
    var japaCount by rememberSaveable { mutableIntStateOf(0) }

    val animatedStepProgress by animateFloatAsState(
        targetValue = (currentStepIndex + 1) / 5f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "yagnopavita_step_progress"
    )
    val swaraPalette = LocalSwaraPalette.current

    val stepDef = yagnopavitaSteps[currentStepIndex]
    val activeFontFamily = when (ritualScript) {
        RitualScriptMode.DEVANAGARI -> DevanagariSerifFont
        RitualScriptMode.TELUGU -> TeluguSerifFont
        RitualScriptMode.IAST -> DevanagariSerifFont
    }

    val achamanamText = remember(mantras, ritualScript) {
        val item = mantras["yagnopavita_achamanam"]
        when (ritualScript) {
            RitualScriptMode.DEVANAGARI -> item?.contentDevanagari
                ?: "ॐ अच्युताय नमः । ॐ अनन्ताय नमः । ॐ गोविन्दाय नमः ॥"
            RitualScriptMode.TELUGU -> item?.contentTelugu
                ?: "ఓం అచ్యుతాయ నమః | ఓం అనంతాయ నమః | ఓం గోవిందాయ నమః ||"
            RitualScriptMode.IAST -> item?.contentIast
                ?: "Oṃ Acyutāya namaḥ | Oṃ Anantāya namaḥ | Oṃ Govindāya namaḥ ||"
        }
    }

    val dharanaText = remember(mantras, ritualScript) {
        val item = mantras["yagnopavita_dharana_mantra"]
        when (ritualScript) {
            RitualScriptMode.DEVANAGARI -> item?.contentDevanagari
                ?: "ॐ यज्ञोपवीतं परमं पवित्रं प्रजापतेर्यत्सहजं पुरस्तात् ।\nआयुष्यमग्र्यं प्रतिमुञ्च शुभ्रं यज्ञोपवीतं बलमस्तु तेजः ॥"
            RitualScriptMode.TELUGU -> item?.contentTelugu
                ?: "ఓం యజ్ఞోపవీతం పరమం పవిత్రం ప్రజాపతేర్యత్సహజం పురస్తాత్ |\nఆయుష్యమగ్ర్యం ప్రతిముంచ శుభ్రం యజ్ఞోపవీతం బలమస్తు తేజః ||"
            RitualScriptMode.IAST -> item?.contentIast
                ?: "Oṃ Yajñopavītaṃ paramaṃ pavitraṃ prajāpater yat sahajaṃ purastāt |\nĀyuṣyam agryaṃ pratimuñca śubhraṃ yajñopavītaṃ balam astu tejaḥ ||"
        }
    }

    val visarjanaText = remember(mantras, ritualScript) {
        val item = mantras["yagnopavita_visarjana_mantra"]
        when (ritualScript) {
            RitualScriptMode.DEVANAGARI -> item?.contentDevanagari
                ?: "उपवीतं छिन्नतन्तुं जीर्णं कश्मलदूषितम् ।\nविसृजामि पुनश्चापि वर्चो दीर्घायुरस्तु मे ॥"
            RitualScriptMode.TELUGU -> item?.contentTelugu
                ?: "ఉపవీతం ఛిన్నతంతుం జీర్ణం కశ్మలదూషితమ్ |\nవిసృజామి పునశ్చాపి వర్చో దీర్ఘాయురస్తు మే ||"
            RitualScriptMode.IAST -> item?.contentIast
                ?: "Upavītaṃ chinnatantuṃ jīrṇaṃ kaśmaladūṣitam |\nVisṛjāmi punaścāpi varco dīrghāyurastu me ||"
        }
    }

    val sankalpaText = remember(panchang, profile, ritualScript) {
        buildYagnopavitaSankalpa(panchang, profile, ritualScript)
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("yagnopavita_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("yagnopavita_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.reader_back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = when (ritualScript) {
                                RitualScriptMode.DEVANAGARI -> stringResource(R.string.yagnopavita_title)
                                RitualScriptMode.TELUGU -> "యజ్ఞోపవీత ధారణమ్"
                                RitualScriptMode.IAST -> "Yajñopavīta Dhāraṇam"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = activeFontFamily),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LightMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Step ${stepDef.number} of 5 · ${stringResource(R.string.reader_keep_screen_on)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Script toggle + Font size slider strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RitualScriptToggle(
                        selected = ritualScript,
                        onSelect = { ritualScript = it }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${fontSizeSp.roundToInt()} sp",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "A-",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = fontSizeSp,
                        onValueChange = { fontSizeSp = it },
                        valueRange = 14f..32f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .testTag("yagnopavita_font_slider")
                    )
                    Text(
                        text = "A+",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Animated progress bar + clickable step chips
                LinearProgressIndicator(
                    progress = { animatedStepProgress },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    yagnopavitaSteps.forEachIndexed { idx, step ->
                        val selected = idx == currentStepIndex
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (currentStepIndex != idx) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    currentStepIndex = idx
                                }
                            },
                            label = {
                                Text(
                                    text = step.chipLabel,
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
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("yagnopavita_step_chip_${step.number}")
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .navigationBarsPadding()
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (currentStepIndex > 0) currentStepIndex -= 1 else onBack()
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("yagnopavita_prev_button")
                    ) {
                        Text(
                            text = if (currentStepIndex == 0) "Close" else stringResource(R.string.yagnopavita_step_prev),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Button(
                        onClick = {
                            if (currentStepIndex < yagnopavitaSteps.lastIndex) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentStepIndex += 1
                            } else {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onComplete()
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("yagnopavita_next_button")
                    ) {
                        Text(
                            text = if (currentStepIndex < yagnopavitaSteps.lastIndex) {
                                stringResource(R.string.yagnopavita_step_next)
                            } else {
                                stringResource(R.string.yagnopavita_step_done)
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                        if (currentStepIndex < yagnopavitaSteps.lastIndex) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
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
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (panchang.isShravanaPurnima) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.yagnopavita_upakarma_badge),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                AnimatedContent(
                    targetState = currentStepIndex,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                    },
                    label = "yagnopavita_step_transition"
                ) { animatedIdx ->
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        val animatedDef = yagnopavitaSteps[animatedIdx]
                        Text(
                            text = when (ritualScript) {
                                RitualScriptMode.DEVANAGARI -> animatedDef.titleDev
                                RitualScriptMode.TELUGU -> animatedDef.titleTel
                                RitualScriptMode.IAST -> animatedDef.titleIast
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = activeFontFamily),
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        when (animatedIdx) {
                            0 -> MantraReadingCard(
                                text = achamanamText,
                                fontFamily = activeFontFamily,
                                fontSizeSp = fontSizeSp,
                                swaraEnabled = ritualScript == RitualScriptMode.DEVANAGARI && containsVedicSwara(achamanamText),
                                note = "Face East or North, keep fresh water in a small cup with spoon (uddharaṇi), and sit calmly."
                            )

                            1 -> MantraReadingCard(
                                text = sankalpaText,
                                fontFamily = activeFontFamily,
                                fontSizeSp = fontSizeSp,
                                swaraEnabled = false,
                                note = "Auto-filled from your Vedic profile (Name, Gotra, Pravara, Veda/Shakha, Rashi, Nakshatra) and today's Panchangam at ${panchang.city.displayName}."
                            )

                            2 -> MantraReadingCard(
                                text = dharanaText,
                                fontFamily = activeFontFamily,
                                fontSizeSp = fontSizeSp,
                                swaraEnabled = ritualScript == RitualScriptMode.DEVANAGARI && containsVedicSwara(dharanaText),
                                note = if (ritualScript == RitualScriptMode.DEVANAGARI) {
                                    "Includes color-coded Vedic Swara marks (anudātta ॒, svarita ॑, dīrgha svarita ᳚). Hold the new sacred thread respectfully while reciting."
                                } else {
                                    "Wear the new thread over the left shoulder under the right arm (upavīta), then sip water (Ācamanam) once."
                                }
                            )

                            3 -> GayatriJapaStepContent(
                                ritualScript = ritualScript,
                                fontFamily = activeFontFamily,
                                fontSizeSp = fontSizeSp,
                                japaTarget = japaTarget,
                                japaCount = japaCount,
                                onSelectTarget = { target ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    japaTarget = target
                                    if (japaCount > target) japaCount = 0
                                },
                                onIncrement = { japaCount += 1 },
                                onReset = { japaCount = 0 }
                            )

                            4 -> MantraReadingCard(
                                text = visarjanaText,
                                fontFamily = activeFontFamily,
                                fontSizeSp = fontSizeSp,
                                swaraEnabled = false,
                                note = "Recite after wearing the new thread, remove the old worn thread downward over the feet, and immerse or place it beneath a sacred tree."
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun RitualScriptToggle(
    selected: RitualScriptMode,
    onSelect: (RitualScriptMode) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RitualScriptMode.entries.forEach { mode ->
                val isSelected = mode == selected
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelect(mode) }
                        .heightIn(min = 48.dp)
                        .testTag("yagnopavita_script_${mode.key}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = if (mode == RitualScriptMode.TELUGU) TeluguSerifFont else DevanagariSerifFont,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MantraReadingCard(
    text: String,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    fontSizeSp: Float,
    swaraEnabled: Boolean,
    note: String
) {
    val swaraPalette = LocalSwaraPalette.current
    val rendered = remember(text, swaraEnabled, swaraPalette) {
        if (swaraEnabled) buildSwaraAnnotatedString(text, swaraPalette) else AnnotatedString(text)
    }
    PaperCard(
        contentPadding = PaddingValues(18.dp)
    ) {
        Text(
            text = rendered,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = fontFamily,
                fontSize = fontSizeSp.sp,
                lineHeight = 1.75.em
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = note,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GayatriJapaStepContent(
    ritualScript: RitualScriptMode,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    fontSizeSp: Float,
    japaTarget: Int,
    japaCount: Int,
    onSelectTarget: (Int) -> Unit,
    onIncrement: () -> Unit,
    onReset: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val swaraPalette = LocalSwaraPalette.current
    val isComplete = japaCount >= japaTarget
    val targetProgress = (japaCount.toFloat() / japaTarget.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animatedJapaProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "japa_ring_progress"
    )

    val gayatriText = when (ritualScript) {
        RitualScriptMode.DEVANAGARI ->
            "ॐ भूर्भुवः॒ सुवः॑ ।\nतत्स॑वि॒तुर्वरे᳚ण्यं॒ भर्गो॑ दे॒वस्य॑ धीमहि ।\nधियो॒ यो नः॑ प्रचो॒दया᳚त् ॥"
        RitualScriptMode.TELUGU ->
            "ఓం భూర్భువః సువః |\nతత్సవితుర్వరేణ్యం భర్గో దేవస్య ధీమహి |\nధియో యో నః ప్రచోదయాత్ ||"
        RitualScriptMode.IAST ->
            "Oṃ bhūrbhuvaḥ suvaḥ |\nTatsaviturvareṇyaṃ bhargo devasya dhīmahi |\nDhiyo yo naḥ pracodayāt ||"
    }
    val renderedGayatri = remember(gayatriText, ritualScript, swaraPalette) {
        if (ritualScript == RitualScriptMode.DEVANAGARI) {
            buildSwaraAnnotatedString(gayatriText, swaraPalette)
        } else {
            AnnotatedString(gayatriText)
        }
    }

    PaperCard(contentPadding = PaddingValues(18.dp)) {
        Text(
            text = renderedGayatri,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = fontFamily,
                fontSize = fontSizeSp.sp,
                lineHeight = 1.75.em
            ),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        )
    }

    PaperCard(contentPadding = PaddingValues(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.yagnopavita_japa_counter_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onReset()
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("japa_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.yagnopavita_japa_reset),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.yagnopavita_japa_reset))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            japaTargetOptions.forEach { target ->
                val selected = japaTarget == target
                FilterChip(
                    selected = selected,
                    onClick = { onSelectTarget(target) },
                    label = { Text("$target") },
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
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("japa_target_$target")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(188.dp)
                    .clip(CircleShape)
                    .background(
                        if (isComplete) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        else MaterialTheme.colorScheme.background
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary),
                        onClick = {
                            val nextCount = japaCount + 1
                            val isMilestone = nextCount == 10 || nextCount == 28 || nextCount == 108 || nextCount == japaTarget
                            haptics.performHapticFeedback(
                                if (isMilestone) HapticFeedbackType.LongPress
                                else HapticFeedbackType.TextHandleMove
                            )
                            onIncrement()
                        }
                    )
                    .testTag("japa_tap_circle")
            ) {
                CircularProgressIndicator(
                    progress = { animatedJapaProgress },
                    strokeWidth = 8.dp,
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    modifier = Modifier.size(180.dp)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$japaCount / $japaTarget",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("japa_count_text")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isComplete) "Completed · Continue" else "Tap to count",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (isComplete) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Śrī Gāyatrī Japa ($japaTarget) complete. Proceed to Jeerna Visarjana.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

private fun buildYagnopavitaSankalpa(
    panchang: PanchangInfo,
    profile: UserProfile,
    scriptMode: RitualScriptMode
): String {
    val fullNameDev = profile.fullNameDevanagari.ifBlank { UserProfile.DEFAULT_NAME_DEV }
    val fullNameIast = profile.fullNameIast.ifBlank { UserProfile.DEFAULT_NAME_IAST }
    val fullNameTel = profile.nameTelugu.trim().ifBlank {
        TeluguTransliterator.devanagariToTelugu(fullNameDev)
    }.let { telBase ->
        val suffixDev = profile.suffixDevanagari.trim()
        if (suffixDev.isNotEmpty() && profile.nameTelugu.isNotBlank()) {
            "$telBase ${TeluguTransliterator.devanagariToTelugu(suffixDev)}"
        } else telBase
    }

    val janmaPartsDev = buildList {
        if (profile.janmaRashiDevanagari.isNotBlank()) add("${profile.janmaRashiDevanagari} राशौ")
        if (profile.janmaLagnaDevanagari.isNotBlank()) add("${profile.janmaLagnaDevanagari} लग्ने")
        if (profile.janmaNakshatraDevanagari.isNotBlank()) add("${profile.janmaNakshatraDevanagari} नक्षत्रे")
    }
    val janmaClauseDev = if (janmaPartsDev.isNotEmpty()) "${janmaPartsDev.joinToString(" ")} जातः, " else ""

    val janmaPartsIast = buildList {
        if (profile.janmaRashiIast.isNotBlank()) add("${profile.janmaRashiIast} Rāśau")
        if (profile.janmaLagnaIast.isNotBlank()) add("${profile.janmaLagnaIast} Lagne")
        if (profile.janmaNakshatraIast.isNotBlank()) add("${profile.janmaNakshatraIast} Nakṣatre")
    }
    val janmaClauseIast = if (janmaPartsIast.isNotEmpty()) "${janmaPartsIast.joinToString(" ")} Jātaḥ, " else ""

    val lineagePrefixDev = listOf(
        profile.pravaraDevanagari.trim(),
        profile.gotraDevanagari.trim()
    ).filter { it.isNotEmpty() }.joinToString(", ").let {
        if (it.isNotEmpty()) "$it उत्पन्नस्य, " else ""
    }
    val lineagePrefixIast = listOf(
        profile.pravaraIast.trim(),
        profile.gotraIast.trim()
    ).filter { it.isNotEmpty() }.joinToString(", ").let {
        if (it.isNotEmpty()) "$it utpannasya, " else ""
    }

    val devanagariText = buildString {
        appendLine("ममोपात्त समस्त दुरितक्षयद्वारा श्रीपरमेश्वर प्रीत्यर्थं —")
        appendLine()
        appendLine("शुभे शोभने मुहूर्ते, अद्य ब्रह्मणः द्वितीयपरार्धे, श्रीश्वेतवाराहकल्पे, वैवस्वतमन्वन्तरे, अष्टाविंशतितमे कलियुगे, प्रथमपादे,")
        appendLine()
        appendLine("${panchang.city.kshetraDevanagari}, अस्मिन् वर्तमाने व्यावहारिके चान्द्रमानेन —")
        appendLine()
        appendLine("श्री ${panchang.samvatsara.devanagari} नाम संवत्सरे, ${panchang.ayana.devanagari}, ${panchang.ritu.devanagari}, ${panchang.masa.devanagari}, ${panchang.paksha.devanagari}, शुभतिथौ ${panchang.tithi.devanagari}, ${panchang.vasara.devanagari}, ${panchang.nakshatra.devanagari} नक्षत्रे, ${panchang.yoga.devanagari} योगे, ${panchang.karana.devanagari} करणे, एवं गुण विशेषण विशिष्टायाम् शुभतिथौ —")
        appendLine()
        if (profile.vedaShakhaDevanagari.isNotBlank()) {
            appendLine("${profile.vedaShakhaDevanagari.trim()} अध्ययिनः,")
        }
        appendLine("${lineagePrefixDev}${janmaClauseDev}${fullNameDev} नामधेयस्य मम —")
        appendLine()
        append("मम श्रौत स्मार्त विहित नित्यकर्म अनुष्ठान योग्यता सिद्ध्यर्थं, ब्रह्मवर्चस अभिवृद्ध्यर्थं, नूतन यज्ञोपवीत धारणम् अहं करिष्ये ॥")
    }

    return when (scriptMode) {
        RitualScriptMode.DEVANAGARI -> devanagariText
        RitualScriptMode.TELUGU -> {
            // Convert generated Devanagari Sankalpa cleanly into Telugu script, swapping in the user's editable Telugu name
            val converted = TeluguTransliterator.devanagariToTelugu(devanagariText)
            val convertedDefaultName = TeluguTransliterator.devanagariToTelugu(fullNameDev)
            if (convertedDefaultName.isNotBlank() && fullNameTel.isNotBlank() && convertedDefaultName != fullNameTel) {
                converted.replace(convertedDefaultName, fullNameTel)
            } else {
                converted
            }
        }
        RitualScriptMode.IAST -> buildString {
            appendLine("Mamopātta samasta duritakṣayadvārā Śrīparameśvara prītyarthaṃ —")
            appendLine()
            appendLine("Śubhe śobhane muhūrte, adya Brahmaṇaḥ dvitīyaparārdhe, Śrīśvetavārāhakalpe, Vaivasvatamanvantare, aṣṭāviṃśatitame Kaliyuge, prathamapāde,")
            appendLine()
            appendLine("${panchang.city.kshetraIast}, asmin vartamāne vyāvahārike cāndramānena —")
            appendLine()
            appendLine("Śrī ${panchang.samvatsara.iast} nāma saṃvatsare, ${panchang.ayana.iast}, ${panchang.ritu.iast}, ${panchang.masa.iast}, ${panchang.paksha.iast}, śubhatithau ${panchang.tithi.iast}, ${panchang.vasara.iast}, ${panchang.nakshatra.iast} nakṣatre, ${panchang.yoga.iast} yoge, ${panchang.karana.iast} karaṇe, evaṃ guṇa viśeṣaṇa viśiṣṭāyām śubhatithau —")
            appendLine()
            if (profile.vedaShakhaIast.isNotBlank()) {
                appendLine("${profile.vedaShakhaIast.trim()} adhyayinaḥ,")
            }
            appendLine("${lineagePrefixIast}${janmaClauseIast}${fullNameIast} nāmadheyasya mama —")
            appendLine()
            append("Mama śrauta smārta vihita nityakarma anuṣṭhāna yogyatā siddhyarthaṃ, brahmavarcasa abhivṛddhyarthaṃ, nūtana yajñopavīta dhāraṇam ahaṃ kariṣye ||")
        }
    }
}
