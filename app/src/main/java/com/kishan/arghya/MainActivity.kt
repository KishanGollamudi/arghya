package com.kishan.arghya

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kishan.arghya.alarm.SandhyaAlarmScheduler
import com.kishan.arghya.data.model.LocationMode
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.AppStrings
import com.kishan.arghya.domain.IndicLanguage
import com.kishan.arghya.domain.LocalAppLanguage
import com.kishan.arghya.domain.LocalAppStrings
import com.kishan.arghya.ui.components.CityPickerSheet
import com.kishan.arghya.ui.components.LanguagePickerSheet
import com.kishan.arghya.ui.screens.MudraGuideScreen
import com.kishan.arghya.ui.screens.OnboardingScreen
import com.kishan.arghya.ui.screens.ProfileScreen
import com.kishan.arghya.ui.screens.RitualRunnerScreen
import com.kishan.arghya.ui.screens.SlokaReaderScreen
import com.kishan.arghya.ui.screens.SlokasScreen
import com.kishan.arghya.ui.screens.TodayScreen
import com.kishan.arghya.ui.screens.YagnopavitaScreen
import com.kishan.arghya.ui.theme.ArghyaTheme
import com.kishan.arghya.ui.viewmodel.ArghyaViewModel
import com.kishan.arghya.ui.viewmodel.MainTab
import com.kishan.arghya.ui.viewmodel.ReaderTarget
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SandhyaAlarmScheduler.ensureNotificationChannel(this)
        setContent {
            ArghyaApp()
        }
    }
}

