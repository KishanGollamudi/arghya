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
import com.kishan.arghya.domain.IndicScriptFamily
import com.kishan.arghya.domain.IndicScriptTransliterator
import com.kishan.arghya.domain.LocalAppStrings
import com.kishan.arghya.ui.components.FamilyProfileSwitcherSheet
import com.kishan.arghya.ui.components.LanguageChip
import com.kishan.arghya.ui.components.PaperCard
import com.kishan.arghya.ui.components.RitualHubSection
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
    val strings = LocalAppStrings.current
    val copiedMsg = strings.sankalpaCopied
    val nowMillis = System.currentTimeMillis()
    val isEveningHighlighted = panchang.highlightedWindow.period == SandhyaPeriod.SAYAM ||
        nowMillis >= panchang.solarNoonEpochMillis + 3 * 3_600_000L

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
                preferredLanguage = preferredLanguage,
                nowEpochMillis = nowMillis,
                onSelectPeriod = onSelectSandhyaPeriod,
                onOpenPratahSandhya = onOpenPratahSandhya,
                onOpenSayamSandhya = onOpenSayamSandhya
            )

            // 2b. Prominent 2x2 Daily Rituals Hub: Pratah Sandhya, Sayam Sandhya, Yagnopavita & Mudras
            RitualHubSection(
                scriptMode = scriptMode,
                isEveningHighlighted = isEveningHighlighted,
                isUpakarmaDay = panchang.isShravanaPurnima,
                onOpenPratahSandhya = onOpenPratahSandhya,
                onOpenSayamSandhya = onOpenSayamSandhya,
                onOpenYagnopavita = onOpenYagnopavita,
                onOpenMudraGuide = onOpenMudraGuide,
                testTagPrefix = "today"
            )

            // 3. 1-Tap Daily Sankalpa Card
            SankalpaCard(
                sankalpa = sankalpa,
                preferredLanguage = preferredLanguage,
                expanded = sankalpaExpanded,
                onToggleExpand = { sankalpaExpanded = !sankalpaExpanded },
                onOpenLanguagePicker = onOpenLanguagePicker,
                onCopy = {
                    val localized = IndicScriptTransliterator.render(
                        sankalpa.devanagariFull,
                        sankalpa.iastFull,
                        preferredLanguage
                    )
                    clipboard.setText(AnnotatedString(localized))
                    onShowMessage(copiedMsg)
                },
                onOpenFullScreen = onOpenFullSankalpa
            )

            // 4. Progressive Disclosure: Expandable Vrata / Upakarma Notes (when applicable)
            if (panchang.vrataAlert != null || panchang.isShravanaPurnima) {
                ExpandableVrataCard(
                    panchang = panchang,
                    preferredLanguage = preferredLanguage,
                    expanded = vrataExpanded,
                    onToggleExpand = { vrataExpanded = !vrataExpanded },
                    onOpenYagnopavita = onOpenYagnopavita
                )
            }

            // 5. Progressive Disclosure: Expandable Muhurta & Kaala Card
            ExpandableMuhurtaCard(
                muhurtaKaala = panchang.muhurtaKaala,
                preferredLanguage = preferredLanguage,
                expanded = muhurtaExpanded,
                onToggleExpand = { muhurtaExpanded = !muhurtaExpanded }
            )

            // 6. Progressive Disclosure: Expandable Full Panchangam Grid
            ExpandablePanchangCard(
                panchang = panchang,
                preferredLanguage = preferredLanguage,
                expanded = panchangExpanded,
                onToggleExpand = { panchangExpanded = !panchangExpanded }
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
    val strings = LocalAppStrings.current
    val cleanDisplay = activeProfileName.trim().ifBlank { "Devotee" }
    val avatarInitial = cleanDisplay.firstOrNull()?.uppercaseChar()?.toString() ?: "D"

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = strings.appName,
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = preferredLanguage.fontFamily),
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
        val pakshaText = IndicScriptTransliterator.render(panchang.paksha.devanagari, panchang.paksha.iast, preferredLanguage)
        val tithiText = IndicScriptTransliterator.render(panchang.tithi.devanagari, panchang.tithi.iast, preferredLanguage)
        val nakshatraText = IndicScriptTransliterator.render(panchang.nakshatra.devanagari, panchang.nakshatra.iast, preferredLanguage)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$pakshaText · $tithiText · $nakshatraText",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = preferredLanguage.fontFamily),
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
    preferredLanguage: IndicLanguage,
    nowEpochMillis: Long,
    onSelectPeriod: (SandhyaPeriod) -> Unit,
    onOpenPratahSandhya: () -> Unit,
    onOpenSayamSandhya: () -> Unit
) {
    val strings = LocalAppStrings.current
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
                            text = if (isActive) strings.activeNow else strings.upcoming,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = preferredLanguage.fontFamily),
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
                    text = IndicScriptTransliterator.render(
                        heroWindow.period.titleDevanagari,
                        heroWindow.period.titleIast,
                        preferredLanguage
                    ),
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = preferredLanguage.fontFamily),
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
                        label = strings.sunrise,
                        time = panchang.formattedSunrise,
                        modifier = Modifier.weight(1f)
                    )
                    SolarTimeCell(
                        icon = Icons.Outlined.WbSunny,
                        label = strings.solarNoon,
                        time = panchang.formattedSolarNoon,
                        modifier = Modifier.weight(1f)
                    )
                    SolarTimeCell(
                        icon = Icons.Outlined.NightsStay,
                        label = strings.sunset,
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
                        preferredLanguage = preferredLanguage,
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
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("today_start_pratah_button")
                    ) {
                        Text(strings.pratahSandhya, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                        Text(strings.sayamSandhya, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                        Text(strings.pratahSandhya, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = onOpenSayamSandhya,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("today_start_sayam_button")
                    ) {
                        Text(strings.sayamSandhya, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    preferredLanguage: IndicLanguage,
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
            text = IndicScriptTransliterator.render(
                window.period.titleDevanagari,
                window.period.titleIast,
                preferredLanguage
            ),
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = preferredLanguage.fontFamily),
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
    preferredLanguage: IndicLanguage,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onCopy: () -> Unit,
    onOpenFullScreen: () -> Unit
) {
    val strings = LocalAppStrings.current
    val renderedFull = remember(sankalpa, preferredLanguage) {
        IndicScriptTransliterator.render(sankalpa.devanagariFull, sankalpa.iastFull, preferredLanguage)
    }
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
                    text = strings.dailySankalpa,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = preferredLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = IndicScriptTransliterator.render(
                        sankalpa.period.titleDevanagari,
                        sankalpa.period.titleIast,
                        preferredLanguage
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = preferredLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            LanguageChip(
                selectedLanguage = preferredLanguage,
                onClick = onOpenLanguagePicker,
                compact = true
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!expanded) {
            Text(
                text = renderedFull,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = preferredLanguage.fontFamily,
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
                text = renderedFull,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = preferredLanguage.fontFamily,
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
                Text(text = if (expanded) strings.collapse else strings.expandFullMantra)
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
                    contentDescription = strings.copy,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.copy,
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
                    contentDescription = strings.fullScreen,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.fullScreen,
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
    preferredLanguage: IndicLanguage,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenYagnopavita: () -> Unit
) {
    val strings = LocalAppStrings.current
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "vrata_chevron"
    )
    val vrata = panchang.vrataAlert
    val headline = when {
        panchang.isShravanaPurnima -> strings.upakarmaDayBadge
        vrata != null -> IndicScriptTransliterator.render(vrata.nameDevanagari, vrata.nameIast, preferredLanguage)
        else -> strings.observance
    }
    val summary = when {
        panchang.isShravanaPurnima -> strings.upakarmaSummary
        vrata != null -> if (preferredLanguage.scriptFamily == IndicScriptFamily.LATIN_IAST) vrata.detailIast else IndicScriptTransliterator.render(vrata.detailDevanagari, vrata.detailIast, preferredLanguage)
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
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = preferredLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (summary.isNotBlank()) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = preferredLanguage.fontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = if (expanded) strings.collapse else strings.expandFullMantra,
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
                    val vName = IndicScriptTransliterator.render(it.nameDevanagari, it.nameIast, preferredLanguage)
                    val vDetail = if (preferredLanguage.scriptFamily == IndicScriptFamily.LATIN_IAST) it.detailIast else IndicScriptTransliterator.render(it.detailDevanagari, it.detailIast, preferredLanguage)
                    Text(
                        text = "$vName — $vDetail",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = preferredLanguage.fontFamily),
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
                            text = strings.openGuidedYagnopavita,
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
    preferredLanguage: IndicLanguage,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val strings = LocalAppStrings.current
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "muhurta_chevron"
    )
    val summaryText = "${strings.rahuKala} ${muhurtaKaala.rahuKaal.formattedStart} · ${strings.abhijitMuhurta} ${muhurtaKaala.abhijitMuhurta.formattedStart}"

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
                    text = strings.muhurtaKaala,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = preferredLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = preferredLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = if (expanded) strings.collapse else strings.expandFullMantra,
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
                        label = strings.rahuKala,
                        subLabel = strings.avoidNewStarts,
                        window = muhurtaKaala.rahuKaal,
                        isAuspicious = false,
                        language = preferredLanguage,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("muhurta_rahu_kaal")
                    )
                    MuhurtaCell(
                        label = strings.yamagandam,
                        subLabel = strings.inauspicious,
                        window = muhurtaKaala.yamagandam,
                        isAuspicious = false,
                        language = preferredLanguage,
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
                        label = strings.gulikaKala,
                        subLabel = strings.saturnSegment,
                        window = muhurtaKaala.gulikaKaal,
                        isAuspicious = false,
                        language = preferredLanguage,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("muhurta_gulika_kaal")
                    )
                    MuhurtaCell(
                        label = strings.abhijitMuhurta,
                        subLabel = strings.auspiciousNoon,
                        window = muhurtaKaala.abhijitMuhurta,
                        isAuspicious = true,
                        language = preferredLanguage,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("muhurta_abhijit")
                    )
                }

                MuhurtaCell(
                    label = strings.brahmaMuhurta,
                    subLabel = strings.sacredPredawn,
                    window = muhurtaKaala.brahmaMuhurta,
                    isAuspicious = true,
                    language = preferredLanguage,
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
    preferredLanguage: IndicLanguage,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val strings = LocalAppStrings.current
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "panchang_chevron"
    )
    val tithiName = remember(panchang.tithi, preferredLanguage) {
        IndicScriptTransliterator.render(panchang.tithi.devanagari, panchang.tithi.iast, preferredLanguage)
    }
    val tithiEndSubtitle = remember(panchang.formattedTithiEnd, strings) {
        panchang.formattedTithiEnd?.let { strings.localizeEndingTime(it) }
    }
    val renderTerm: (com.kishan.arghya.data.model.BilingualTerm) -> String = { term ->
        IndicScriptTransliterator.render(term.devanagari, term.iast, preferredLanguage)
    }
    val rows = listOf(
        PanchangCellData(
            label = strings.samvatsara,
            value = renderTerm(panchang.samvatsara)
        ) to PanchangCellData(
            label = strings.ayana,
            value = renderTerm(panchang.ayana)
        ),
        PanchangCellData(
            label = strings.ritu,
            value = renderTerm(panchang.ritu)
        ) to PanchangCellData(
            label = strings.masa,
            value = renderTerm(panchang.masa)
        ),
        PanchangCellData(
            label = strings.paksha,
            value = renderTerm(panchang.paksha)
        ) to PanchangCellData(
            label = strings.tithi,
            value = tithiName,
            subtitle = tithiEndSubtitle
        ),
        PanchangCellData(
            label = strings.vasara,
            value = renderTerm(panchang.vasara)
        ) to PanchangCellData(
            label = strings.nakshatra,
            value = renderTerm(panchang.nakshatra)
        ),
        PanchangCellData(
            label = strings.yoga,
            value = renderTerm(panchang.yoga)
        ) to PanchangCellData(
            label = strings.karana,
            value = renderTerm(panchang.karana)
        )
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
                    text = strings.todaysPanchangam,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = preferredLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${renderTerm(panchang.samvatsara)} · ${renderTerm(panchang.masa)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = preferredLanguage.fontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = if (expanded) strings.collapse else strings.expandFullMantra,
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        PanchangCell(
                            data = left,
                            language = preferredLanguage,
                            modifier = Modifier.weight(1f)
                        )
                        PanchangCell(
                            data = right,
                            language = preferredLanguage,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (idx < rows.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

private data class PanchangCellData(
    val label: String,
    val value: String,
    val subtitle: String? = null
)


@Composable
private fun MuhurtaCell(
    label: String,
    subLabel: String,
    window: TimeWindow,
    isAuspicious: Boolean,
    language: IndicLanguage,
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
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = language.fontFamily),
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
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = language.fontFamily),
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
    data: PanchangCellData,
    language: IndicLanguage,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = data.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = data.value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = language.fontFamily,
                fontSize = 15.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        data.subtitle?.let { sub ->
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = language.fontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
