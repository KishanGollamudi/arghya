package com.kishan.arghya.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kishan.arghya.R
import com.kishan.arghya.data.local.LineageCatalog
import com.kishan.arghya.data.model.AppThemeMode
import com.kishan.arghya.data.model.BilingualTerm
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.LocationMode
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.BirthPlaceCity
import com.kishan.arghya.domain.DevanagariTransliterator
import com.kishan.arghya.ui.components.BilingualTermSheet
import com.kishan.arghya.ui.components.JanmaInputMode
import com.kishan.arghya.ui.components.PaperCard
import com.kishan.arghya.ui.components.ProfileTextField
import com.kishan.arghya.ui.components.ScriptTogglePill
import com.kishan.arghya.ui.components.SearchableGotraSheet
import com.kishan.arghya.ui.components.TwoWayJanmaEditor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    familyProfiles: List<FamilyProfileEntity>,
    currentCity: CityKshetra,
    lineageCatalog: LineageCatalog,
    canScheduleExactAlarms: Boolean,
    onSaveProfile: (UserProfile) -> Unit,
    onSwitchFamilyProfile: (FamilyProfileEntity) -> Unit,
    onDeleteFamilyProfile: (Long) -> Unit,
    onOpenSetupWizard: (addNewMember: Boolean) -> Unit,
    onGeocodeBirthPlace: suspend (String) -> BirthPlaceCity?,
    onThemeChange: (AppThemeMode) -> Unit,
    onScriptChange: (ScriptMode) -> Unit,
    onToggleSandhyaReminders: (Boolean) -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onRequestGps: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var relationLabel by remember { mutableStateOf(profile.relationLabel) }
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
    var nakshatraPada by remember { mutableIntStateOf(profile.janmaNakshatraPada) }
    var rashiDev by remember { mutableStateOf(profile.janmaRashiDevanagari) }
    var rashiIast by remember { mutableStateOf(profile.janmaRashiIast) }
    var lagnaDev by remember { mutableStateOf(profile.janmaLagnaDevanagari) }
    var lagnaIast by remember { mutableStateOf(profile.janmaLagnaIast) }

    LaunchedEffect(profile) {
        relationLabel = profile.relationLabel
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
        nakshatraPada = profile.janmaNakshatraPada
        rashiDev = profile.janmaRashiDevanagari
        rashiIast = profile.janmaRashiIast
        lagnaDev = profile.janmaLagnaDevanagari
        lagnaIast = profile.janmaLagnaIast
    }

    var showGotraSheet by remember { mutableStateOf(false) }
    var showVedaSheet by remember { mutableStateOf(false) }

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

            // Multi-Profile Family Switcher & Guided Setup Wizard Card
            PaperCard(modifier = Modifier.testTag("profile_family_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Group,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.profile_section_family),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Switch Sankalpa lineage across Self, Spouse, or Parents anytime.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (familyProfiles.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        familyProfiles.forEach { member ->
                            val isActive = member.id == profile.activeFamilyProfileId
                            FilterChip(
                                selected = isActive,
                                onClick = { onSwitchFamilyProfile(member) },
                                label = {
                                    Text(
                                        text = "${member.relationLabel} · ${member.displayTitle}",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                trailingIcon = if (familyProfiles.size > 1) {
                                    {
                                        IconButton(
                                            onClick = { onDeleteFamilyProfile(member.id) },
                                            modifier = Modifier
                                                .size(20.dp)
                                                .testTag("profile_delete_member_${member.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Remove ${member.displayTitle}",
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isActive,
                                    borderColor = MaterialTheme.colorScheme.outline,
                                    selectedBorderColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("profile_family_chip_${member.id}")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { onOpenSetupWizard(true) },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("profile_add_family_member_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonAdd,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.profile_add_family_member),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { onOpenSetupWizard(false) },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("profile_open_onboarding_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.profile_setup_wizard),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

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

            // Trikala Sandhya Reminders Card
            PaperCard(modifier = Modifier.testTag("profile_reminders_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.profile_section_reminders),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.profile_reminders_toggle_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.profile_reminders_toggle_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.sandhyaRemindersEnabled,
                        onCheckedChange = onToggleSandhyaReminders,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("profile_sandhya_reminders_switch")
                    )
                }

                if (profile.sandhyaRemindersEnabled && !canScheduleExactAlarms) {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Using approximate timing (Exact Alarm off)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onOpenExactAlarmSettings,
                            modifier = Modifier.testTag("profile_exact_alarm_settings_button")
                        ) {
                            Text(
                                text = "Allow Exact",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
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
                            .heightIn(min = 48.dp)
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
                            .heightIn(min = 48.dp)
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

                ProfileTextField(
                    label = stringResource(R.string.profile_name_iast),
                    value = nameIast,
                    onValueChange = { nameIast = it },
                    trailingIcon = {
                        IconButton(
                            onClick = { nameDev = DevanagariTransliterator.transliterate(nameIast) },
                            modifier = Modifier.testTag("profile_transliterate_name_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Translate,
                                contentDescription = stringResource(R.string.profile_transliterate_hint),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    testTag = "profile_name_iast_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileTextField(
                    label = stringResource(R.string.profile_name_dev),
                    value = nameDev,
                    onValueChange = { nameDev = it },
                    testTag = "profile_name_dev_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileTextField(
                        label = stringResource(R.string.profile_suffix_dev),
                        value = suffixDev,
                        onValueChange = { suffixDev = it },
                        testTag = "profile_suffix_dev_input",
                        modifier = Modifier.weight(1f)
                    )
                    ProfileTextField(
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
                            .heightIn(min = 48.dp)
                            .testTag("profile_gotra_directory_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Search Gotra",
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
                            .heightIn(min = 48.dp)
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
                ProfileTextField(
                    label = stringResource(R.string.profile_veda_dev),
                    value = vedaDev,
                    onValueChange = { vedaDev = it },
                    testTag = "profile_veda_dev_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileTextField(
                    label = stringResource(R.string.profile_veda_iast),
                    value = vedaIast,
                    onValueChange = { vedaIast = it },
                    testTag = "profile_veda_iast_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileTextField(
                    label = stringResource(R.string.profile_gotra_dev),
                    value = gotraDev,
                    onValueChange = { gotraDev = it },
                    testTag = "profile_gotra_dev_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileTextField(
                    label = stringResource(R.string.profile_gotra_iast),
                    value = gotraIast,
                    onValueChange = { gotraIast = it },
                    testTag = "profile_gotra_iast_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileTextField(
                    label = stringResource(R.string.profile_pravara_dev),
                    value = pravaraDev,
                    onValueChange = { pravaraDev = it },
                    testTag = "profile_pravara_dev_input",
                    singleLine = false
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileTextField(
                    label = stringResource(R.string.profile_pravara_iast),
                    value = pravaraIast,
                    onValueChange = { pravaraIast = it },
                    testTag = "profile_pravara_iast_input",
                    singleLine = false
                )
            }

            // Two-Way Janma Details Card (Manual Select OR Offline Birth-Chart Calculation)
            PaperCard {
                Text(
                    text = stringResource(R.string.profile_section_janma),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                TwoWayJanmaEditor(
                    rashiDev = rashiDev,
                    rashiIast = rashiIast,
                    nakshatraDev = nakshatraDev,
                    nakshatraIast = nakshatraIast,
                    nakshatraPada = nakshatraPada,
                    lagnaDev = lagnaDev,
                    lagnaIast = lagnaIast,
                    initialMode = if (rashiDev.isNotBlank() || nakshatraDev.isNotBlank()) {
                        JanmaInputMode.MANUAL
                    } else {
                        JanmaInputMode.CALCULATE
                    },
                    onUpdateJanma = { rD, rI, nD, nI, pada, lD, lI, _, _, _ ->
                        rashiDev = rD
                        rashiIast = rI
                        nakshatraDev = nD
                        nakshatraIast = nI
                        nakshatraPada = pada
                        lagnaDev = lD
                        lagnaIast = lI
                    },
                    onGeocodeBirthPlace = onGeocodeBirthPlace
                )
            }

            // Save Button
            Button(
                onClick = {
                    onSaveProfile(
                        profile.copy(
                            relationLabel = relationLabel.trim().ifBlank { "Self" },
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
                            janmaNakshatraPada = nakshatraPada,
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

            // Backup & Restore (JSON via SAF) Card
            PaperCard(modifier = Modifier.testTag("profile_backup_card")) {
                Text(
                    text = stringResource(R.string.profile_section_backup),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.profile_backup_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onExportBackup,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("profile_backup_export_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Upload,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.profile_backup_export),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedButton(
                        onClick = onRestoreBackup,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("profile_backup_restore_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.profile_backup_restore))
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
                showGotraSheet = false
            },
            onChooseCustom = {
                showGotraSheet = false
                onShowMessage("Edit Gotra and Pravara directly in the fields below")
            },
            onDismiss = { showGotraSheet = false }
        )
    }

    if (showVedaSheet) {
        BilingualTermSheet(
            title = "Select Veda & Sutra",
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
