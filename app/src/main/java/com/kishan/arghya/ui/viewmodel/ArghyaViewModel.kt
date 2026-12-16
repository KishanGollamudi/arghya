package com.kishan.arghya.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kishan.arghya.alarm.SandhyaAlarmScheduler
import com.kishan.arghya.data.local.BackupManager
import com.kishan.arghya.data.local.FamilyProfileRepository
import com.kishan.arghya.data.local.GotraPravaraRepository
import com.kishan.arghya.data.local.LineageCatalog
import com.kishan.arghya.data.local.PanchangRepository
import com.kishan.arghya.data.local.SlokaDatabase
import com.kishan.arghya.data.local.SlokaRepository
import com.kishan.arghya.data.local.UserProfileStore
import com.kishan.arghya.data.model.AppThemeMode
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.CityKshetraDirectory
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.LocationMode
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.SandhyaPeriod
import com.kishan.arghya.data.model.SankalpaResult
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.SlokaEntity
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.BirthPlaceCity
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
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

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
    private val familyProfileRepository = FamilyProfileRepository(slokaDatabase.familyProfileDao())
    private val lineageRepository = GotraPravaraRepository(application)
    private val panchangRepository = PanchangRepository(application)
    private val locationHelper = LocationHelper(application)

    private val _isProfileLoaded = MutableStateFlow(false)
    val isProfileLoaded: StateFlow<Boolean> = _isProfileLoaded.asStateFlow()

    val userProfile: StateFlow<UserProfile> = profileStore.profileFlow
        .onEach { _isProfileLoaded.value = true }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserProfile()
        )

    val familyProfiles: StateFlow<List<FamilyProfileEntity>> = familyProfileRepository
        .observeProfiles()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _showOnboardingOverlay = MutableStateFlow(false)
    val showOnboardingOverlay: StateFlow<Boolean> = _showOnboardingOverlay.asStateFlow()

    private val _isAddingFamilyMember = MutableStateFlow(false)
    val isAddingFamilyMember: StateFlow<Boolean> = _isAddingFamilyMember.asStateFlow()
    private var pendingFamilyDraftId: Long? = null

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

    private val _selectedDateMillis = MutableStateFlow<Long?>(null)
    val selectedDateMillis: StateFlow<Long?> = _selectedDateMillis.asStateFlow()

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
                val now = System.currentTimeMillis()
                if (_selectedDateMillis.value == null || isSelectedDateToday(city, now)) {
                    _panchangInfo.value = panchangRepository.getPanchang(
                        city = city,
                        nowMillis = now,
                        isUsingGps = isGps
                    )
                }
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
            profileStore.saveLastResolvedCity(resolved.first)
            if (userProfile.value.sandhyaRemindersEnabled) {
                SandhyaAlarmScheduler.scheduleAllForCity(getApplication(), resolved.first)
            }
            // Immediately show offline ephemeris so UI renders with zero latency, then upgrade with keyless Drik API / daily cache
            val calculationTime = selectedDateTime(resolved.first, System.currentTimeMillis())
            _panchangInfo.value = PanchangEngine.compute(
                city = resolved.first,
                nowMillis = calculationTime,
                isUsingGps = resolved.second
            )
            _panchangInfo.value = panchangRepository.getPanchang(
                city = resolved.first,
                nowMillis = calculationTime,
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

    fun selectDate(dateUtcMillis: Long) {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = dateUtcMillis
        }
        val normalizedDate = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
        _selectedDateMillis.value = normalizedDate
        viewModelScope.launch {
            val (city, isGps) = _resolvedCity.value
            val calculationTime = selectedDateTime(city, System.currentTimeMillis())
            _panchangInfo.value = PanchangEngine.compute(city, calculationTime, isGps)
            val result = panchangRepository.getPanchang(city, calculationTime, isGps)
            if (_selectedDateMillis.value == normalizedDate) _panchangInfo.value = result
        }
    }

    fun resetSelectedDate() {
        _selectedDateMillis.value = null
        viewModelScope.launch {
            val (city, isGps) = _resolvedCity.value
            val now = System.currentTimeMillis()
            _panchangInfo.value = PanchangEngine.compute(city, now, isGps)
            val result = panchangRepository.getPanchang(city, now, isGps)
            if (_selectedDateMillis.value == null) _panchangInfo.value = result
        }
    }

    private fun selectedDateTime(city: CityKshetra, nowMillis: Long): Long {
        val selected = _selectedDateMillis.value ?: return nowMillis
        if (isSelectedDateToday(city, nowMillis)) return nowMillis
        val selectedDate = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = selected
        }
        val localNow = Calendar.getInstance(TimeZone.getTimeZone(city.timeZoneId)).apply {
            timeInMillis = nowMillis
        }
        return Calendar.getInstance(TimeZone.getTimeZone(city.timeZoneId)).apply {
            set(
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH),
                localNow.get(Calendar.HOUR_OF_DAY),
                localNow.get(Calendar.MINUTE),
                0
            )
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun isSelectedDateToday(city: CityKshetra, nowMillis: Long): Boolean {
        val selected = _selectedDateMillis.value ?: return true
        val selectedDate = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = selected
        }
        val localNow = Calendar.getInstance(TimeZone.getTimeZone(city.timeZoneId)).apply {
            timeInMillis = nowMillis
        }
        return selectedDate.get(Calendar.YEAR) == localNow.get(Calendar.YEAR) &&
            selectedDate.get(Calendar.DAY_OF_YEAR) == localNow.get(Calendar.DAY_OF_YEAR)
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

    fun openSetupWizard(addNewMember: Boolean) {
        _isAddingFamilyMember.value = addNewMember
        _showOnboardingOverlay.value = true
    }

    fun dismissSetupWizard() {
        val draftId = pendingFamilyDraftId.takeIf { _isAddingFamilyMember.value }
        pendingFamilyDraftId = null
        _showOnboardingOverlay.value = false
        _isAddingFamilyMember.value = false
        if (draftId != null) {
            viewModelScope.launch { familyProfileRepository.deleteById(draftId) }
        }
    }

    fun skipOnboarding() {
        val draftId = pendingFamilyDraftId.takeIf { _isAddingFamilyMember.value }
        pendingFamilyDraftId = null
        viewModelScope.launch {
            if (draftId != null) familyProfileRepository.deleteById(draftId)
            profileStore.setOnboardingCompleted(true)
            _showOnboardingOverlay.value = false
            _isAddingFamilyMember.value = false
        }
    }

    fun persistCalculatedOnboardingProfile(
        entity: FamilyProfileEntity,
        onSaved: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val isAddingMember = _isAddingFamilyMember.value
            val idToSave = when {
                entity.id > 0L -> entity.id
                isAddingMember -> pendingFamilyDraftId ?: 0L
                else -> userProfile.value.activeFamilyProfileId
            }
            val savedId = familyProfileRepository.saveOrUpdate(entity.copy(id = idToSave))
            if (isAddingMember) {
                pendingFamilyDraftId = savedId
            } else {
                val savedEntity = entity.copy(id = savedId)
                val activeProfileId = userProfile.value.activeFamilyProfileId
                profileStore.saveProfile(
                    savedEntity.applyOnto(userProfile.value).copy(
                        activeFamilyProfileId = activeProfileId
                    )
                )
            }
            onSaved(savedId)
        }
    }

    fun completeOnboardingProfile(entity: FamilyProfileEntity, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            val idToSave = entity.id.takeIf { it > 0L }
                ?: pendingFamilyDraftId
                ?: 0L
            val savedId = familyProfileRepository.saveOrUpdate(entity.copy(id = idToSave))
            pendingFamilyDraftId = null
            val savedEntity = entity.copy(id = savedId)
            val merged = savedEntity.applyOnto(userProfile.value).copy(
                isOnboardingCompleted = true,
                activeFamilyProfileId = savedId
            )
            profileStore.saveProfile(merged)
            _showOnboardingOverlay.value = false
            _isAddingFamilyMember.value = false
            onSaved()
        }
    }

    fun switchFamilyProfile(member: FamilyProfileEntity) {
        viewModelScope.launch {
            val updated = member.applyOnto(userProfile.value).copy(
                isOnboardingCompleted = true,
                activeFamilyProfileId = member.id
            )
            profileStore.saveProfile(updated)
        }
    }

    fun deleteFamilyProfile(memberId: Long, onDeleted: (String) -> Unit = {}) {
        viewModelScope.launch {
            familyProfileRepository.deleteById(memberId)
            val remaining = familyProfileRepository.getAllOnce()
            if (userProfile.value.activeFamilyProfileId == memberId) {
                val next = remaining.firstOrNull()
                if (next != null) {
                    profileStore.saveProfile(
                        next.applyOnto(userProfile.value).copy(activeFamilyProfileId = next.id)
                    )
                } else {
                    profileStore.saveProfile(userProfile.value.copy(activeFamilyProfileId = 0L))
                }
            }
            onDeleted("Family profile removed")
        }
    }

    fun saveUserProfile(updated: UserProfile) {
        viewModelScope.launch {
            val syncedId = familyProfileRepository.syncActiveProfile(updated)
            profileStore.saveProfile(
                updated.copy(
                    activeFamilyProfileId = syncedId,
                    isOnboardingCompleted = true
                )
            )
        }
    }

    suspend fun geocodeBirthPlace(query: String): BirthPlaceCity? =
        locationHelper.geocodeBirthPlace(query)

    fun setSandhyaRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            profileStore.updateSandhyaRemindersEnabled(enabled)
            val app = getApplication<Application>()
            if (enabled) {
                SandhyaAlarmScheduler.scheduleAllForCity(app, _resolvedCity.value.first)
            } else {
                SandhyaAlarmScheduler.cancelAll(app)
            }
        }
    }

    fun addCustomSloka(
        titleDevanagari: String,
        titleIast: String,
        category: String,
        deity: String,
        contentDevanagari: String,
        contentIast: String,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            slokaRepository.addCustomSloka(
                titleDevanagari = titleDevanagari,
                titleIast = titleIast,
                category = category,
                deity = deity,
                contentDevanagari = contentDevanagari,
                contentIast = contentIast
            )
            onSaved()
        }
    }

    fun exportBackupToUri(uri: Uri, onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val summary = BackupManager.exportToUri(
                    context = getApplication(),
                    uri = uri,
                    profileStore = profileStore,
                    familyProfileRepository = familyProfileRepository,
                    slokaRepository = slokaRepository
                )
                onResult(
                    "Exported backup (${summary.familyProfileCount} profiles, ${summary.bookmarkCount} bookmarks, ${summary.customSlokaCount} custom slokas)"
                )
            } catch (e: Exception) {
                onResult("Backup export failed: ${e.localizedMessage ?: "unable to write file"}")
            }
        }
    }

    fun importBackupFromUri(uri: Uri, onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val summary = BackupManager.importFromUri(
                    context = getApplication(),
                    uri = uri,
                    profileStore = profileStore,
                    familyProfileRepository = familyProfileRepository,
                    slokaRepository = slokaRepository
                )
                SandhyaAlarmScheduler.syncFromSavedPreferences(getApplication())
                onResult(
                    "Restored ${summary.familyProfileCount} profiles, ${summary.bookmarkCount} bookmarks & ${summary.customSlokaCount} custom slokas"
                )
            } catch (e: Exception) {
                onResult("Backup restore failed: invalid or unreadable JSON file")
            }
        }
    }
}
