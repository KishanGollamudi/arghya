package com.kishan.arghya.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kishan.arghya.R
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.MuhurtaKaala
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.SandhyaPeriod
import com.kishan.arghya.data.model.SandhyaWindow
import com.kishan.arghya.data.model.SankalpaResult
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.TimeWindow
import com.kishan.arghya.data.model.WindowStatus
import com.kishan.arghya.domain.IndicLanguage
import com.kishan.arghya.ui.components.FamilyProfileSwitcherSheet
import com.kishan.arghya.ui.components.LanguageChip
import com.kishan.arghya.ui.components.PaperCard
import com.kishan.arghya.ui.components.ScriptTogglePill
import com.kishan.arghya.ui.components.SolarArcCanvas
import com.kishan.arghya.ui.theme.DevanagariSerifFont
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults

@Composable
fun TodayScreen(
    panchang: PanchangInfo,
    sankalpa: SankalpaResult,
    scriptMode: ScriptMode,
    preferredLanguage: IndicLanguage,
    activeProfileName: String,
    familyProfiles: List<FamilyProfileEntity>,
    activeFamilyProfileId: Long,
    onSwitchFamilyProfile: (FamilyProfileEntity) -> Unit,
    onManageProfiles: () -> Unit,
    onSelectScript: (ScriptMode) -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onSelectSandhyaPeriod: (SandhyaPeriod) -> Unit,
    onOpenCityPicker: () -> Unit,
    onOpenFullSankalpa: () -> Unit,
    onOpenPratahSandhya: () -> Unit,
    onOpenSayamSandhya: () -> Unit,
    onOpenMudraGuide: () -> Unit,
    onOpenYagnopavita: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var sankalpaExpanded by rememberSaveable { mutableStateOf(false) }
    var muhurtaExpanded by rememberSaveable { mutableStateOf(false) }
    var vrataExpanded by rememberSaveable { mutableStateOf(false) }
    var panchangExpanded by rememberSaveable { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }

    val clipboard = LocalClipboardManager.current
    val copiedMsg = stringResource(R.string.today_sankalpa_copied)
    val nowMillis = System.currentTimeMillis()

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
                .padding(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Calm focused header: Brand + Profile Avatar Switcher Pill + Location Pill + Tithi strip
            TodayHeader(
                panchang = panchang,
                scriptMode = scriptMode,
                preferredLanguage = preferredLanguage,
                activeProfileName = activeProfileName,
                onOpenProfileSwitcher = { showProfileSheet = true },
                onOpenCityPicker = onOpenCityPicker,
                onOpenLanguagePicker = onOpenLanguagePicker
            )

            // 2. Trikala Sandhya Hero Card with serene Solar Arc & countdown
            TrikalaSandhyaHeroCard(
                panchang = panchang,
                selectedPeriod = sankalpa.period,
                scriptMode = scriptMode,
                nowEpochMillis = nowMillis,
                onSelectPeriod = onSelectSandhyaPeriod,
                onOpenPratahSandhya = onOpenPratahSandhya,
                onOpenSayamSandhya = onOpenSayamSandhya
            )

            // 3. 1-Tap Daily Sankalpa Card
            SankalpaCard(
                sankalpa = sankalpa,
                scriptMode = scriptMode,
                expanded = sankalpaExpanded,
                onToggleExpand = { sankalpaExpanded = !sankalpaExpanded },
                onSelectScript = onSelectScript,
                onCopy = {
                    clipboard.setText(AnnotatedString(sankalpa.fullText(scriptMode)))
                    onShowMessage(copiedMsg)
                },
                onOpenFullScreen = onOpenFullSankalpa
            )

            // 4. Progressive Disclosure: Expandable Vrata / Upakarma Notes (when applicable)
            if (panchang.vrataAlert != null || panchang.isShravanaPurnima) {
                ExpandableVrataCard(
                    panchang = panchang,
                    scriptMode = scriptMode,
                    expanded = vrataExpanded,
                    onToggleExpand = { vrataExpanded = !vrataExpanded },
                    onOpenYagnopavita = onOpenYagnopavita
                )
            }

            // 5. Progressive Disclosure: Expandable Muhurta & Kaala Card
            ExpandableMuhurtaCard(
                muhurtaKaala = panchang.muhurtaKaala,
                scriptMode = scriptMode,
                expanded = muhurtaExpanded,
                onToggleExpand = { muhurtaExpanded = !muhurtaExpanded }
            )

            // 6. Progressive Disclosure: Expandable Full Panchangam Grid
            ExpandablePanchangCard(
                panchang = panchang,
                scriptMode = scriptMode,
                expanded = panchangExpanded,
                onToggleExpand = { panchangExpanded = !panchangExpanded }
            )

            // 7. Compact Guided Yagnopavita Dharana & Mudra Guide quick-access cards
            MudraGuideQuickCard(
                scriptMode = scriptMode,
                onOpenMudraGuide = onOpenMudraGuide
            )

            YagnopavitaQuickCard(
                isUpakarmaDay = panchang.isShravanaPurnima,
                scriptMode = scriptMode,
                onOpenYagnopavita = onOpenYagnopavita
            )
        }
    }

    if (showProfileSheet) {
        FamilyProfileSwitcherSheet(
            familyProfiles = familyProfiles,
            activeFamilyProfileId = activeFamilyProfileId,
            onSelectProfile = onSwitchFamilyProfile,
            onManageProfiles = onManageProfiles,
            onDismiss = { showProfileSheet = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TodayHeader(
    panchang: PanchangInfo,
    scriptMode: ScriptMode,
    preferredLanguage: IndicLanguage,
    activeProfileName: String,
    onOpenProfileSwitcher: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onOpenLanguagePicker: () -> Unit
) {
    val cleanDisplay = activeProfileName.trim().ifBlank { "Devotee" }
    val avatarInitial = cleanDisplay.firstOrNull()?.uppercaseChar()?.toString() ?: "D"

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.main_header_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.testTag("main_header_title")
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Tappable Active User Avatar / Name Pill -> opens quick Family Profile Switcher sheet
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenProfileSwitcher)
                    .heightIn(min = 48.dp)
                    .testTag("today_profile_switcher_chip"),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = avatarInitial,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = cleanDisplay,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Location / Kshetra Pill
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenCityPicker)
                    .heightIn(min = 48.dp)
                    .testTag("today_location_chip"),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (panchang.isUsingGps) Icons.Filled.MyLocation else Icons.Outlined.LocationOn,
                        contentDescription = "Change city",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = panchang.city.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            LanguageChip(
                selectedLanguage = preferredLanguage,
                onClick = onOpenLanguagePicker
            )
        }

        // Calm Tithi / Nakshatra / Date strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${panchang.paksha.forScript(scriptMode)} · ${panchang.tithi.forScript(scriptMode)} · ${panchang.nakshatra.forScript(scriptMode)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = panchang.formattedDate,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TrikalaSandhyaHeroCard(
    panchang: PanchangInfo,
    selectedPeriod: SandhyaPeriod,
    scriptMode: ScriptMode,
    nowEpochMillis: Long,
    onSelectPeriod: (SandhyaPeriod) -> Unit,
    onOpenPratahSandhya: () -> Unit,
    onOpenSayamSandhya: () -> Unit
) {
    val heroWindow = panchang.highlightedWindow
    val isEvening = heroWindow.period == SandhyaPeriod.SAYAM || nowEpochMillis >= panchang.solarNoonEpochMillis + 3 * 3_600_000L

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trikala_sandhya_hero_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isActive = heroWindow.status == WindowStatus.ACTIVE
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    ) {
                        Text(
                            text = if (isActive) {
                                stringResource(R.string.today_active_now)
                            } else {
                                stringResource(R.string.today_upcoming)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isActive) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = panchang.statusDetailText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = if (scriptMode == ScriptMode.DEVANAGARI) {
                        heroWindow.period.titleDevanagari
                    } else {
                        heroWindow.period.titleIast
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "${heroWindow.formattedStart} — ${heroWindow.formattedEnd}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                // Monoline Solar Arc showing real-time progress across daylight
                SolarArcCanvas(
                    sunriseEpochMillis = panchang.sunriseEpochMillis,
                    sunsetEpochMillis = panchang.sunsetEpochMillis,
                    nowEpochMillis = nowEpochMillis,
                    modifier = Modifier.padding(top = 4.dp)
                )

                // Solar Anchor Strip: Sunrise · Solar Noon · Sunset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SolarTimeCell(
                        icon = Icons.Outlined.WbTwilight,
                        label = stringResource(R.string.today_sunrise),
                        time = panchang.formattedSunrise,
                        modifier = Modifier.weight(1f)
                    )
                    SolarTimeCell(
                        icon = Icons.Outlined.WbSunny,
                        label = stringResource(R.string.today_solar_noon),
                        time = panchang.formattedSolarNoon,
                        modifier = Modifier.weight(1f)
                    )
                    SolarTimeCell(
                        icon = Icons.Outlined.NightsStay,
                        label = stringResource(R.string.today_sunset),
                        time = panchang.formattedSunset,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // Compact Trikala Sandhya Windows selector
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                panchang.sandhyaWindows.forEach { window ->
                    SandhyaWindowRow(
                        window = window,
                        isSelectedForSankalpa = window.period == selectedPeriod,
                        scriptMode = scriptMode,
                        onClick = { onSelectPeriod(window.period) }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // 1-Tap Launch for Pratah or Sayam Sandhya (auto-highlighted by time of day)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isEvening) {
                    Button(
                        onClick = onOpenPratahSandhya,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("today_start_pratah_button")
                    ) {
                        Text("Start Prātaḥ (20)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onOpenSayamSandhya,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("today_start_sayam_button")
                    ) {
                        Text("Sāyaṃ", maxLines = 1)
                    }
                } else {
                    OutlinedButton(
                        onClick = onOpenPratahSandhya,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("today_start_pratah_button")
                    ) {
                        Text("Prātaḥ", maxLines = 1)
                    }
                    Button(
                        onClick = onOpenSayamSandhya,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("today_start_sayam_button")
                    ) {
                        Text("Start Sāyaṃ (20)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun SolarTimeCell(
    icon: ImageVector,
    label: String,
    time: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = time,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SandhyaWindowRow(
    window: SandhyaWindow,
    isSelectedForSankalpa: Boolean,
    scriptMode: ScriptMode,
    onClick: () -> Unit
) {
    val dotColor = when (window.status) {
        WindowStatus.ACTIVE -> MaterialTheme.colorScheme.primary
        WindowStatus.UPCOMING -> MaterialTheme.colorScheme.secondary
        WindowStatus.COMPLETED -> MaterialTheme.colorScheme.outlineVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(
                if (isSelectedForSankalpa) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("sandhya_window_${window.period.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = if (scriptMode == ScriptMode.DEVANAGARI) {
                window.period.titleDevanagari
            } else {
                window.period.titleIast
            },
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${window.formattedStart} – ${window.formattedEnd}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (window.status == WindowStatus.ACTIVE) FontWeight.SemiBold else FontWeight.Medium,
            color = if (window.status == WindowStatus.ACTIVE) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SankalpaCard(
    sankalpa: SankalpaResult,
    scriptMode: ScriptMode,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onSelectScript: (ScriptMode) -> Unit,
    onCopy: () -> Unit,
    onOpenFullScreen: () -> Unit
) {
    PaperCard(
        modifier = Modifier.testTag("today_sankalpa_card"),
        contentPadding = PaddingValues(16.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.today_sankalpa_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (scriptMode == ScriptMode.DEVANAGARI) {
                        sankalpa.period.titleDevanagari
                    } else {
                        sankalpa.period.titleIast
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            ScriptTogglePill(
                scriptMode = scriptMode,
                onSelect = onSelectScript
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!expanded) {
            Text(
                text = sankalpa.previewText(scriptMode),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = DevanagariSerifFont,
                    lineHeight = 27.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(220)) + fadeIn(),
            exit = shrinkVertically(animationSpec = tween(200)) + fadeOut()
        ) {
            Text(
                text = sankalpa.fullText(scriptMode),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = DevanagariSerifFont,
                    fontSize = 17.sp,
                    lineHeight = 28.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TextButton(
                onClick = onToggleExpand,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("sankalpa_expand_button")
            ) {
                Text(
                    text = stringResource(
                        if (expanded) R.string.today_sankalpa_collapse else R.string.today_sankalpa_expand
                    )
                )
            }

            OutlinedButton(
                onClick = onCopy,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("sankalpa_copy_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = stringResource(R.string.today_sankalpa_copy),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.today_sankalpa_copy),
                    style = MaterialTheme.typography.labelMedium
                )
            }

            OutlinedButton(
                onClick = onOpenFullScreen,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("sankalpa_fullscreen_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.OpenInFull,
                    contentDescription = stringResource(R.string.today_sankalpa_fullscreen),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.today_sankalpa_fullscreen),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun ExpandableVrataCard(
    panchang: PanchangInfo,
    scriptMode: ScriptMode,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenYagnopavita: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "vrata_chevron"
    )
    val vrata = panchang.vrataAlert
    val headline = when {
        panchang.isShravanaPurnima -> stringResource(R.string.yagnopavita_upakarma_badge)
        vrata != null -> vrata.nameForScript(scriptMode)
        else -> "Observance"
    }
    val summary = when {
        panchang.isShravanaPurnima -> "Sacred Upakarma · Tap for ritual guidance"
        vrata != null -> vrata.detailForScript(scriptMode)
        else -> ""
    }

    PaperCard(
        modifier = Modifier.testTag("today_vrata_badge"),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand)
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = DevanagariSerifFont),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (summary.isNotBlank()) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse Vrata notes" else "Expand Vrata notes",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.rotate(rotation)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(220)) + fadeIn(),
            exit = shrinkVertically(animationSpec = tween(200)) + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                vrata?.let {
                    Text(
                        text = "${it.nameForScript(scriptMode)} — ${it.detailForScript(scriptMode)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (panchang.isShravanaPurnima) {
                    OutlinedButton(
                        onClick = onOpenYagnopavita,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("today_upakarma_badge")
                    ) {
                        Text(
                            text = "Open Guided Yagnopavita Dharana",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandableMuhurtaCard(
    muhurtaKaala: MuhurtaKaala,
    scriptMode: ScriptMode,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "muhurta_chevron"
    )
    val summaryText = "Rāhu Kāla ${muhurtaKaala.rahuKaal.formattedStart} · Abhijit ${muhurtaKaala.abhijitMuhurta.formattedStart}"

    PaperCard(
        modifier = Modifier.testTag("today_muhurta_kaala_card"),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand)
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("today_muhurta_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.today_muhurta_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse Muhurta windows" else "Expand Muhurta windows",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.rotate(rotation)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(220)) + fadeIn(),
            exit = shrinkVertically(animationSpec = tween(200)) + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MuhurtaCell(
                        label = if (scriptMode == ScriptMode.DEVANAGARI) "राहु काल" else "Rāhu Kāla",
                        subLabel = if (scriptMode == ScriptMode.DEVANAGARI) "Rahu Kaal" else "Avoid new starts",
                        window = muhurtaKaala.rahuKaal,
                        isAuspicious = false,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("muhurta_rahu_kaal")
                    )
                    MuhurtaCell(
                        label = if (scriptMode == ScriptMode.DEVANAGARI) "यमगण्डम्" else "Yamagaṇḍam",
                        subLabel = if (scriptMode == ScriptMode.DEVANAGARI) "Yamagandam" else "Inauspicious",
                        window = muhurtaKaala.yamagandam,
                        isAuspicious = false,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("muhurta_yamagandam")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MuhurtaCell(
                        label = if (scriptMode == ScriptMode.DEVANAGARI) "गुलिक काल" else "Gulika Kāla",
                        subLabel = if (scriptMode == ScriptMode.DEVANAGARI) "Gulika Kaal" else "Saturn segment",
                        window = muhurtaKaala.gulikaKaal,
                        isAuspicious = false,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("muhurta_gulika_kaal")
                    )
                    MuhurtaCell(
                        label = if (scriptMode == ScriptMode.DEVANAGARI) "अभिजित् मुहूर्त" else "Abhijit Muhūrta",
                        subLabel = if (scriptMode == ScriptMode.DEVANAGARI) "Abhijit · Auspicious" else "Auspicious Noon",
                        window = muhurtaKaala.abhijitMuhurta,
                        isAuspicious = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("muhurta_abhijit")
                    )
                }

                MuhurtaCell(
                    label = if (scriptMode == ScriptMode.DEVANAGARI) "ब्राह्म मुहूर्त" else "Brāhma Muhūrta",
                    subLabel = if (scriptMode == ScriptMode.DEVANAGARI) "Brahma Muhurta · Pre-dawn Japa" else "Sacred pre-dawn window",
                    window = muhurtaKaala.brahmaMuhurta,
                    isAuspicious = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("muhurta_brahma")
                )
            }
        }
    }
}

@Composable
private fun ExpandablePanchangCard(
    panchang: PanchangInfo,
    scriptMode: ScriptMode,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "panchang_chevron"
    )
    val tithiDisplay = buildString {
        append(panchang.tithi.forScript(scriptMode))
        panchang.formattedTithiEnd?.let { endStr ->
            append(" ($endStr)")
        }
    }
    val rows = listOf(
        Pair("संवत्सरः · Samvatsara", panchang.samvatsara.forScript(scriptMode)) to
            Pair("अयनम् · Ayana", panchang.ayana.forScript(scriptMode)),
        Pair("ऋतुः · Ritu", panchang.ritu.forScript(scriptMode)) to
            Pair("मासः · Masa", panchang.masa.forScript(scriptMode)),
        Pair("पक्षः · Paksha", panchang.paksha.forScript(scriptMode)) to
            Pair("तिथिः · Tithi", tithiDisplay),
        Pair("वासरः · Vasara", panchang.vasara.forScript(scriptMode)) to
            Pair("नक्षत्रम् · Nakshatra", panchang.nakshatra.forScript(scriptMode)),
        Pair("योगः · Yoga", panchang.yoga.forScript(scriptMode)) to
            Pair("करणम् · Karana", panchang.karana.forScript(scriptMode))
    )

    PaperCard(
        modifier = Modifier.testTag("today_panchang_card"),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand)
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("today_panchang_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.today_panchang_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${panchang.samvatsara.forScript(scriptMode)} · ${panchang.masa.forScript(scriptMode)} · ${panchang.dataSource.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse Panchangam details" else "Expand Panchangam details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.rotate(rotation)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(220)) + fadeIn(),
            exit = shrinkVertically(animationSpec = tween(200)) + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 14.dp)
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(6.dp))
                rows.forEachIndexed { idx, (left, right) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PanchangCell(label = left.first, value = left.second, modifier = Modifier.weight(1f))
                        PanchangCell(label = right.first, value = right.second, modifier = Modifier.weight(1f))
                    }
                    if (idx < rows.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

@Composable
private fun MudraGuideQuickCard(
    scriptMode: ScriptMode,
    onOpenMudraGuide: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onOpenMudraGuide)
            .testTag("today_mudra_guide_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (scriptMode == ScriptMode.DEVANAGARI) {
                        "गायत्री मुद्राः · 24 + 8 Mudrās"
                    } else {
                        "Gāyatrī Mudrās · 24 Pūrva + 8 Uttara"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = DevanagariSerifFont),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Interactive hand-posture guide, shlokas & practice tracker",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            ) {
                Text(
                    text = "Open",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun YagnopavitaQuickCard(
    isUpakarmaDay: Boolean,
    scriptMode: ScriptMode,
    onOpenYagnopavita: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onOpenYagnopavita)
            .testTag("today_yagnopavita_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (isUpakarmaDay) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (scriptMode == ScriptMode.DEVANAGARI) {
                        "यज्ञोपवीत धारणम् · Yagnopavita"
                    } else {
                        "Yajñopavīta Dhāraṇam"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = DevanagariSerifFont),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isUpakarmaDay) {
                        "Shravana Purnima · Change sacred thread with guided Sankalpa & Japa"
                    } else {
                        "5-step offline guide · Sankalpa, Swara Mantra & Gayatri Japa (10/28/108)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            ) {
                Text(
                    text = "Open",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun MuhurtaCell(
    label: String,
    subLabel: String,
    window: TimeWindow,
    isAuspicious: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        window.isActive && isAuspicious -> MaterialTheme.colorScheme.primary
        window.isActive -> MaterialTheme.colorScheme.secondary
        isAuspicious -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outline
    }
    val containerColor = when {
        window.isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
        isAuspicious -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
        else -> MaterialTheme.colorScheme.background
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = DevanagariSerifFont),
                    color = if (isAuspicious) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (window.isActive) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${window.formattedStart} – ${window.formattedEnd}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PanchangCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = DevanagariSerifFont,
                fontSize = 15.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
