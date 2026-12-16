package com.kishan.arghya.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kishan.arghya.data.local.GotraPravaraRepository
import com.kishan.arghya.data.local.LineageCatalog
import com.kishan.arghya.data.local.PanchangRepository
import com.kishan.arghya.data.local.SlokaDatabase
import com.kishan.arghya.data.local.SlokaRepository
import com.kishan.arghya.data.local.UserProfileStore
import com.kishan.arghya.data.model.AppThemeMode
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.CityKshetraDirectory
import com.kishan.arghya.data.model.LocationMode
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.SandhyaPeriod
import com.kishan.arghya.data.model.SankalpaResult
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.SlokaEntity
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.LocationHelper
import com.kishan.arghya.domain.PanchangEngine
import com.kishan.arghya.domain.SankalpaGenerator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class MainTab { TODAY, SLOKAS, PROFILE }

enum class SlokaFilter { MY_SLOKAS, ALL }

sealed interface ReaderTarget {
    data class Sloka(val slug: String) : ReaderTarget
    data object FullSankalpa : ReaderTarget
}

@OptIn(ExperimentalCoroutinesApi::class)
class ArghyaViewModel(application: Application) : AndroidViewModel(application) {

    private val profileStore = UserProfileStore(application)
    private val slokaDatabase = SlokaDatabase.getInstance(application)
    private val slokaRepository = SlokaRepository(application, slokaDatabase.slokaDao())
    private val lineageRepository = GotraPravaraRepository(application)
    private val panchangRepository = PanchangRepository(application)
    private val locationHelper = LocationHelper(application)

