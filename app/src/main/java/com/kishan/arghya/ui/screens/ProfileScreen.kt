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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kishan.arghya.R
import com.kishan.arghya.data.local.LineageCatalog
import com.kishan.arghya.data.model.AppThemeMode
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.LocationMode
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.BirthChartCalculator
import com.kishan.arghya.domain.BirthPlaceCity
import com.kishan.arghya.domain.DevanagariTransliterator
import com.kishan.arghya.domain.IndicLanguage
import com.kishan.arghya.domain.IndicScriptFamily
import com.kishan.arghya.domain.IndicScriptTransliterator
import com.kishan.arghya.domain.LocalAppLanguage
import com.kishan.arghya.domain.LocalAppStrings
import com.kishan.arghya.domain.TeluguTransliterator
import com.kishan.arghya.ui.components.CascadingVedaSelector
import com.kishan.arghya.ui.components.InlineSankalpaPreviewCard
import com.kishan.arghya.ui.components.JanmaBirthInputs
import com.kishan.arghya.ui.components.JanmaInputMode
import com.kishan.arghya.ui.components.LanguageChip
import com.kishan.arghya.ui.components.ManuscriptEmptyIllustration
import com.kishan.arghya.ui.components.PaperCard
import com.kishan.arghya.ui.components.ProfileTextField
import com.kishan.arghya.ui.components.ScriptTogglePill
import com.kishan.arghya.ui.components.SearchableGotraSheet
import com.kishan.arghya.ui.components.TwoWayJanmaEditor
import com.kishan.arghya.ui.theme.TeluguSerifFont
import com.kishan.arghya.ui.theme.resolveIsDarkTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    familyProfiles: List<FamilyProfileEntity>,
    currentCity: CityKshetra,
    sunriseEpochMillis: Long,
    sunsetEpochMillis: Long,
    lineageCatalog: LineageCatalog,
    canScheduleExactAlarms: Boolean,
    onSaveProfile: (UserProfile) -> Unit,
    onSwitchFamilyProfile: (FamilyProfileEntity) -> Unit,
    onDeleteFamilyProfile: (Long) -> Unit,
    onOpenSetupWizard: (addNewMember: Boolean) -> Unit,
    onGeocodeBirthPlace: suspend (String) -> BirthPlaceCity?,
    onThemeChange: (AppThemeMode) -> Unit,
    onAmoledChange: (Boolean) -> Unit,
    onScriptChange: (ScriptMode) -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onToggleBilingual: (Boolean) -> Unit,
    onUpdateNotificationSettings: (UserProfile) -> Unit,
    onSendTestNotification: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onRequestGps: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Scope all editable form fields strictly to activeFamilyProfileId so unrelated
    // DataStore updates (theme/script/notifications) never wipe in-progress edits.
    val stateKey = profile.activeFamilyProfileId

    var relationLabel by remember(stateKey) { mutableStateOf(profile.relationLabel) }
    var nameDev by remember(stateKey) { mutableStateOf(profile.nameDevanagari) }
    var nameTel by remember(stateKey) { mutableStateOf(profile.nameTelugu) }
    var nameIast by remember(stateKey) { mutableStateOf(profile.nameIast) }
    var manualAgeText by remember(stateKey) { mutableStateOf(profile.ageYears?.toString().orEmpty()) }
    var suffixDev by remember(stateKey) { mutableStateOf(profile.suffixDevanagari) }
    var suffixIast by remember(stateKey) { mutableStateOf(profile.suffixIast) }

    var vedaCategory by remember(stateKey) { mutableStateOf(profile.vedaCategory.ifBlank { UserProfile.DEFAULT_VEDA_CATEGORY }) }
    var vedaDev by remember(stateKey) { mutableStateOf(profile.vedaShakhaDevanagari) }
    var vedaIast by remember(stateKey) { mutableStateOf(profile.vedaShakhaIast) }
    var gotraDev by remember(stateKey) { mutableStateOf(profile.gotraDevanagari) }
    var gotraIast by remember(stateKey) { mutableStateOf(profile.gotraIast) }
    var pravaraDev by remember(stateKey) { mutableStateOf(profile.pravaraDevanagari) }
    var pravaraIast by remember(stateKey) { mutableStateOf(profile.pravaraIast) }

    var nakshatraDev by remember(stateKey) { mutableStateOf(profile.janmaNakshatraDevanagari) }
    var nakshatraIast by remember(stateKey) { mutableStateOf(profile.janmaNakshatraIast) }
    var nakshatraPada by remember(stateKey) { mutableIntStateOf(profile.janmaNakshatraPada) }
    var rashiDev by remember(stateKey) { mutableStateOf(profile.janmaRashiDevanagari) }
    var rashiIast by remember(stateKey) { mutableStateOf(profile.janmaRashiIast) }
    var lagnaDev by remember(stateKey) { mutableStateOf(profile.janmaLagnaDevanagari) }
    var lagnaIast by remember(stateKey) { mutableStateOf(profile.janmaLagnaIast) }
    var birthInputs by remember(stateKey) {
        mutableStateOf(
            JanmaBirthInputs(
                birthDateIso = profile.birthDateIso,
                birthTime24 = profile.birthTime24,
                birthPlaceName = profile.birthPlaceName,
                birthLat = profile.birthLat,
                birthLng = profile.birthLng,
                birthTimezoneId = profile.birthTimezoneId
            )
        )
    }
    var janmaMode by remember(stateKey) {
        mutableStateOf(
            if (profile.birthDateIso.isNotBlank() || (profile.janmaRashiDevanagari.isBlank() && profile.janmaNakshatraDevanagari.isBlank())) {
                JanmaInputMode.CALCULATE
            } else {
                JanmaInputMode.MANUAL
            }
        )
    }

    var showGotraSheet by remember { mutableStateOf(false) }
    val strings = LocalAppStrings.current
    val appLanguage = LocalAppLanguage.current
    val savedMsg = strings.profileSaved
    val autoAge = remember(birthInputs.birthDateIso) {
        UserProfile.computeAgeFromDob(birthInputs.birthDateIso)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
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
                text = strings.profileTitle,
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = appLanguage.fontFamily),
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
                        text = strings.familyProfilesTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = appLanguage.fontFamily),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.familySubtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = appLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (familyProfiles.isEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ManuscriptEmptyIllustration(modifier = Modifier.size(72.dp))
                        Text(
                            text = "No saved profiles yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(
                            onClick = { onOpenSetupWizard(false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("profile_empty_create_button")
                        ) {
                            Text("Create Profile")
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                                .minimumInteractiveComponentSize()
                                                .testTag("profile_delete_member_${member.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Remove ${member.displayTitle}",
                                                modifier = Modifier.size(16.dp)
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
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_family_chip_${member.id}")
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
                            text = strings.addMember,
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
                            text = strings.setupWizard,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Appearance & Script Card
            PaperCard {
                Text(
                    text = strings.appearanceTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = appLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeOptionChip(
                        label = strings.themeWarmPaper,
                        icon = Icons.Outlined.LightMode,
                        selected = profile.themeMode == AppThemeMode.LIGHT,
                        onClick = { onThemeChange(AppThemeMode.LIGHT) },
                        modifier = Modifier.testTag("theme_mode_light")
                    )
                    ThemeOptionChip(
                        label = strings.themeSandalwood,
                        icon = Icons.Outlined.DarkMode,
                        selected = profile.themeMode == AppThemeMode.DARK,
                        onClick = { onThemeChange(AppThemeMode.DARK) },
                        modifier = Modifier.testTag("theme_mode_dark")
                    )
                    ThemeOptionChip(
                        label = strings.themeAutoTwilight,
                        icon = Icons.Outlined.WbTwilight,
                        selected = profile.themeMode == AppThemeMode.AUTO_TWILIGHT,
                        onClick = { onThemeChange(AppThemeMode.AUTO_TWILIGHT) },
                        modifier = Modifier.testTag("theme_mode_auto_twilight")
                    )
                    ThemeOptionChip(
                        label = strings.themeSystem,
                        icon = Icons.Outlined.PhoneAndroid,
                        selected = profile.themeMode == AppThemeMode.SYSTEM,
                        onClick = { onThemeChange(AppThemeMode.SYSTEM) },
                        modifier = Modifier.testTag("theme_mode_system")
                    )
                }

                if (profile.themeMode == AppThemeMode.AUTO_TWILIGHT) {
                    val isCurrentlyDark = resolveIsDarkTheme(
                        themeMode = AppThemeMode.AUTO_TWILIGHT,
                        isSystemDark = isSystemInDarkTheme(),
                        sunriseEpochMillis = sunriseEpochMillis,
                        sunsetEpochMillis = sunsetEpochMillis,
                        nowEpochMillis = System.currentTimeMillis()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isCurrentlyDark) {
                            "Between sunset and sunrise · currently using ${if (profile.amoledTrueBlack) "AMOLED True-Black" else "Sandalwood Dark"}"
                        } else {
                            "Daylight hours · currently using Warm Paper"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.amoledTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = appLanguage.fontFamily),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.amoledSubtitle,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = appLanguage.fontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.amoledTrueBlack,
                        onCheckedChange = onAmoledChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("profile_amoled_switch")
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outline
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.primaryScriptLabel,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = appLanguage.fontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    ScriptTogglePill(
                        scriptMode = profile.scriptMode,
                        onSelect = onScriptChange
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outline
                )
                val selectedIndicLanguage = remember(profile.preferredLanguageCode) {
                    IndicLanguage.fromCode(profile.preferredLanguageCode)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.languageAndScriptTitle,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = appLanguage.fontFamily),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${selectedIndicLanguage.englishName} · ${selectedIndicLanguage.scriptLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    LanguageChip(
                        selectedLanguage = selectedIndicLanguage,
                        onClick = onOpenLanguagePicker
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.sideBySideIastTitle,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = appLanguage.fontFamily),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.sideBySideIastSubtitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = appLanguage.fontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.showBilingualSideBySide,
                        onCheckedChange = onToggleBilingual,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("profile_bilingual_switch")
                    )
                }
            }

            // Expanded Notification Settings Card (Sandhya, Brahma, Abhijit, Rahu Kaal, Vrata + Lead Time + Test)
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
                        text = strings.notificationsTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = appLanguage.fontFamily),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                NotificationToggleBlock(
                    title = strings.remindersSandhya,
                    subtitle = stringResource(R.string.notif_sandhya_subtitle),
                    checked = profile.sandhyaRemindersEnabled,
                    leadMinutes = profile.sandhyaLeadMinutes,
                    onCheckedChange = { enabled ->
                        onUpdateNotificationSettings(profile.copy(sandhyaRemindersEnabled = enabled))
                    },
                    onLeadChange = { mins ->
                        onUpdateNotificationSettings(profile.copy(sandhyaLeadMinutes = mins))
                    },
                    switchTag = "profile_sandhya_reminders_switch",
                    leadTagPrefix = "notif_sandhya_lead"
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline)

                NotificationToggleBlock(
                    title = strings.remindersBrahma,
                    subtitle = stringResource(R.string.notif_brahma_subtitle),
                    checked = profile.brahmaMuhurtaEnabled,
                    leadMinutes = profile.brahmaMuhurtaLeadMinutes,
                    onCheckedChange = { enabled ->
                        onUpdateNotificationSettings(profile.copy(brahmaMuhurtaEnabled = enabled))
                    },
                    onLeadChange = { mins ->
                        onUpdateNotificationSettings(profile.copy(brahmaMuhurtaLeadMinutes = mins))
                    },
                    switchTag = "profile_brahma_reminders_switch",
                    leadTagPrefix = "notif_brahma_lead"
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline)

                NotificationToggleBlock(
                    title = strings.remindersAbhijit,
                    subtitle = stringResource(R.string.notif_abhijit_subtitle),
                    checked = profile.abhijitMuhurtaEnabled,
                    leadMinutes = profile.abhijitLeadMinutes,
                    onCheckedChange = { enabled ->
                        onUpdateNotificationSettings(profile.copy(abhijitMuhurtaEnabled = enabled))
                    },
                    onLeadChange = { mins ->
                        onUpdateNotificationSettings(profile.copy(abhijitLeadMinutes = mins))
                    },
                    switchTag = "profile_abhijit_reminders_switch",
                    leadTagPrefix = "notif_abhijit_lead"
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline)

                NotificationToggleBlock(
                    title = strings.remindersRahu,
                    subtitle = stringResource(R.string.notif_rahu_subtitle),
                    checked = profile.rahuKaalEnabled,
                    leadMinutes = profile.rahuKaalLeadMinutes,
                    onCheckedChange = { enabled ->
                        onUpdateNotificationSettings(profile.copy(rahuKaalEnabled = enabled))
                    },
                    onLeadChange = { mins ->
                        onUpdateNotificationSettings(profile.copy(rahuKaalLeadMinutes = mins))
                    },
                    switchTag = "profile_rahu_reminders_switch",
                    leadTagPrefix = "notif_rahu_lead"
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline)

                // Vrata Alerts (Evening before + Morning of)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.remindersVrata,
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = appLanguage.fontFamily),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.notif_vrata_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.vrataAlertsEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateNotificationSettings(profile.copy(vrataAlertsEnabled = enabled))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("profile_vrata_reminders_switch")
                    )
                }

                if (profile.vrataAlertsEnabled) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = profile.vrataEveningAlertEnabled,
                            onClick = {
                                onUpdateNotificationSettings(
                                    profile.copy(vrataEveningAlertEnabled = !profile.vrataEveningAlertEnabled)
                                )
                            },
                            label = { Text(stringResource(R.string.notif_vrata_evening), style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("notif_vrata_evening_chip")
                        )
                        FilterChip(
                            selected = profile.vrataMorningAlertEnabled,
                            onClick = {
                                onUpdateNotificationSettings(
                                    profile.copy(vrataMorningAlertEnabled = !profile.vrataMorningAlertEnabled)
                                )
                            },
                            label = { Text(stringResource(R.string.notif_vrata_morning), style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("notif_vrata_morning_chip")
                        )
                    }
                }

                if (profile.hasAnyReminderEnabled && !canScheduleExactAlarms) {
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
                            text = stringResource(R.string.notif_exact_alarm_note),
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

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onSendTestNotification,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("profile_send_test_notification_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.sendTestNotification,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Location & Kshetra Card
            PaperCard {
                val localizedCityName = remember(currentCity, appLanguage) {
                    if (appLanguage.scriptFamily == IndicScriptFamily.LATIN_IAST) {
                        currentCity.displayName
                    } else {
                        IndicScriptTransliterator.render(currentCity.displayNameDevanagari, currentCity.displayName, appLanguage)
                    }
                }
                val localizedKshetra = remember(currentCity, appLanguage) {
                    IndicScriptTransliterator.render(currentCity.kshetraDevanagari, currentCity.displayName, appLanguage)
                }
                Text(
                    text = strings.locationKshetraTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = appLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (appLanguage.scriptFamily == IndicScriptFamily.LATIN_IAST) {
                        currentCity.displayName
                    } else {
                        "${currentCity.displayName} ($localizedCityName)"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = appLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = localizedKshetra,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = appLanguage.fontFamily),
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
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.selectCity, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                        Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.useDeviceGps, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Personal Identity Card (Live English -> Devanagari & Telugu + Age)
            PaperCard {
                Text(
                    text = strings.personalIdentityTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = appLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                ProfileTextField(
                    label = stringResource(R.string.profile_name_iast),
                    value = nameIast,
                    onValueChange = { next ->
                        nameIast = next
                        nameDev = DevanagariTransliterator.transliterate(next)
                        nameTel = TeluguTransliterator.transliterate(next)
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                nameDev = DevanagariTransliterator.transliterate(nameIast)
                                nameTel = TeluguTransliterator.transliterate(nameIast)
                            },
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
                OutlinedTextField(
                    value = nameTel,
                    onValueChange = { nameTel = it },
                    label = {
                        Text(stringResource(R.string.profile_name_telugu), style = MaterialTheme.typography.labelMedium)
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
                        .testTag("profile_name_tel_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = autoAge?.toString() ?: manualAgeText,
                        onValueChange = { raw -> manualAgeText = raw.filter { it.isDigit() }.take(3) },
                        enabled = autoAge == null,
                        label = { Text(stringResource(R.string.profile_age_label), style = MaterialTheme.typography.labelMedium) },
                        placeholder = { Text(if (autoAge != null) "Auto" else "Age") },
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
                            .weight(0.65f)
                            .testTag("profile_age_input")
                    )
                    ProfileTextField(
                        label = stringResource(R.string.profile_suffix_iast),
                        value = suffixIast,
                        onValueChange = { next ->
                            suffixIast = next
                            suffixDev = DevanagariTransliterator.transliterate(next)
                        },
                        testTag = "profile_suffix_iast_input",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ProfileTextField(
                    label = stringResource(R.string.profile_suffix_dev),
                    value = suffixDev,
                    onValueChange = { suffixDev = it },
                    testTag = "profile_suffix_dev_input"
                )
            }

            // Vedic Lineage Card (Cascading Veda -> Shakha/Sutra + 4-field synced Gotra/Pravara)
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
                OutlinedButton(
                    onClick = { showGotraSheet = true },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("profile_gotra_directory_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.profile_choose_gotra_preset),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                ProfileTextField(
                    label = stringResource(R.string.profile_gotra_iast),
                    value = gotraIast,
                    onValueChange = { next ->
                        gotraIast = next
                        gotraDev = DevanagariTransliterator.transliterate(next)
                    },
                    testTag = "profile_gotra_iast_input"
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
                    label = stringResource(R.string.profile_pravara_iast),
                    value = pravaraIast,
                    onValueChange = { next ->
                        pravaraIast = next
                        pravaraDev = DevanagariTransliterator.transliterate(next)
                    },
                    testTag = "profile_pravara_iast_input",
                    singleLine = false
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileTextField(
                    label = stringResource(R.string.profile_pravara_dev),
                    value = pravaraDev,
                    onValueChange = { pravaraDev = it },
                    testTag = "profile_pravara_dev_input",
                    singleLine = false
                )
                Spacer(modifier = Modifier.height(14.dp))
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

            // Two-Way Janma Details Card (Persisted, Auto-saves on Calculate)
            PaperCard {
                Text(
                    text = strings.janmaDetailsTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = appLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                fun buildUpdatedProfile(
                    rD: String,
                    rI: String,
                    nD: String,
                    nI: String,
                    pada: Int,
                    lD: String,
                    lI: String,
                    bInputs: JanmaBirthInputs
                ): UserProfile = profile.copy(
                    relationLabel = relationLabel.trim().ifBlank { "Self" },
                    nameDevanagari = nameDev.trim(),
                    nameTelugu = nameTel.trim(),
                    nameIast = nameIast.trim(),
                    ageYears = UserProfile.computeAgeFromDob(bInputs.birthDateIso)
                        ?: manualAgeText.toIntOrNull()?.coerceIn(0, 130),
                    suffixDevanagari = suffixDev.trim(),
                    suffixIast = suffixIast.trim(),
                    vedaCategory = vedaCategory.ifBlank { UserProfile.DEFAULT_VEDA_CATEGORY },
                    vedaShakhaDevanagari = vedaDev.trim(),
                    vedaShakhaIast = vedaIast.trim(),
                    gotraDevanagari = gotraDev.trim(),
                    gotraIast = gotraIast.trim(),
                    pravaraDevanagari = pravaraDev.trim(),
                    pravaraIast = pravaraIast.trim(),
                    janmaNakshatraDevanagari = nD.trim(),
                    janmaNakshatraIast = nI.trim(),
                    janmaNakshatraPada = pada,
                    janmaRashiDevanagari = rD.trim(),
                    janmaRashiIast = rI.trim(),
                    janmaLagnaDevanagari = lD.trim(),
                    janmaLagnaIast = lI.trim(),
                    birthDateIso = bInputs.birthDateIso,
                    birthTime24 = bInputs.birthTime24,
                    birthPlaceName = bInputs.birthPlaceName,
                    birthLat = bInputs.birthLat,
                    birthLng = bInputs.birthLng,
                    birthTimezoneId = bInputs.birthTimezoneId
                )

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
                    stateKey = stateKey,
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
                        // Auto-save immediately when user calculates or picks Janma details
                        onSaveProfile(buildUpdatedProfile(rD, rI, nD, nI, pada, lD, lI, updatedBirth))
                    },
                    onGeocodeBirthPlace = onGeocodeBirthPlace
                )
            }

            // Save Button (also computes Janma chart if in Calculate mode with birth date entered)
            Button(
                onClick = {
                    var finalRD = rashiDev
                    var finalRI = rashiIast
                    var finalND = nakshatraDev
                    var finalNI = nakshatraIast
                    var finalPada = nakshatraPada
                    var finalLD = lagnaDev
                    var finalLI = lagnaIast

                    if (janmaMode == JanmaInputMode.CALCULATE && birthInputs.birthDateIso.isNotBlank() && birthInputs.birthTimezoneId.isNotBlank()) {
                        val dParts = birthInputs.birthDateIso.split("-")
                        val tParts = birthInputs.birthTime24.split(":")
                        if (dParts.size == 3 && tParts.size >= 2) {
                            val chart = BirthChartCalculator.calculate(
                                year = dParts[0].toIntOrNull() ?: 1995,
                                month1Based = dParts[1].toIntOrNull() ?: 1,
                                dayOfMonth = dParts[2].toIntOrNull() ?: 15,
                                hour24 = tParts[0].toIntOrNull() ?: 6,
                                minute = tParts[1].toIntOrNull() ?: 30,
                                latitude = birthInputs.birthLat,
                                longitude = birthInputs.birthLng,
                                timeZoneId = birthInputs.birthTimezoneId
                            )
                            finalRD = chart.rashi.devanagari
                            finalRI = chart.rashi.iast
                            finalND = chart.nakshatra.devanagari
                            finalNI = chart.nakshatra.iast
                            finalPada = chart.nakshatraPada
                            finalLD = chart.lagna.devanagari
                            finalLI = chart.lagna.iast
                            rashiDev = finalRD
                            rashiIast = finalRI
                            nakshatraDev = finalND
                            nakshatraIast = finalNI
                            nakshatraPada = finalPada
                            lagnaDev = finalLD
                            lagnaIast = finalLI
                        }
                    }

                    onSaveProfile(
                        profile.copy(
                            relationLabel = relationLabel.trim().ifBlank { "Self" },
                            nameDevanagari = nameDev.trim(),
                            nameTelugu = nameTel.trim(),
                            nameIast = nameIast.trim(),
                            ageYears = UserProfile.computeAgeFromDob(birthInputs.birthDateIso)
                                ?: manualAgeText.toIntOrNull()?.coerceIn(0, 130),
                            suffixDevanagari = suffixDev.trim(),
                            suffixIast = suffixIast.trim(),
                            vedaCategory = vedaCategory.ifBlank { UserProfile.DEFAULT_VEDA_CATEGORY },
                            vedaShakhaDevanagari = vedaDev.trim(),
                            vedaShakhaIast = vedaIast.trim(),
                            gotraDevanagari = gotraDev.trim(),
                            gotraIast = gotraIast.trim(),
                            pravaraDevanagari = pravaraDev.trim(),
                            pravaraIast = pravaraIast.trim(),
                            janmaNakshatraDevanagari = finalND.trim(),
                            janmaNakshatraIast = finalNI.trim(),
                            janmaNakshatraPada = finalPada,
                            janmaRashiDevanagari = finalRD.trim(),
                            janmaRashiIast = finalRI.trim(),
                            janmaLagnaDevanagari = finalLD.trim(),
                            janmaLagnaIast = finalLI.trim(),
                            birthDateIso = birthInputs.birthDateIso,
                            birthTime24 = birthInputs.birthTime24,
                            birthPlaceName = birthInputs.birthPlaceName,
                            birthLat = birthInputs.birthLat,
                            birthLng = birthInputs.birthLng,
                            birthTimezoneId = birthInputs.birthTimezoneId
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
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = strings.saveProfileButton, style = MaterialTheme.typography.titleSmall.copy(fontFamily = appLanguage.fontFamily))
            }

            // Backup & Restore (JSON via SAF) Card
            PaperCard(modifier = Modifier.testTag("profile_backup_card")) {
                Text(
                    text = strings.backupRestoreTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = appLanguage.fontFamily),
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
                            text = strings.exportJson,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.restoreJson,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotificationToggleBlock(
    title: String,
    subtitle: String,
    checked: Boolean,
    leadMinutes: Int,
    onCheckedChange: (Boolean) -> Unit,
    onLeadChange: (Int) -> Unit,
    switchTag: String,
    leadTagPrefix: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag(switchTag)
            )
        }
        if (checked) {
            val strings = LocalAppStrings.current
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                UserProfile.LEAD_MINUTE_OPTIONS.forEach { mins ->
                    val label = strings.minBefore(mins)
                    FilterChip(
                        selected = leadMinutes == mins,
                        onClick = { onLeadChange(mins) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = leadMinutes == mins,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${leadTagPrefix}_$mins")
                    )
                }
            }
        }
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
        modifier = modifier.heightIn(min = 48.dp)
    )
}
