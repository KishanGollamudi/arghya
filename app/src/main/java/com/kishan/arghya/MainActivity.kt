package com.kishan.arghya

import android.Manifest
import android.os.Bundle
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kishan.arghya.data.model.LocationMode
import com.kishan.arghya.ui.components.CityPickerSheet
import com.kishan.arghya.ui.screens.ProfileScreen
import com.kishan.arghya.ui.screens.SlokaReaderScreen
import com.kishan.arghya.ui.screens.SlokasScreen
import com.kishan.arghya.ui.screens.TodayScreen
import com.kishan.arghya.ui.theme.ArghyaTheme
import com.kishan.arghya.ui.viewmodel.ArghyaViewModel
import com.kishan.arghya.ui.viewmodel.MainTab
import com.kishan.arghya.ui.viewmodel.ReaderTarget
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArghyaApp()
        }
    }
}

@Composable
fun ArghyaApp(viewModel: ArghyaViewModel = viewModel()) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val readerTarget by viewModel.readerTarget.collectAsStateWithLifecycle()
    val panchang by viewModel.panchangInfo.collectAsStateWithLifecycle()
    val sankalpa by viewModel.sankalpaResult.collectAsStateWithLifecycle()
    val slokas by viewModel.slokas.collectAsStateWithLifecycle()
    val searchQuery by viewModel.slokaSearchQuery.collectAsStateWithLifecycle()
    val slokaFilter by viewModel.slokaFilter.collectAsStateWithLifecycle()
    val activeSloka by viewModel.activeSloka.collectAsStateWithLifecycle()
    val lineageCatalog by viewModel.lineageCatalog.collectAsStateWithLifecycle()

    var showCityPicker by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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

    val triggerGpsRequest: () -> Unit = {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        )
    }

    ArghyaTheme(themeMode = profile.themeMode) {
        when (val target = readerTarget) {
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
                        fontSizeSp = profile.readerFontSizeSp,
                        isFavorite = sloka.isFavorite,
                        onToggleFavorite = { viewModel.toggleSlokaFavorite(sloka.slug) },
                        onSelectScript = viewModel::setScriptMode,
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
                    fontSizeSp = profile.readerFontSizeSp,
                    isFavorite = null,
                    onToggleFavorite = null,
                    onSelectScript = viewModel::setScriptMode,
                    onDecreaseFont = { viewModel.adjustReaderFontSize(-2f) },
                    onIncreaseFont = { viewModel.adjustReaderFontSize(2f) },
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
                                        onSelectScript = viewModel::setScriptMode,
                                        onSelectSandhyaPeriod = viewModel::selectSandhyaPeriod,
                                        onOpenCityPicker = { showCityPicker = true },
                                        onOpenFullSankalpa = viewModel::openFullSankalpaReader,
                                        onShowMessage = showToastMessage
                                    )

                                    MainTab.SLOKAS -> SlokasScreen(
                                        slokas = slokas,
                                        searchQuery = searchQuery,
                                        filter = slokaFilter,
                                        scriptMode = profile.scriptMode,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onSelectFilter = viewModel::setSlokaFilter,
                                        onToggleFavorite = viewModel::toggleSlokaFavorite,
                                        onOpenSloka = viewModel::openSlokaReader
                                    )

                                    MainTab.PROFILE -> ProfileScreen(
                                        profile = profile,
                                        currentCity = panchang.city,
                                        lineageCatalog = lineageCatalog,
                                        onSaveProfile = viewModel::saveUserProfile,
                                        onThemeChange = viewModel::setThemeMode,
                                        onScriptChange = viewModel::setScriptMode,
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
    }
}

@Composable
private fun ArghyaBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            NavItemDef.entries.forEach { item ->
                val selected = selectedTab == item.tab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(item.tab) },
                    icon = {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = stringResource(item.labelRes)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(item.labelRes),
                            style = MaterialTheme.typography.labelMedium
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
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxHeight()
    ) {
        NavItemDef.entries.forEach { item ->
            val selected = selectedTab == item.tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(item.tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = stringResource(item.labelRes)
                    )
                },
                label = {
                    Text(
                        text = stringResource(item.labelRes),
                        style = MaterialTheme.typography.labelMedium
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
    val labelRes: Int,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
) {
    TODAY(MainTab.TODAY, R.string.nav_today, Icons.Filled.WbTwilight, Icons.Outlined.WbTwilight),
    SLOKAS(MainTab.SLOKAS, R.string.nav_slokas, Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
    PROFILE(MainTab.PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person)
}
