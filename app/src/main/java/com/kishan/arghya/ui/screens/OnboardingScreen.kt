package com.kishan.arghya.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kishan.arghya.R
import com.kishan.arghya.data.local.LineageCatalog
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.BirthChartCalculator
import com.kishan.arghya.domain.BirthPlaceCity
import com.kishan.arghya.domain.DevanagariTransliterator
import com.kishan.arghya.domain.IndicScriptFamily
import com.kishan.arghya.domain.IndicScriptTransliterator
import com.kishan.arghya.domain.LocalAppLanguage
import com.kishan.arghya.domain.LocalAppStrings
import com.kishan.arghya.domain.SankalpaGenerator
import com.kishan.arghya.domain.TeluguTransliterator
import com.kishan.arghya.ui.components.CascadingVedaSelector
import com.kishan.arghya.ui.components.InlineSankalpaPreviewCard
import com.kishan.arghya.ui.components.JanmaBirthInputs
import com.kishan.arghya.ui.components.JanmaInputMode
import com.kishan.arghya.ui.components.PaperCard
import com.kishan.arghya.ui.components.PickerSummaryTile
import com.kishan.arghya.ui.components.ProfileTextField
import com.kishan.arghya.ui.components.ScriptTogglePill
import com.kishan.arghya.ui.components.SearchableGotraSheet
import com.kishan.arghya.ui.components.TwoWayJanmaEditor
import com.kishan.arghya.ui.theme.DevanagariSerifFont
import com.kishan.arghya.ui.theme.TeluguSerifFont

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
    onOpenCityPicker: () -> Unit,
    onRequestGps: () -> Unit,
    onGeocodeBirthPlace: suspend (String) -> BirthPlaceCity?,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val appLanguage = LocalAppLanguage.current
    val formKey = if (isAddingFamilyMember) -1L else existingProfile.activeFamilyProfileId
    var step by remember(formKey) { mutableIntStateOf(0) }

    val prefillNameIast = if (!isAddingFamilyMember && existingProfile.nameIast != UserProfile.DEFAULT_NAME_IAST) {
        existingProfile.nameIast
    } else ""
    val prefillNameDev = if (!isAddingFamilyMember && existingProfile.nameDevanagari != UserProfile.DEFAULT_NAME_DEV) {
        existingProfile.nameDevanagari
    } else ""
    val prefillNameTel = if (!isAddingFamilyMember && existingProfile.nameTelugu != UserProfile.DEFAULT_NAME_TEL) {
        existingProfile.nameTelugu
    } else ""

    var relationLabel by remember(formKey) {
        mutableStateOf(if (isAddingFamilyMember) "Spouse" else existingProfile.relationLabel.ifBlank { "Self" })
    }
    var nameIast by remember(formKey) { mutableStateOf(prefillNameIast) }
    var nameDev by remember(formKey) { mutableStateOf(prefillNameDev) }
    var nameTel by remember(formKey) { mutableStateOf(prefillNameTel) }
    var hasManualDevEdit by remember(formKey) { mutableStateOf(prefillNameDev.isNotBlank()) }
    var hasManualTelEdit by remember(formKey) { mutableStateOf(prefillNameTel.isNotBlank()) }
    var manualAgeText by remember(formKey) {
        mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.ageYears?.toString().orEmpty())
    }
    var suffixIast by remember(formKey) { mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.suffixIast) }
    var suffixDev by remember(formKey) { mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.suffixDevanagari) }

    var vedaCategory by remember(formKey) { mutableStateOf(existingProfile.vedaCategory.ifBlank { UserProfile.DEFAULT_VEDA_CATEGORY }) }
    var vedaDev by remember(formKey) { mutableStateOf(existingProfile.vedaShakhaDevanagari.ifBlank { UserProfile.DEFAULT_VEDA_DEV }) }
    var vedaIast by remember(formKey) { mutableStateOf(existingProfile.vedaShakhaIast.ifBlank { UserProfile.DEFAULT_VEDA_IAST }) }
    var gotraDev by remember(formKey) { mutableStateOf(existingProfile.gotraDevanagari.ifBlank { UserProfile.DEFAULT_GOTRA_DEV }) }
    var gotraIast by remember(formKey) { mutableStateOf(existingProfile.gotraIast.ifBlank { UserProfile.DEFAULT_GOTRA_IAST }) }
    var pravaraDev by remember(formKey) { mutableStateOf(existingProfile.pravaraDevanagari.ifBlank { UserProfile.DEFAULT_PRAVARA_DEV }) }
    var pravaraIast by remember(formKey) { mutableStateOf(existingProfile.pravaraIast.ifBlank { UserProfile.DEFAULT_PRAVARA_IAST }) }
    var isCustomGotraMode by remember(formKey) { mutableStateOf(false) }

    var rashiDev by remember(formKey) { mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.janmaRashiDevanagari) }
    var rashiIast by remember(formKey) { mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.janmaRashiIast) }
    var nakshatraDev by remember(formKey) { mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.janmaNakshatraDevanagari) }
    var nakshatraIast by remember(formKey) { mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.janmaNakshatraIast) }
    var nakshatraPada by remember(formKey) { mutableIntStateOf(if (isAddingFamilyMember) 0 else existingProfile.janmaNakshatraPada) }
    var lagnaDev by remember(formKey) { mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.janmaLagnaDevanagari) }
    var lagnaIast by remember(formKey) { mutableStateOf(if (isAddingFamilyMember) "" else existingProfile.janmaLagnaIast) }
    var janmaMode by remember(formKey) { mutableStateOf(JanmaInputMode.CALCULATE) }
    var birthInputs by remember(formKey) {
        mutableStateOf(
            if (isAddingFamilyMember) JanmaBirthInputs()
            else JanmaBirthInputs(
                birthDateIso = existingProfile.birthDateIso,
                birthTime24 = existingProfile.birthTime24,
                birthPlaceName = existingProfile.birthPlaceName,
                birthLat = existingProfile.birthLat,
                birthLng = existingProfile.birthLng,
                birthTimezoneId = existingProfile.birthTimezoneId
            )
        )
    }

    var previewScript by remember { mutableStateOf(existingProfile.scriptMode) }
    var showGotraSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = step > 0 || !isFirstLaunch) {
        if (step > 0) step -= 1 else onCancelOverlay()
    }

    val autoAge = remember(birthInputs.birthDateIso) {
        UserProfile.computeAgeFromDob(birthInputs.birthDateIso)
    }

    val draftEntity = FamilyProfileEntity(
        id = if (isAddingFamilyMember) 0L else existingProfile.activeFamilyProfileId,
        relationLabel = relationLabel.trim().ifBlank { "Self" },
        nameDevanagari = nameDev.trim().ifBlank {
            DevanagariTransliterator.transliterate(nameIast).ifBlank { UserProfile.DEFAULT_NAME_DEV }
        },
        nameTelugu = nameTel.trim().ifBlank {
            TeluguTransliterator.transliterate(nameIast).ifBlank { UserProfile.DEFAULT_NAME_TEL }
        },
        nameIast = nameIast.trim().ifBlank { UserProfile.DEFAULT_NAME_IAST },
        ageYears = autoAge ?: manualAgeText.toIntOrNull()?.coerceIn(0, 130) ?: -1,
        suffixDevanagari = suffixDev.trim(),
        suffixIast = suffixIast.trim(),
        vedaCategory = vedaCategory.ifBlank { UserProfile.DEFAULT_VEDA_CATEGORY },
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
        birthDateIso = birthInputs.birthDateIso,
        birthTime24 = birthInputs.birthTime24,
        birthPlaceName = birthInputs.birthPlaceName,
        birthLat = birthInputs.birthLat,
        birthLng = birthInputs.birthLng,
        birthTimezoneId = birthInputs.birthTimezoneId
    )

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
                        text = strings.appName,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = appLanguage.fontFamily),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(
                        onClick = { if (isFirstLaunch) onSkip() else onCancelOverlay() },
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = if (isFirstLaunch) strings.skipForNow else strings.closeLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = appLanguage.fontFamily),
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
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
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
                            Text(strings.backLabel)
                        }
                    }

                    Button(
                        onClick = {
                            if (step < 2) {
                                // Auto-calculate if moving past Step 2 in Calculate mode with birth date entered
                                if (step == 1 && janmaMode == JanmaInputMode.CALCULATE && birthInputs.birthDateIso.isNotBlank() && rashiDev.isBlank()) {
                                    calculateFromBirthInputs(birthInputs)?.let { chart ->
                                        rashiDev = chart.rashi.devanagari
                                        rashiIast = chart.rashi.iast
                                        nakshatraDev = chart.nakshatra.devanagari
                                        nakshatraIast = chart.nakshatra.iast
                                        nakshatraPada = chart.nakshatraPada
                                        lagnaDev = chart.lagna.devanagari
                                        lagnaIast = chart.lagna.iast
                                    }
                                }
                                step += 1
                            } else {
                                onComplete(draftEntity)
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
                            text = if (step < 2) strings.continueLabel
                            else strings.saveAndBegin,
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = appLanguage.fontFamily)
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
                .padding(innerPadding)
                .imePadding(),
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
                        strings.onboardingWelcome
                    },
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = appLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = strings.onboardingSubtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = appLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val stepTitle = when (step) {
                    0 -> strings.stepIdentityLineage
                    1 -> strings.stepJanmaDetails
                    else -> strings.stepLocationPreview
                }
                Text(
                    text = stepTitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = appLanguage.fontFamily),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                when (step) {
                    0 -> {
                        PaperCard {
                            Text(
                                text = strings.profileRoleLabel,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = appLanguage.fontFamily),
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
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("onboarding_role_${role.lowercase()}")
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            ProfileTextField(
                                label = strings.fullNameLabel,
                                value = nameIast,
                                onValueChange = { next ->
                                    nameIast = next
                                    if (!hasManualDevEdit) {
                                        nameDev = DevanagariTransliterator.transliterate(next)
                                    }
                                    if (!hasManualTelEdit) {
                                        nameTel = TeluguTransliterator.transliterate(next)
                                    }
                                },
                                placeholder = "e.g., Arjun Sharma",
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            nameDev = DevanagariTransliterator.transliterate(nameIast)
                                            nameTel = TeluguTransliterator.transliterate(nameIast)
                                            hasManualDevEdit = false
                                            hasManualTelEdit = false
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
                                label = stringResource(R.string.profile_name_dev),
                                value = nameDev,
                                onValueChange = {
                                    nameDev = it
                                    hasManualDevEdit = it.isNotBlank()
                                },
                                placeholder = if (appLanguage.scriptFamily == IndicScriptFamily.DEVANAGARI) "उदा. अर्जुन शर्मा" else "",
                                testTag = "onboarding_name_dev_input"
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = nameTel,
                                onValueChange = {
                                    nameTel = it
                                    hasManualTelEdit = it.isNotBlank()
                                },
                                label = {
                                    Text(
                                        stringResource(R.string.profile_name_telugu),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                placeholder = {
                                    Text(
                                        "ఉదా. అర్జున్ శర్మ",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = TeluguSerifFont),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = TeluguSerifFont),
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.background,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_name_tel_input")
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = autoAge?.toString() ?: manualAgeText,
                                    onValueChange = { raw ->
                                        manualAgeText = raw.filter { it.isDigit() }.take(3)
                                    },
                                    enabled = autoAge == null,
                                    label = { Text(strings.ageLabel, style = MaterialTheme.typography.labelMedium) },
                                    placeholder = { Text(if (autoAge != null) "Auto" else "e.g., 28") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.medium,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.background,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .weight(0.6f)
                                        .testTag("onboarding_age_input")
                                )
                                ProfileTextField(
                                    label = "Suffix (Optional)",
                                    value = suffixIast,
                                    onValueChange = { next ->
                                        suffixIast = next
                                        suffixDev = DevanagariTransliterator.transliterate(next)
                                    },
                                    placeholder = "Sharma",
                                    testTag = "onboarding_suffix_iast_input",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        PaperCard {
                            Text(
                                text = strings.vedicLineageTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = appLanguage.fontFamily),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            CascadingVedaSelector(
                                vedaTree = lineageCatalog.vedaTree,
                                selectedVedaCategory = vedaCategory,
                                selectedShakhaDevanagari = vedaDev,
                                selectedShakhaIast = vedaIast,
                                onSelect = { cat, dev, iast ->
                                    vedaCategory = cat
                                    vedaDev = dev
                                    vedaIast = iast
                                }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            PickerSummaryTile(
                                label = if (appLanguage.scriptFamily == IndicScriptFamily.DEVANAGARI) {
                                    "Gotra & Pravara (गोत्र प्रवरः)"
                                } else {
                                    "Gotra & Pravara"
                                },
                                primaryValue = IndicScriptTransliterator.render(gotraDev, gotraIast, appLanguage),
                                secondaryValue = IndicScriptTransliterator.render(pravaraDev, pravaraIast, appLanguage)
                                    .ifBlank { gotraIast },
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
                                    label = stringResource(R.string.profile_gotra_iast),
                                    value = gotraIast,
                                    onValueChange = { next ->
                                        gotraIast = next
                                        gotraDev = DevanagariTransliterator.transliterate(next)
                                    },
                                    testTag = "onboarding_custom_gotra_iast"
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                ProfileTextField(
                                    label = stringResource(R.string.profile_gotra_dev),
                                    value = gotraDev,
                                    onValueChange = { gotraDev = it },
                                    testTag = "onboarding_custom_gotra_dev"
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                ProfileTextField(
                                    label = stringResource(R.string.profile_pravara_iast),
                                    value = pravaraIast,
                                    onValueChange = { next ->
                                        pravaraIast = next
                                        pravaraDev = DevanagariTransliterator.transliterate(next)
                                    },
                                    singleLine = false,
                                    testTag = "onboarding_custom_pravara_iast"
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                ProfileTextField(
                                    label = stringResource(R.string.profile_pravara_dev),
                                    value = pravaraDev,
                                    onValueChange = { pravaraDev = it },
                                    singleLine = false,
                                    testTag = "onboarding_custom_pravara_dev"
                                )
                            }
                        }

                        InlineSankalpaPreviewCard(
                            nameIast = nameIast,
                            nameDevanagari = nameDev,
                            nameTelugu = nameTel,
                            suffixIast = suffixIast,
                            suffixDevanagari = suffixDev,
                            vedaDevanagari = vedaDev,
                            vedaIast = vedaIast,
                            gotraDevanagari = gotraDev,
                            gotraIast = gotraIast,
                            pravaraDevanagari = pravaraDev,
                            pravaraIast = pravaraIast
                        )
                    }

                    1 -> {
                        PaperCard {
                            Text(
                                text = strings.janmaDetailsTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = appLanguage.fontFamily),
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
                                savedBirthDateIso = birthInputs.birthDateIso,
                                savedBirthTime24 = birthInputs.birthTime24,
                                savedBirthPlaceName = birthInputs.birthPlaceName,
                                savedBirthLat = birthInputs.birthLat,
                                savedBirthLng = birthInputs.birthLng,
                                savedBirthTimezoneId = birthInputs.birthTimezoneId,
                                stateKey = formKey,
                                initialMode = janmaMode,
                                onModeChanged = { janmaMode = it },
                                onBirthInputsChanged = { birthInputs = it },
                                onUpdateJanma = { rD, rI, nD, nI, pada, lD, lI, updatedBirth ->
                                    rashiDev = rD
                                    rashiIast = rI
                                    nakshatraDev = nD
                                    nakshatraIast = nI
                                    nakshatraPada = pada
                                    lagnaDev = lD
                                    lagnaIast = lI
                                    birthInputs = updatedBirth
                                },
                                onGeocodeBirthPlace = onGeocodeBirthPlace
                            )
                        }
                    }

                    else -> {
                        PaperCard {
                            val localizedCityName = remember(panchang.city, appLanguage) {
                                if (appLanguage.scriptFamily == IndicScriptFamily.LATIN_IAST) {
                                    panchang.city.displayName
                                } else {
                                    IndicScriptTransliterator.render(
                                        panchang.city.displayNameDevanagari,
                                        panchang.city.displayName,
                                        appLanguage
                                    )
                                }
                            }
                            val localizedKshetra = remember(panchang.city, appLanguage) {
                                IndicScriptTransliterator.render(
                                    panchang.city.kshetraDevanagari,
                                    panchang.city.displayName,
                                    appLanguage
                                )
                            }
                            Text(
                                text = strings.locationKshetraTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = appLanguage.fontFamily),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (appLanguage.scriptFamily == IndicScriptFamily.LATIN_IAST) {
                                    panchang.city.displayName
                                } else {
                                    "${panchang.city.displayName} ($localizedCityName)"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = appLanguage.fontFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = localizedKshetra,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = appLanguage.fontFamily),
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
                                    Text(strings.selectCity)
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
                                    Text(strings.useDeviceGps)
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
                                    text = strings.dailySankalpa,
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = appLanguage.fontFamily),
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
                                text = IndicScriptTransliterator.render(
                                    devanagari = previewSankalpa.devanagariFull,
                                    iast = previewSankalpa.iastFull,
                                    language = appLanguage
                                ),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = appLanguage.fontFamily,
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
                pravaraDev = preset.pravaraDevanagari
                pravaraIast = preset.pravaraIast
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
}

private fun calculateFromBirthInputs(inputs: JanmaBirthInputs) = run {
    val dateParts = inputs.birthDateIso.split("-")
    val timeParts = inputs.birthTime24.split(":")
    if (dateParts.size == 3 && timeParts.size >= 2 && inputs.birthTimezoneId.isNotBlank()) {
        val y = dateParts[0].toIntOrNull() ?: return@run null
        val m = dateParts[1].toIntOrNull() ?: return@run null
        val d = dateParts[2].toIntOrNull() ?: return@run null
        val h = timeParts[0].toIntOrNull() ?: return@run null
        val min = timeParts[1].toIntOrNull() ?: return@run null
        BirthChartCalculator.calculate(
            year = y,
            month1Based = m,
            dayOfMonth = d,
            hour24 = h,
            minute = min,
            latitude = inputs.birthLat,
            longitude = inputs.birthLng,
            timeZoneId = inputs.birthTimezoneId
        )
    } else null
}