@Composable
fun ArghyaApp(viewModel: ArghyaViewModel = viewModel()) {
    val context = LocalContext.current
    val isProfileLoaded by viewModel.isProfileLoaded.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val familyProfiles by viewModel.familyProfiles.collectAsStateWithLifecycle()
    val showOnboardingOverlay by viewModel.showOnboardingOverlay.collectAsStateWithLifecycle()
    val isAddingFamilyMember by viewModel.isAddingFamilyMember.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val readerTarget by viewModel.readerTarget.collectAsStateWithLifecycle()
    val panchang by viewModel.panchangInfo.collectAsStateWithLifecycle()
    val sankalpa by viewModel.sankalpaResult.collectAsStateWithLifecycle()
    val slokas by viewModel.slokas.collectAsStateWithLifecycle()
    val searchQuery by viewModel.slokaSearchQuery.collectAsStateWithLifecycle()
    val slokaFilter by viewModel.slokaFilter.collectAsStateWithLifecycle()
    val activeSloka by viewModel.activeSloka.collectAsStateWithLifecycle()
    val lineageCatalog by viewModel.lineageCatalog.collectAsStateWithLifecycle()
    val pratahRitual by viewModel.pratahRitual.collectAsStateWithLifecycle()
    val sayamRitual by viewModel.sayamRitual.collectAsStateWithLifecycle()
    val yagnopavitaRitual by viewModel.yagnopavitaRitual.collectAsStateWithLifecycle()
    val mudraCatalog by viewModel.mudraCatalog.collectAsStateWithLifecycle()
    val preferredLanguage = remember(profile.preferredLanguageCode) {
        IndicLanguage.fromCode(profile.preferredLanguageCode)
    }
    val appStrings = remember(preferredLanguage) {
        AppStrings.forLanguage(preferredLanguage)
    }

    var showCityPicker by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var pendingNotificationProfile by remember { mutableStateOf<UserProfile?>(null) }
    var pendingTestNotification by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val customSlokaSavedMsg = stringResource(R.string.slokas_added_confirmation)

    val showToastMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.enableAndRefreshGps()
            showToastMessage("GPS location updated")
        } else {
            showToastMessage("Location permission denied · Using ${panchang.city.displayName}")
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pendingProfile = pendingNotificationProfile
        val wantsTest = pendingTestNotification
        pendingNotificationProfile = null
        pendingTestNotification = false

        if (granted) {
            if (pendingProfile != null) {
                viewModel.updateNotificationSettings(pendingProfile)
                showToastMessage("Reminder preferences updated & scheduled")
            }
            if (wantsTest) {
                val sent = viewModel.sendTestNotification()
                if (sent) showToastMessage("Test notification sent")
            }
        } else {
            if (pendingProfile != null) {
                viewModel.updateNotificationSettings(
                    pendingProfile.copy(
                        sandhyaRemindersEnabled = false,
                        brahmaMuhurtaEnabled = false,
                        abhijitMuhurtaEnabled = false,
                        rahuKaalEnabled = false,
                        vrataAlertsEnabled = false
                    )
                )
            }
            showToastMessage("Notification permission required for alerts")
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackupToUri(uri, showToastMessage)
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importBackupFromUri(uri, showToastMessage)
        }
    }

    val triggerGpsRequest: () -> Unit = {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        )
    }

    val handleUpdateNotificationSettings: (UserProfile) -> Unit = { updated ->
        if (!updated.hasAnyReminderEnabled) {
            viewModel.updateNotificationSettings(updated)
            showToastMessage("All reminders paused")
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                viewModel.updateNotificationSettings(updated)
                showToastMessage("Reminders scheduled offline")
            } else {
                pendingNotificationProfile = updated
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            viewModel.updateNotificationSettings(updated)
            showToastMessage("Reminders scheduled offline")
        }
    }

    val handleSendTestNotification: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !SandhyaAlarmScheduler.hasNotificationPermission(context)
        ) {
            pendingTestNotification = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            val sent = viewModel.sendTestNotification()
            showToastMessage(
                if (sent) "Test notification sent"
                else "Enable notifications in system settings"
            )
        }
    }

    val openExactAlarmSettings: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
                context.startActivity(intent)
            }
        }
    }

    val shouldShowOnboarding = isProfileLoaded && (!profile.isOnboardingCompleted || showOnboardingOverlay)

    ArghyaTheme(
        themeMode = profile.themeMode,
        amoledTrueBlack = profile.amoledTrueBlack,
        sunriseEpochMillis = panchang.sunriseEpochMillis,
        sunsetEpochMillis = panchang.sunsetEpochMillis
    ) {
        CompositionLocalProvider(
            LocalAppLanguage provides preferredLanguage,
            LocalAppStrings provides appStrings
        ) {
        if (shouldShowOnboarding) {
            OnboardingScreen(
                existingProfile = profile,
                panchang = panchang,
                lineageCatalog = lineageCatalog,
                isAddingFamilyMember = isAddingFamilyMember,
                isFirstLaunch = !profile.isOnboardingCompleted && !showOnboardingOverlay,
                onSkip = viewModel::skipOnboarding,
                onCancelOverlay = viewModel::dismissSetupWizard,
                onComplete = { entity ->
                    viewModel.completeOnboardingProfile(entity) {
                        showToastMessage("Sankalpa profile saved for ${entity.displayTitle}")
                    }
                },
                onOpenCityPicker = { showCityPicker = true },
                onRequestGps = triggerGpsRequest,
                onGeocodeBirthPlace = viewModel::geocodeBirthPlace
            )
        } else when (val target = readerTarget) {
            is ReaderTarget.Sloka -> {
                val sloka = activeSloka
                if (sloka != null) {
                    SlokaReaderScreen(
                        titleDevanagari = sloka.titleDevanagari,
                        titleIast = sloka.titleIast,
                        subtitle = "${sloka.deity} · ${sloka.category}",
                        contentDevanagari = sloka.contentDevanagari,
                        contentIast = sloka.contentIast,
                        scriptMode = profile.scriptMode,
                        preferredLanguage = preferredLanguage,
                        showBilingualSideBySide = profile.showBilingualSideBySide,
                        fontSizeSp = profile.readerFontSizeSp,
                        swaraColorCodingEnabled = profile.swaraColorCodingEnabled,
                        isFavorite = sloka.isFavorite,
                        onToggleFavorite = { viewModel.toggleSlokaFavorite(sloka.slug) },
                        onToggleSwaraColorCoding = viewModel::setSwaraColorCoding,
                        onSelectScript = viewModel::setScriptMode,
                        onOpenLanguagePicker = { showLanguagePicker = true },
                        onDecreaseFont = { viewModel.adjustReaderFontSize(-2f) },
                        onIncreaseFont = { viewModel.adjustReaderFontSize(2f) },
                        onBack = viewModel::closeReader
                    )
                }
            }

            ReaderTarget.FullSankalpa -> {
                SlokaReaderScreen(
                    titleDevanagari = "सङ्कल्पः (${sankalpa.period.titleDevanagari})",
                    titleIast = "Saṅkalpaḥ (${sankalpa.period.titleIast})",
                    subtitle = "${panchang.city.displayName} · ${panchang.formattedDate}",
                    contentDevanagari = sankalpa.devanagariFull,
                    contentIast = sankalpa.iastFull,
                    scriptMode = profile.scriptMode,
                    preferredLanguage = preferredLanguage,
                    showBilingualSideBySide = profile.showBilingualSideBySide,
                    fontSizeSp = profile.readerFontSizeSp,
                    swaraColorCodingEnabled = profile.swaraColorCodingEnabled,
                    isFavorite = null,
                    onToggleFavorite = null,
                    onToggleSwaraColorCoding = viewModel::setSwaraColorCoding,
                    onSelectScript = viewModel::setScriptMode,
                    onOpenLanguagePicker = { showLanguagePicker = true },
                    onDecreaseFont = { viewModel.adjustReaderFontSize(-2f) },
                    onIncreaseFont = { viewModel.adjustReaderFontSize(2f) },
                    onBack = viewModel::closeReader
                )
            }

            ReaderTarget.Yagnopavita -> {
                YagnopavitaScreen(
                    ritual = yagnopavitaRitual,
                    profile = profile,
                    panchang = panchang,
                    preferredLanguage = preferredLanguage,
                    showBilingualSideBySide = profile.showBilingualSideBySide,
                    swaraColorCodingEnabled = profile.swaraColorCodingEnabled,
                    threadMode = profile.yagnopavitaThreadMode,
                    achamanamType = profile.achamanamType,
                    onAchamanamTypeChange = viewModel::setAchamanamType,
                    onThreadModeChange = viewModel::setYagnopavitaThreadMode,
                    onSelectLanguage = viewModel::setPreferredLanguage,
                    onToggleBilingual = viewModel::setShowBilingualSideBySide,
                    onToggleSwara = viewModel::setSwaraColorCoding,
                    onBack = viewModel::closeReader,
                    onComplete = {
                        viewModel.closeReader()
                        showToastMessage(appStrings.ritualCompletedYagno)
                    }
                )
            }

            ReaderTarget.PratahSandhya -> {
                RitualRunnerScreen(
                    ritual = pratahRitual,
                    mudraCatalog = mudraCatalog,
                    profile = profile,
                    panchang = panchang,
                    preferredLanguage = preferredLanguage,
                    showBilingualSideBySide = profile.showBilingualSideBySide,
                    swaraColorCodingEnabled = profile.swaraColorCodingEnabled,
                    practicedMudraIds = profile.practicedMudraIds,
                    achamanamType = profile.achamanamType,
                    onAchamanamTypeChange = viewModel::setAchamanamType,
                    onSelectLanguage = viewModel::setPreferredLanguage,
                    onToggleBilingual = viewModel::setShowBilingualSideBySide,
                    onToggleSwara = viewModel::setSwaraColorCoding,
                    onOpenMudraGuide = viewModel::openMudraGuide,
                    onToggleMudraPracticed = viewModel::toggleMudraPracticed,
                    onBack = viewModel::closeReader,
                    onComplete = {
                        viewModel.closeReader()
                        showToastMessage(appStrings.ritualCompletedPratah)
                    }
                )
            }

            ReaderTarget.SayamSandhya -> {
                RitualRunnerScreen(
                    ritual = sayamRitual,
                    mudraCatalog = mudraCatalog,
                    profile = profile,
                    panchang = panchang,
                    preferredLanguage = preferredLanguage,
                    showBilingualSideBySide = profile.showBilingualSideBySide,
                    swaraColorCodingEnabled = profile.swaraColorCodingEnabled,
                    practicedMudraIds = profile.practicedMudraIds,
                    achamanamType = profile.achamanamType,
                    onAchamanamTypeChange = viewModel::setAchamanamType,
                    onSelectLanguage = viewModel::setPreferredLanguage,
                    onToggleBilingual = viewModel::setShowBilingualSideBySide,
                    onToggleSwara = viewModel::setSwaraColorCoding,
                    onOpenMudraGuide = viewModel::openMudraGuide,
                    onToggleMudraPracticed = viewModel::toggleMudraPracticed,
                    onBack = viewModel::closeReader,
                    onComplete = {
                        viewModel.closeReader()
                        showToastMessage(appStrings.ritualCompletedSayam)
                    }
                )
            }

            is ReaderTarget.MudraGuide -> {
                MudraGuideScreen(
                    catalog = mudraCatalog,
                    initialGroup = target.initialGroup,
                    practicedIds = profile.practicedMudraIds,
                    preferredLanguage = preferredLanguage,
                    showBilingualSideBySide = profile.showBilingualSideBySide,
                    onSelectLanguage = viewModel::setPreferredLanguage,
                    onToggleBilingual = viewModel::setShowBilingualSideBySide,
                    onTogglePracticed = viewModel::toggleMudraPracticed,
                    onResetGroupProgress = viewModel::resetMudraGroupProgress,
                    onBack = viewModel::closeReader
                )
            }

            null -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavigationRail = maxWidth >= 720.dp

                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            if (!useNavigationRail) {
                                ArghyaBottomBar(
                                    selectedTab = selectedTab,
                                    onSelectTab = viewModel::selectTab
                                )
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useNavigationRail) {
                                ArghyaNavigationRail(
                                    selectedTab = selectedTab,
                                    onSelectTab = viewModel::selectTab
                                )
                                VerticalDivider(color = MaterialTheme.colorScheme.outline)
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                when (selectedTab) {
                                    MainTab.TODAY -> TodayScreen(
                                        panchang = panchang,
                                        sankalpa = sankalpa,
                                        scriptMode = profile.scriptMode,
                                        preferredLanguage = preferredLanguage,
                                        activeProfileName = profile.fullNameIast.ifBlank { profile.nameDevanagari },
                                        familyProfiles = familyProfiles,
                                        activeFamilyProfileId = profile.activeFamilyProfileId,
                                        onSwitchFamilyProfile = { member ->
                                            viewModel.switchFamilyProfile(member)
                                            showToastMessage("Switched Sankalpa to ${member.displayTitle}")
                                        },
                                        onManageProfiles = { viewModel.selectTab(MainTab.PROFILE) },
                                        onSelectScript = viewModel::setScriptMode,
                                        onOpenLanguagePicker = { showLanguagePicker = true },
                                        onSelectSandhyaPeriod = viewModel::selectSandhyaPeriod,
                                        onOpenCityPicker = { showCityPicker = true },
                                        onOpenFullSankalpa = viewModel::openFullSankalpaReader,
                                        onOpenPratahSandhya = viewModel::openPratahSandhya,
                                        onOpenSayamSandhya = viewModel::openSayamSandhya,
                                        onOpenMudraGuide = { viewModel.openMudraGuide() },
                                        onOpenYagnopavita = viewModel::openYagnopavitaGuide,
                                        onShowMessage = showToastMessage
                                    )

                                    MainTab.SLOKAS -> SlokasScreen(
                                        slokas = slokas,
                                        searchQuery = searchQuery,
                                        filter = slokaFilter,
                                        scriptMode = profile.scriptMode,
                                        showBilingualSideBySide = profile.showBilingualSideBySide,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onSelectFilter = viewModel::setSlokaFilter,
                                        onToggleFavorite = viewModel::toggleSlokaFavorite,
                                        onOpenSloka = viewModel::openSlokaReader,
                                        onOpenPratahSandhya = viewModel::openPratahSandhya,
                                        onOpenSayamSandhya = viewModel::openSayamSandhya,
                                        onOpenMudraGuide = { viewModel.openMudraGuide() },
                                        onOpenYagnopavita = viewModel::openYagnopavitaGuide,
                                        onAddCustomSloka = { titleDev, titleIast, category, deity, contentDev, contentIast ->
                                            viewModel.addCustomSloka(
                                                titleDevanagari = titleDev,
                                                titleIast = titleIast,
                                                category = category,
                                                deity = deity,
                                                contentDevanagari = contentDev,
                                                contentIast = contentIast,
                                                onSaved = { showToastMessage(customSlokaSavedMsg) }
                                            )
                                        }
                                    )

                                    MainTab.PROFILE -> ProfileScreen(
                                        profile = profile,
                                        familyProfiles = familyProfiles,
                                        currentCity = panchang.city,
                                        sunriseEpochMillis = panchang.sunriseEpochMillis,
                                        sunsetEpochMillis = panchang.sunsetEpochMillis,
                                        lineageCatalog = lineageCatalog,
                                        canScheduleExactAlarms = SandhyaAlarmScheduler.canScheduleExactAlarms(context),
                                        onSaveProfile = viewModel::saveUserProfile,
                                        onSwitchFamilyProfile = { member ->
                                            viewModel.switchFamilyProfile(member)
                                            showToastMessage("Active profile: ${member.displayTitle}")
                                        },
                                        onDeleteFamilyProfile = { id ->
                                            viewModel.deleteFamilyProfile(id, showToastMessage)
                                        },
                                        onOpenSetupWizard = viewModel::openSetupWizard,
                                        onGeocodeBirthPlace = viewModel::geocodeBirthPlace,
                                        onThemeChange = viewModel::setThemeMode,
                                        onAmoledChange = viewModel::setAmoledTrueBlack,
                                        onScriptChange = viewModel::setScriptMode,
                                        onOpenLanguagePicker = { showLanguagePicker = true },
                                        onToggleBilingual = viewModel::setShowBilingualSideBySide,
                                        onUpdateNotificationSettings = handleUpdateNotificationSettings,
                                        onSendTestNotification = handleSendTestNotification,
                                        onOpenExactAlarmSettings = openExactAlarmSettings,
                                        onExportBackup = { exportBackupLauncher.launch("arghya_backup.json") },
                                        onRestoreBackup = {
                                            restoreBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                        },
                                        onOpenCityPicker = { showCityPicker = true },
                                        onRequestGps = triggerGpsRequest,
                                        onShowMessage = showToastMessage
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showCityPicker) {
            CityPickerSheet(
                selectedCityId = profile.selectedCityId,
                isGpsEnabled = profile.locationMode == LocationMode.GPS,
                onSelectCity = { city -> viewModel.selectManualCity(city.id) },
                onRequestGps = triggerGpsRequest,
                onDismiss = { showCityPicker = false }
            )
        }

        if (showLanguagePicker) {
            LanguagePickerSheet(
                selectedLanguage = preferredLanguage,
                showBilingualSideBySide = profile.showBilingualSideBySide,
                onSelectLanguage = viewModel::setPreferredLanguage,
                onToggleBilingual = viewModel::setShowBilingualSideBySide,
                onDismiss = { showLanguagePicker = false }
            )
        }
        }
    }
}

@Composable
private fun ArghyaBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            NavItemDef.entries.forEach { item ->
                val selected = selectedTab == item.tab
                val label = item.localizedLabel(strings)
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(item.tab) },
                    icon = {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = label
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = lang.fontFamily),
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun ArghyaNavigationRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxHeight()
    ) {
        NavItemDef.entries.forEach { item ->
            val selected = selectedTab == item.tab
            val label = item.localizedLabel(strings)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(item.tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = lang.fontFamily),
                        maxLines = 1
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("rail_tab_${item.tab.name.lowercase()}")
            )
        }
    }
}

private enum class NavItemDef(
    val tab: MainTab,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
) {
    TODAY(MainTab.TODAY, Icons.Filled.WbTwilight, Icons.Outlined.WbTwilight),
    SLOKAS(MainTab.SLOKAS, Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
    PROFILE(MainTab.PROFILE, Icons.Filled.Person, Icons.Outlined.Person);

    fun localizedLabel(strings: AppStrings): String = when (this) {
        TODAY -> strings.navToday
        SLOKAS -> strings.navSlokas
        PROFILE -> strings.navProfile
    }
}
