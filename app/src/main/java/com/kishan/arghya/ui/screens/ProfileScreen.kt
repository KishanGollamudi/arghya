package com.kishan.arghya.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kishan.arghya.R
import com.kishan.arghya.data.local.LineageCatalog
import com.kishan.arghya.data.model.AppThemeMode
import com.kishan.arghya.data.model.BilingualTerm
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.GotraPravaraPreset
import com.kishan.arghya.data.model.LocationMode
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.PanchangEngine
import com.kishan.arghya.ui.components.PaperCard
import com.kishan.arghya.ui.components.ScriptTogglePill

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    currentCity: CityKshetra,
    lineageCatalog: LineageCatalog,
    onSaveProfile: (UserProfile) -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onScriptChange: (ScriptMode) -> Unit,
    onOpenCityPicker: () -> Unit,
    onRequestGps: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var nameDev by remember { mutableStateOf(profile.nameDevanagari) }
    var nameIast by remember { mutableStateOf(profile.nameIast) }
    var suffixDev by remember { mutableStateOf(profile.suffixDevanagari) }
    var suffixIast by remember { mutableStateOf(profile.suffixIast) }
    var vedaDev by remember { mutableStateOf(profile.vedaShakhaDevanagari) }
    var vedaIast by remember { mutableStateOf(profile.vedaShakhaIast) }
    var gotraDev by remember { mutableStateOf(profile.gotraDevanagari) }
    var gotraIast by remember { mutableStateOf(profile.gotraIast) }
    var pravaraDev by remember { mutableStateOf(profile.pravaraDevanagari) }
    var pravaraIast by remember { mutableStateOf(profile.pravaraIast) }
    var nakshatraDev by remember { mutableStateOf(profile.janmaNakshatraDevanagari) }
    var nakshatraIast by remember { mutableStateOf(profile.janmaNakshatraIast) }
    var rashiDev by remember { mutableStateOf(profile.janmaRashiDevanagari) }
    var rashiIast by remember { mutableStateOf(profile.janmaRashiIast) }
    var lagnaDev by remember { mutableStateOf(profile.janmaLagnaDevanagari) }
    var lagnaIast by remember { mutableStateOf(profile.janmaLagnaIast) }

    LaunchedEffect(profile) {
        nameDev = profile.nameDevanagari
        nameIast = profile.nameIast
        suffixDev = profile.suffixDevanagari
        suffixIast = profile.suffixIast
        vedaDev = profile.vedaShakhaDevanagari
        vedaIast = profile.vedaShakhaIast
        gotraDev = profile.gotraDevanagari
        gotraIast = profile.gotraIast
        pravaraDev = profile.pravaraDevanagari
        pravaraIast = profile.pravaraIast
        nakshatraDev = profile.janmaNakshatraDevanagari
        nakshatraIast = profile.janmaNakshatraIast
        rashiDev = profile.janmaRashiDevanagari
        rashiIast = profile.janmaRashiIast
        lagnaDev = profile.janmaLagnaDevanagari
        lagnaIast = profile.janmaLagnaIast
    }

    var showGotraSheet by remember { mutableStateOf(false) }
    var showVedaSheet by remember { mutableStateOf(false) }
    var showNakshatraSheet by remember { mutableStateOf(false) }
    var showRashiSheet by remember { mutableStateOf(false) }
    var showLagnaSheet by remember { mutableStateOf(false) }

    val savedMsg = stringResource(R.string.profile_saved)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Appearance & Script Card
            PaperCard {
                Text(
                    text = stringResource(R.string.profile_section_appearance),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeOptionChip(
                        label = stringResource(R.string.profile_theme_light),
                        icon = Icons.Outlined.LightMode,
                        selected = profile.themeMode == AppThemeMode.LIGHT,
                        onClick = { onThemeChange(AppThemeMode.LIGHT) },
                        modifier = Modifier.testTag("theme_mode_light")
                    )
                    ThemeOptionChip(
                        label = stringResource(R.string.profile_theme_dark),
                        icon = Icons.Outlined.DarkMode,
                        selected = profile.themeMode == AppThemeMode.DARK,
                        onClick = { onThemeChange(AppThemeMode.DARK) },
                        modifier = Modifier.testTag("theme_mode_dark")
                    )
                    ThemeOptionChip(
                        label = stringResource(R.string.profile_theme_system),
                        icon = Icons.Outlined.PhoneAndroid,
                        selected = profile.themeMode == AppThemeMode.SYSTEM,
                        onClick = { onThemeChange(AppThemeMode.SYSTEM) },
                        modifier = Modifier.testTag("theme_mode_system")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Primary Mantra Script",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ScriptTogglePill(
                        scriptMode = profile.scriptMode,
                        onSelect = onScriptChange
                    )
                }
            }

            // Location & Kshetra Card
            PaperCard {
                Text(
                    text = stringResource(R.string.profile_section_location),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${currentCity.displayName} (${currentCity.displayNameDevanagari})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = currentCity.kshetraDevanagari,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onOpenCityPicker,
                        border = BorderStroke(
                            1.dp,
                            if (profile.locationMode == LocationMode.MANUAL) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_select_city_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.profile_location_select_city))
                    }

                    OutlinedButton(
                        onClick = onRequestGps,
                        border = BorderStroke(
                            1.dp,
                            if (profile.locationMode == LocationMode.GPS) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_gps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.profile_location_gps))
                    }
                }
            }

            // Personal Identity Card
            PaperCard {
                Text(
                    text = stringResource(R.string.profile_section_identity),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                ProfileField(
                    label = stringResource(R.string.profile_name_dev),
                    value = nameDev,
                    onValueChange = { nameDev = it },
                    testTag = "profile_name_dev_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileField(
                    label = stringResource(R.string.profile_name_iast),
                    value = nameIast,
                    onValueChange = { nameIast = it },
                    testTag = "profile_name_iast_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileField(
                        label = stringResource(R.string.profile_suffix_dev),
                        value = suffixDev,
                        onValueChange = { suffixDev = it },
                        testTag = "profile_suffix_dev_input",
                        modifier = Modifier.weight(1f)
                    )
                    ProfileField(
                        label = stringResource(R.string.profile_suffix_iast),
                        value = suffixIast,
                        onValueChange = { suffixIast = it },
                        testTag = "profile_suffix_iast_input",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Vedic Lineage Card (Veda Shakha, Gotra, Pravara)
            PaperCard {
                Text(
                    text = stringResource(R.string.profile_section_lineage),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showGotraSheet = true },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_gotra_directory_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Gotra Directory",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { showVedaSheet = true },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_veda_presets_button")
                    ) {
                        Text(
                            text = "Veda Shakha",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                ProfileField(
                    label = stringResource(R.string.profile_veda_dev),
                    value = vedaDev,
                    onValueChange = { vedaDev = it },
                    testTag = "profile_veda_dev_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileField(
                    label = stringResource(R.string.profile_veda_iast),
                    value = vedaIast,
                    onValueChange = { vedaIast = it },
                    testTag = "profile_veda_iast_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileField(
                    label = stringResource(R.string.profile_gotra_dev),
                    value = gotraDev,
                    onValueChange = { gotraDev = it },
                    testTag = "profile_gotra_dev_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileField(
                    label = stringResource(R.string.profile_gotra_iast),
                    value = gotraIast,
                    onValueChange = { gotraIast = it },
                    testTag = "profile_gotra_iast_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileField(
                    label = stringResource(R.string.profile_pravara_dev),
                    value = pravaraDev,
                    onValueChange = { pravaraDev = it },
                    testTag = "profile_pravara_dev_input",
                    singleLine = false
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileField(
                    label = stringResource(R.string.profile_pravara_iast),
                    value = pravaraIast,
                    onValueChange = { pravaraIast = it },
                    testTag = "profile_pravara_iast_input",
                    singleLine = false
                )
            }

            // Janma Nakshatra, Rashi & Lagna Card
            PaperCard {
                Text(
                    text = stringResource(R.string.profile_section_janma),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PickerSummaryTile(
                        label = stringResource(R.string.profile_janma_nakshatra),
                        primaryValue = nakshatraDev,
                        secondaryValue = nakshatraIast,
                        onClick = { showNakshatraSheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_nakshatra_picker")
                    )
                    PickerSummaryTile(
                        label = stringResource(R.string.profile_janma_rashi),
                        primaryValue = rashiDev,
                        secondaryValue = rashiIast,
                        onClick = { showRashiSheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_rashi_picker")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                PickerSummaryTile(
                    label = stringResource(R.string.profile_janma_lagna),
                    primaryValue = lagnaDev,
                    secondaryValue = lagnaIast,
                    onClick = { showLagnaSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_lagna_picker")
                )
            }

            // Save Button
            Button(
                onClick = {
                    onSaveProfile(
                        profile.copy(
                            nameDevanagari = nameDev.trim(),
                            nameIast = nameIast.trim(),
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
                            janmaRashiDevanagari = rashiDev.trim(),
                            janmaRashiIast = rashiIast.trim(),
                            janmaLagnaDevanagari = lagnaDev.trim(),
                            janmaLagnaIast = lagnaIast.trim()
                        )
                    )
                    onShowMessage(savedMsg)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_save_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Save Sankalpa Profile",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }

    if (showGotraSheet) {
        GotraPresetSheet(
            presets = lineageCatalog.gotras,
            currentGotraDev = gotraDev,
            onSelect = { preset ->
                gotraDev = preset.gotraDevanagari
                gotraIast = preset.gotraIast
                pravaraDev = preset.pravaraDevanagari
                pravaraIast = preset.pravaraIast
                showGotraSheet = false
            },
            onDismiss = { showGotraSheet = false }
        )
    }

    if (showVedaSheet) {
        BilingualTermSheet(
            title = "Select Veda & Shakha",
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

    if (showNakshatraSheet) {
        BilingualTermSheet(
            title = "Select Janma Nakshatra (जन्म नक्षत्रम्)",
            items = PanchangEngine.NAKSHATRAS,
            selectedDevanagari = nakshatraDev,
            onSelect = { term ->
                nakshatraDev = term.devanagari
                nakshatraIast = term.iast
                showNakshatraSheet = false
            },
            onDismiss = { showNakshatraSheet = false }
        )
    }

    if (showRashiSheet) {
        BilingualTermSheet(
            title = "Select Janma Rashi (जन्म राशिः)",
            items = PanchangEngine.RASHIS,
            selectedDevanagari = rashiDev,
            onSelect = { term ->
                rashiDev = term.devanagari
                rashiIast = term.iast
                showRashiSheet = false
            },
            onDismiss = { showRashiSheet = false }
        )
    }

    if (showLagnaSheet) {
        BilingualTermSheet(
            title = "Select Janma Lagna (जन्म लग्नम्)",
            items = PanchangEngine.RASHIS,
            selectedDevanagari = lagnaDev,
            onSelect = { term ->
                lagnaDev = term.devanagari
                lagnaIast = term.iast
                showLagnaSheet = false
            },
            onDismiss = { showLagnaSheet = false }
        )
    }
}

@Composable
private fun ThemeOptionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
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
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = MaterialTheme.colorScheme.primary
        ),
        modifier = modifier
    )
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 3,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.background,
            unfocusedContainerColor = MaterialTheme.colorScheme.background,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
private fun PickerSummaryTile(
    label: String,
    primaryValue: String,
    secondaryValue: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = primaryValue.ifBlank { "Select" },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (secondaryValue.isNotBlank()) {
                    Text(
                        text = secondaryValue,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "Select $label",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GotraPresetSheet(
    presets: List<GotraPravaraPreset>,
    currentGotraDev: String,
    onSelect: (GotraPravaraPreset) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.profile_choose_gotra_preset),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(presets, key = { it.id }) { preset ->
                    val selected = preset.gotraDevanagari == currentGotraDev
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .clickable { onSelect(preset) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${preset.gotraDevanagari} · ${preset.gotraIast}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = preset.pravaraDevanagari,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = preset.rishis,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BilingualTermSheet(
    title: String,
    items: List<BilingualTerm>,
    selectedDevanagari: String,
    onSelect: (BilingualTerm) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(items) { term ->
                    val selected = term.devanagari == selectedDevanagari
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.background
                            )
                            .clickable { onSelect(term) }
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = term.devanagari,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = term.iast,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
