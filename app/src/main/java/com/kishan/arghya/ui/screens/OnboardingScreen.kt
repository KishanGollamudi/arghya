package com.kishan.arghya.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.LocationOn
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kishan.arghya.R
import com.kishan.arghya.data.local.LineageCatalog
import com.kishan.arghya.data.model.BilingualTerm
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.BirthPlaceCity
import com.kishan.arghya.domain.BirthChartCalculator
import com.kishan.arghya.domain.BirthChartInput
import com.kishan.arghya.domain.BirthChartResult
import com.kishan.arghya.domain.DevanagariTransliterator
import com.kishan.arghya.domain.SankalpaGenerator
import com.kishan.arghya.ui.components.BilingualTermSheet
import com.kishan.arghya.ui.components.AutoSyncResetIcon
import com.kishan.arghya.ui.components.JanmaInputMode
import com.kishan.arghya.ui.components.PaperCard
import com.kishan.arghya.ui.components.PickerSummaryTile
import com.kishan.arghya.ui.components.ProfileTextField
import com.kishan.arghya.ui.components.ScriptTogglePill
import com.kishan.arghya.ui.components.SearchableGotraSheet
import com.kishan.arghya.ui.components.TwoWayJanmaEditor
import com.kishan.arghya.ui.theme.DevanagariSerifFont