    val userProfile: StateFlow<UserProfile> = profileStore.profileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserProfile()
        )

    private val _selectedTab = MutableStateFlow(MainTab.TODAY)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _readerTarget = MutableStateFlow<ReaderTarget?>(null)
    val readerTarget: StateFlow<ReaderTarget?> = _readerTarget.asStateFlow()

    private val _selectedSandhyaPeriod = MutableStateFlow<SandhyaPeriod?>(null)

    private val _resolvedCity = MutableStateFlow<Pair<CityKshetra, Boolean>>(
        CityKshetraDirectory.defaultCity to false
    )

    private val _panchangInfo = MutableStateFlow(
        PanchangEngine.compute(CityKshetraDirectory.defaultCity)
    )
    val panchangInfo: StateFlow<PanchangInfo> = _panchangInfo.asStateFlow()

    val sankalpaResult: StateFlow<SankalpaResult> = combine(
        _panchangInfo,
        userProfile,
        _selectedSandhyaPeriod
    ) { panchang, profile, manualPeriod ->
        val period = manualPeriod ?: panchang.highlightedWindow.period
        SankalpaGenerator.generate(panchang, profile, period)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SankalpaGenerator.generate(
            PanchangEngine.compute(CityKshetraDirectory.defaultCity),
            UserProfile()
        )
    )

    private val _slokaSearchQuery = MutableStateFlow("")
    val slokaSearchQuery: StateFlow<String> = _slokaSearchQuery.asStateFlow()

    private val _slokaFilter = MutableStateFlow(SlokaFilter.MY_SLOKAS)
    val slokaFilter: StateFlow<SlokaFilter> = _slokaFilter.asStateFlow()

    val slokas: StateFlow<List<SlokaEntity>> = combine(
        _slokaSearchQuery,
        _slokaFilter
    ) { query, filter -> query to (filter == SlokaFilter.MY_SLOKAS) }
        .flatMapLatest { (query, onlyFavs) ->
            slokaRepository.observeSlokas(query, onlyFavs)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val activeSloka: StateFlow<SlokaEntity?> = _readerTarget
        .flatMapLatest { target ->
            if (target is ReaderTarget.Sloka) {
                slokaRepository.observeBySlug(target.slug)
            } else {
                MutableStateFlow(null)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val _lineageCatalog = MutableStateFlow(LineageCatalog())
    val lineageCatalog: StateFlow<LineageCatalog> = _lineageCatalog.asStateFlow()

    private val _isRefreshingLocation = MutableStateFlow(false)
    val isRefreshingLocation: StateFlow<Boolean> = _isRefreshingLocation.asStateFlow()

    init {
        viewModelScope.launch {
            slokaRepository.ensureSeeded()
        }
        viewModelScope.launch {
            _lineageCatalog.value = lineageRepository.loadCatalog()
        }
        // Observe location preferences from DataStore
        viewModelScope.launch {
            profileStore.profileFlow
                .combine(MutableStateFlow(Unit)) { p, _ -> p.locationMode to p.selectedCityId }
                .distinctUntilChanged()
                .collect { (mode, cityId) ->
                    resolveLocationAndRefreshPanchang(mode, cityId)
                }
        }
        // Refresh countdown & active window status every minute without extra API calls (DataStore cached daily)
        viewModelScope.launch {
            while (isActive) {
                delay(60_000L)
                val (city, isGps) = _resolvedCity.value
                _panchangInfo.value = panchangRepository.getPanchang(
                    city = city,
                    nowMillis = System.currentTimeMillis(),
                    isUsingGps = isGps
                )
            }
        }
    }

    private suspend fun resolveLocationAndRefreshPanchang(mode: LocationMode, cityId: String) {
        _isRefreshingLocation.value = true
        try {
            val resolved = if (mode == LocationMode.GPS) {
                locationHelper.fetchCurrentCityOrFallback(cityId)
            } else {
                CityKshetraDirectory.findById(cityId) to false
            }
            _resolvedCity.value = resolved
            // Immediately show offline ephemeris so UI renders with zero latency, then upgrade with keyless Drik API / daily cache
            _panchangInfo.value = PanchangEngine.compute(
                city = resolved.first,
                nowMillis = System.currentTimeMillis(),
                isUsingGps = resolved.second
            )
            _panchangInfo.value = panchangRepository.getPanchang(
                city = resolved.first,
                nowMillis = System.currentTimeMillis(),
                isUsingGps = resolved.second
            )
        } finally {
            _isRefreshingLocation.value = false
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun selectSandhyaPeriod(period: SandhyaPeriod) {
        _selectedSandhyaPeriod.value = period
    }

    fun openSlokaReader(slug: String) {
        _readerTarget.value = ReaderTarget.Sloka(slug)
    }

    fun openFullSankalpaReader() {
        _readerTarget.value = ReaderTarget.FullSankalpa
    }

    fun closeReader() {
        _readerTarget.value = null
    }

    fun updateSearchQuery(query: String) {
        _slokaSearchQuery.value = query
    }

    fun setSlokaFilter(filter: SlokaFilter) {
        _slokaFilter.value = filter
    }

    fun toggleSlokaFavorite(slug: String) {
        viewModelScope.launch {
            slokaRepository.toggleFavorite(slug)
        }
    }

    fun setScriptMode(mode: ScriptMode) {
        viewModelScope.launch {
            profileStore.updateScriptMode(mode)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            profileStore.updateThemeMode(mode)
        }
    }

    fun adjustReaderFontSize(deltaSp: Float) {
        viewModelScope.launch {
            val next = (userProfile.value.readerFontSizeSp + deltaSp).coerceIn(14f, 34f)
            profileStore.updateReaderFontSize(next)
        }
    }

    fun selectManualCity(cityId: String) {
        viewModelScope.launch {
            profileStore.updateLocationPreference(LocationMode.MANUAL, cityId)
        }
    }

    fun enableAndRefreshGps() {
        viewModelScope.launch {
            val fallbackCity = userProfile.value.selectedCityId
            profileStore.updateLocationPreference(LocationMode.GPS, fallbackCity)
            resolveLocationAndRefreshPanchang(LocationMode.GPS, fallbackCity)
        }
    }

    fun saveUserProfile(updated: UserProfile) {
        viewModelScope.launch {
            profileStore.saveProfile(updated)
        }
    }
}