private val RELATION_PRESETS = listOf("Self", "Spouse", "Father", "Mother", "Son", "Daughter")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    existingProfile: UserProfile,
    panchang: PanchangInfo,
    lineageCatalog: LineageCatalog,
    isAddingFamilyMember: Boolean,
    isFirstLaunch: Boolean,
    onSkip: () -> Unit,
    onCancelOverlay: () -> Unit,
    onComplete: (FamilyProfileEntity) -> Unit,
    onPersistCalculatedProfile: (FamilyProfileEntity, (Long) -> Unit) -> Unit,
    onOpenCityPicker: () -> Unit,
    onRequestGps: () -> Unit,
    onGeocodeBirthPlace: suspend (String) -> BirthPlaceCity?,
    modifier: Modifier = Modifier
) {
    val profileKey = if (!existingProfile.isOnboardingCompleted && !isAddingFamilyMember) {
        0L
    } else {
        existingProfile.activeFamilyProfileId
    }
    var step by remember(profileKey, isAddingFamilyMember) {
        mutableIntStateOf(0)
    } // 0 = Lineage, 1 = Janma, 2 = Location & Preview

    val prefillNameIast = if (!isAddingFamilyMember && existingProfile.nameIast != UserProfile.DEFAULT_NAME_IAST) {
        existingProfile.nameIast
    } else ""
    val prefillNameDev = if (!isAddingFamilyMember && existingProfile.nameDevanagari != UserProfile.DEFAULT_NAME_DEV) {
        existingProfile.nameDevanagari
    } else ""

    var draftProfileId by remember(profileKey, isAddingFamilyMember) {
        mutableLongStateOf(if (isAddingFamilyMember) 0L else existingProfile.activeFamilyProfileId)
    }
    var relationLabel by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(if (isAddingFamilyMember) "Spouse" else existingProfile.relationLabel.ifBlank { "Self" })
    }
    var nameIast by remember(profileKey, isAddingFamilyMember) { mutableStateOf(prefillNameIast) }
    var nameDev by remember(profileKey, isAddingFamilyMember) { mutableStateOf(prefillNameDev) }
    var hasManualDevEdit by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(prefillNameDev.isNotBlank())
    }
    var suffixIast by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.suffixIast)
    }
    var suffixDev by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.suffixDevanagari)
    }

    var vedaDev by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(existingProfile.vedaShakhaDevanagari.ifBlank { UserProfile.DEFAULT_VEDA_DEV })
    }
    var vedaIast by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(existingProfile.vedaShakhaIast.ifBlank { UserProfile.DEFAULT_VEDA_IAST })
    }
    var gotraDev by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(existingProfile.gotraDevanagari.ifBlank { UserProfile.DEFAULT_GOTRA_DEV })
    }
    var gotraIast by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(existingProfile.gotraIast.ifBlank { UserProfile.DEFAULT_GOTRA_IAST })
    }
    var gotraDevOverridden by remember(profileKey, isAddingFamilyMember) { mutableStateOf(false) }
    var pravaraDev by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(existingProfile.pravaraDevanagari.ifBlank { UserProfile.DEFAULT_PRAVARA_DEV })
    }
    var pravaraIast by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(existingProfile.pravaraIast.ifBlank { UserProfile.DEFAULT_PRAVARA_IAST })
    }
    var pravaraDevOverridden by remember(profileKey, isAddingFamilyMember) { mutableStateOf(false) }
    var isCustomGotraMode by remember(profileKey, isAddingFamilyMember) { mutableStateOf(false) }

    var rashiDev by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.janmaRashiDevanagari)
    }
    var rashiIast by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.janmaRashiIast)
    }
    var nakshatraDev by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.janmaNakshatraDevanagari)
    }
    var nakshatraIast by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.janmaNakshatraIast)
    }
    var nakshatraPada by remember(profileKey, isAddingFamilyMember) {
        mutableIntStateOf(if (isAddingFamilyMember) 0 else existingProfile.janmaNakshatraPada)
    }
    var lagnaDev by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.janmaLagnaDevanagari)
    }
    var lagnaIast by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.janmaLagnaIast)
    }
    var birthInput by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(
            BirthChartCalculator.inputFor(
                if (isAddingFamilyMember) UserProfile() else existingProfile
            )
        )
    }
    var janmaMode by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(JanmaInputMode.CALCULATE)
    }

    var previewScript by remember(profileKey, isAddingFamilyMember) {
        mutableStateOf(existingProfile.scriptMode)
    }
    var showGotraSheet by remember(profileKey, isAddingFamilyMember) { mutableStateOf(false) }
    var showVedaSheet by remember(profileKey, isAddingFamilyMember) { mutableStateOf(false) }

    BackHandler(enabled = step > 0 || !isFirstLaunch) {
        if (step > 0) step -= 1 else onCancelOverlay()
    }

    val draftEntity = FamilyProfileEntity(
        id = draftProfileId,
        relationLabel = relationLabel.trim().ifBlank { "Self" },
        nameDevanagari = nameDev.trim().ifBlank {
            DevanagariTransliterator.transliterate(nameIast).ifBlank { UserProfile.DEFAULT_NAME_DEV }
        },
        nameIast = nameIast.trim().ifBlank { UserProfile.DEFAULT_NAME_IAST },
        suffixDevanagari = suffixDev.trim(),
        suffixIast = suffixIast.trim(),
        vedaShakhaDevanagari = vedaDev.trim(),
        vedaShakhaIast = vedaIast.trim(),
        gotraDevanagari = gotraDev.trim(),
        gotraIast = gotraIast.trim(),
        pravaraDevanagari = pravaraDev.trim(),
        pravaraIast = pravaraIast.trim(),
        janmaNakshatraDevanagari = nakshatraDev.trim(),
        janmaNakshatraIast = nakshatraIast.trim(),
        janmaNakshatraPada = nakshatraPada,
        janmaRashiDevanagari = rashiDev.trim(),
        janmaRashiIast = rashiIast.trim(),
        janmaLagnaDevanagari = lagnaDev.trim(),
        janmaLagnaIast = lagnaIast.trim(),
        birthDateIso = birthInput.birthDateIso,
        birthTime24 = birthInput.birthTime24,
        birthPlaceName = birthInput.birthPlace.name,
        birthLatitude = birthInput.birthPlace.latitude,
        birthLongitude = birthInput.birthPlace.longitude,
        birthTimezoneId = birthInput.birthPlace.timeZoneId
    )

    fun persistCalculatedJanma(chart: BirthChartResult, input: BirthChartInput) {
        rashiDev = chart.rashi.devanagari
        rashiIast = chart.rashi.iast
        nakshatraDev = chart.nakshatra.devanagari
        nakshatraIast = chart.nakshatra.iast
        nakshatraPada = chart.nakshatraPada
        lagnaDev = chart.lagna.devanagari
        lagnaIast = chart.lagna.iast
        birthInput = input
        onPersistCalculatedProfile(
            draftEntity.copy(
                janmaRashiDevanagari = chart.rashi.devanagari,
                janmaRashiIast = chart.rashi.iast,
                janmaNakshatraDevanagari = chart.nakshatra.devanagari,
                janmaNakshatraIast = chart.nakshatra.iast,
                janmaNakshatraPada = chart.nakshatraPada,
                janmaLagnaDevanagari = chart.lagna.devanagari,
                janmaLagnaIast = chart.lagna.iast,
                birthDateIso = input.birthDateIso,
                birthTime24 = input.birthTime24,
                birthPlaceName = input.birthPlace.name,
                birthLatitude = input.birthPlace.latitude,
                birthLongitude = input.birthPlace.longitude,
                birthTimezoneId = input.birthPlace.timeZoneId
            )
        ) { draftProfileId = it }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.main_header_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(
                        onClick = { if (isFirstLaunch) onSkip() else onCancelOverlay() },
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = if (isFirstLaunch) stringResource(R.string.onboarding_skip) else "Close",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (step + 1) / 3f },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding(),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step -= 1 },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("onboarding_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.onboarding_back))
                        }
                    }

                    Button(
                        onClick = {
                            if (step < 2) {
                                step += 1
                            } else {
                                val chart = if (janmaMode == JanmaInputMode.CALCULATE) {
                                    BirthChartCalculator.calculate(birthInput)
                                } else {
                                    null
                                }
                                chart?.let {
                                    rashiDev = it.rashi.devanagari
                                    rashiIast = it.rashi.iast
                                    nakshatraDev = it.nakshatra.devanagari
                                    nakshatraIast = it.nakshatra.iast
                                    nakshatraPada = it.nakshatraPada
                                    lagnaDev = it.lagna.devanagari
                                    lagnaIast = it.lagna.iast
                                }
                                onComplete(
                                    draftEntity.copy(
                                        janmaRashiDevanagari = chart?.rashi?.devanagari ?: rashiDev.trim(),
                                        janmaRashiIast = chart?.rashi?.iast ?: rashiIast.trim(),
                                        janmaNakshatraDevanagari = chart?.nakshatra?.devanagari ?: nakshatraDev.trim(),
                                        janmaNakshatraIast = chart?.nakshatra?.iast ?: nakshatraIast.trim(),
                                        janmaNakshatraPada = chart?.nakshatraPada ?: nakshatraPada,
                                        janmaLagnaDevanagari = chart?.lagna?.devanagari ?: lagnaDev.trim(),
                                        janmaLagnaIast = chart?.lagna?.iast ?: lagnaIast.trim(),
                                        birthDateIso = birthInput.birthDateIso,
                                        birthTime24 = birthInput.birthTime24,
                                        birthPlaceName = birthInput.birthPlace.name,
                                        birthLatitude = birthInput.birthPlace.latitude,
                                        birthLongitude = birthInput.birthPlace.longitude,
                                        birthTimezoneId = birthInput.birthPlace.timeZoneId
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag(if (step < 2) "onboarding_next_button" else "onboarding_complete_button")
                    ) {
                        Text(
                            text = if (step < 2) stringResource(R.string.onboarding_next)
                            else stringResource(R.string.onboarding_complete),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (step < 2) Icons.AutoMirrored.Filled.ArrowForward else Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (isAddingFamilyMember) {
                        stringResource(R.string.onboarding_add_member_title)
                    } else {
                        stringResource(R.string.onboarding_welcome_title)
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.onboarding_welcome_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Step Badge
                val stepTitle = when (step) {
                    0 -> stringResource(R.string.onboarding_step_lineage)
                    1 -> stringResource(R.string.onboarding_step_janma)
                    else -> stringResource(R.string.onboarding_step_preview)
                }
                Text(
                    text = stepTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                when (step) {
                    0 -> {
                        // Step 1: Relation + Full Name + Veda + Gotra/Pravara
                        PaperCard {
                            Text(
                                text = "Profile Role (सदस्यः)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                RELATION_PRESETS.forEach { role ->
                                    val selected = relationLabel == role
                                    FilterChip(
                                        selected = selected,
                                        onClick = { relationLabel = role },
                                        label = { Text(role) },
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
                                        modifier = Modifier.testTag("onboarding_role_${role.lowercase()}")
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            ProfileTextField(
                                label = "Full Name (English / IAST)",
                                value = nameIast,
                                onValueChange = { next ->
                                    nameIast = next
                                    if (!hasManualDevEdit) {
                                        nameDev = DevanagariTransliterator.transliterate(next)
                                    }
                                },
                                placeholder = "e.g., Arjun Sharma",
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            nameDev = DevanagariTransliterator.transliterate(nameIast)
                                            hasManualDevEdit = false
                                        },
                                        modifier = Modifier.testTag("onboarding_transliterate_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Translate,
                                            contentDescription = stringResource(R.string.profile_transliterate_hint),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                testTag = "onboarding_name_iast_input"
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            ProfileTextField(
                                label = "Name in Devanagari (देवनागरी — editable)",
                                value = nameDev,
                                onValueChange = {
                                    nameDev = it
                                    hasManualDevEdit = it.isNotBlank()
                                },
                                placeholder = "उदा. अर्जुन शर्मा",
                                testTag = "onboarding_name_dev_input"
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ProfileTextField(
                                    label = "Suffix (Optional)",
                                    value = suffixIast,
                                    onValueChange = { next ->
                                        suffixIast = next
                                        suffixDev = DevanagariTransliterator.transliterate(next)
                                    },
                                    placeholder = "Sharma / Devi",
                                    testTag = "onboarding_suffix_iast_input",
                                    modifier = Modifier.weight(1f)
                                )
                                ProfileTextField(
                                    label = "उपाधिः (देवनागरी)",
                                    value = suffixDev,
                                    onValueChange = { suffixDev = it },
                                    placeholder = "शर्मा / देवी",
                                    testTag = "onboarding_suffix_dev_input",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        PaperCard {
                            Text(
                                text = stringResource(R.string.profile_section_lineage),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            PickerSummaryTile(
                                label = "Veda & Sutra (वेद शाखः)",
                                primaryValue = vedaDev,
                                secondaryValue = vedaIast,
                                onClick = { showVedaSheet = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_veda_picker")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            PickerSummaryTile(
                                label = "Gotra & Pravara (गोत्र प्रवरः)",
                                primaryValue = gotraDev,
                                secondaryValue = pravaraDev.ifBlank { gotraIast },
                                onClick = { showGotraSheet = true },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_gotra_picker")
                            )

                            if (isCustomGotraMode) {
                                Spacer(modifier = Modifier.height(10.dp))
                                ProfileTextField(
                                    label = stringResource(R.string.profile_gotra_dev),
                                    value = gotraDev,
                                    onValueChange = {
                                        gotraDev = it
                                        gotraDevOverridden = true
                                    },
                                    trailingIcon = {
                                        AutoSyncResetIcon(
                                            isOverridden = gotraDevOverridden,
                                            onReset = {
                                                gotraDevOverridden = false
                                                gotraDev = DevanagariTransliterator.transliterateToDevanagari(gotraIast)
                                            }
                                        )
                                    },
                                    testTag = "onboarding_custom_gotra_dev"
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                ProfileTextField(
                                    label = stringResource(R.string.profile_gotra_iast),
                                    value = gotraIast,
                                    onValueChange = {
                                        gotraIast = it
                                        if (!gotraDevOverridden) {
                                            gotraDev = DevanagariTransliterator.transliterateToDevanagari(it)
                                        }
                                    },
                                    testTag = "onboarding_custom_gotra_iast"
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                ProfileTextField(
                                    label = stringResource(R.string.profile_pravara_dev),
                                    value = pravaraDev,
                                    onValueChange = {
                                        pravaraDev = it
                                        pravaraDevOverridden = true
                                    },
                                    trailingIcon = {
                                        AutoSyncResetIcon(
                                            isOverridden = pravaraDevOverridden,
                                            onReset = {
                                                pravaraDevOverridden = false
                                                pravaraDev = DevanagariTransliterator.transliterateToDevanagari(pravaraIast)
                                            }
                                        )
                                    },
                                    singleLine = false,
                                    testTag = "onboarding_custom_pravara_dev"
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                ProfileTextField(
                                    label = stringResource(R.string.profile_pravara_iast),
                                    value = pravaraIast,
                                    onValueChange = {
                                        pravaraIast = it
                                        if (!pravaraDevOverridden) {
                                            pravaraDev = DevanagariTransliterator.transliterateToDevanagari(it)
                                        }
                                    },
                                    singleLine = false,
                                    testTag = "onboarding_custom_pravara_iast"
                                )
                            }
                        }
                    }

                    1 -> {
                        // Step 2: Two-Way Janma Details (Auto-Calculate OR Manual Select)
                        PaperCard {
                            Text(
                                text = stringResource(R.string.profile_section_janma),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            TwoWayJanmaEditor(
                                rashiDev = rashiDev,
                                rashiIast = rashiIast,
                                nakshatraDev = nakshatraDev,
                                nakshatraIast = nakshatraIast,
                                nakshatraPada = nakshatraPada,
                                lagnaDev = lagnaDev,
                                lagnaIast = lagnaIast,
                                mode = janmaMode,
                                onModeChange = { janmaMode = it },
                                birthInput = birthInput,
                                onBirthInputChange = {
                                    birthInput = it
                                    if (janmaMode == JanmaInputMode.CALCULATE) {
                                        rashiDev = ""
                                        rashiIast = ""
                                        nakshatraDev = ""
                                        nakshatraIast = ""
                                        nakshatraPada = 0
                                        lagnaDev = ""
                                        lagnaIast = ""
                                    }
                                },
                                onUpdateJanma = { rD, rI, nD, nI, pada, lD, lI ->
                                    rashiDev = rD
                                    rashiIast = rI
                                    nakshatraDev = nD
                                    nakshatraIast = nI
                                    nakshatraPada = pada
                                    lagnaDev = lD
                                    lagnaIast = lI
                                },
                                onCalculate = ::persistCalculatedJanma,
                                onGeocodeBirthPlace = onGeocodeBirthPlace
                            )
                        }
                    }

                    else -> {
                        // Step 3: Current Location + Live Sankalpa Preview
                        PaperCard {
                            Text(
                                text = stringResource(R.string.profile_section_location),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${panchang.city.displayName} (${panchang.city.displayNameDevanagari})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = panchang.city.kshetraDevanagari,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = onOpenCityPicker,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("onboarding_select_city_button")
                                ) {
                                    Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.profile_location_select_city))
                                }
                                OutlinedButton(
                                    onClick = onRequestGps,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("onboarding_gps_button")
                                ) {
                                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.profile_location_gps))
                                }
                            }
                        }

                        val previewProfile = draftEntity.applyOnto(existingProfile)
                        val previewSankalpa = remember(panchang, previewProfile) {
                            SankalpaGenerator.generate(panchang, previewProfile)
                        }

                        PaperCard(modifier = Modifier.testTag("onboarding_sankalpa_preview_card")) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Live Sankalpa Preview",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                ScriptTogglePill(
                                    scriptMode = previewScript,
                                    onSelect = { previewScript = it }
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = previewSankalpa.fullText(previewScript),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = DevanagariSerifFont,
                                    lineHeight = 25.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGotraSheet) {
        SearchableGotraSheet(
            presets = lineageCatalog.gotras,
            currentGotraDev = gotraDev,
            onSelect = { preset ->
                gotraDev = preset.gotraDevanagari
                gotraIast = preset.gotraIast
                gotraDevOverridden = false
                pravaraDev = preset.pravaraDevanagari
                pravaraIast = preset.pravaraIast
                pravaraDevOverridden = false
                isCustomGotraMode = false
                showGotraSheet = false
            },
            onChooseCustom = {
                isCustomGotraMode = true
                showGotraSheet = false
            },
            onDismiss = { showGotraSheet = false }
        )
    }

    if (showVedaSheet) {
        BilingualTermSheet(
            title = "Select Veda & Sutra (वेद शाखः)",
            items = lineageCatalog.vedaShakhas.map { BilingualTerm(it.devanagari, it.iast) },
            selectedDevanagari = vedaDev,
            onSelect = { term ->
                vedaDev = term.devanagari
                vedaIast = term.iast
                showVedaSheet = false
            },
            onDismiss = { showVedaSheet = false }
        )
    }
}
