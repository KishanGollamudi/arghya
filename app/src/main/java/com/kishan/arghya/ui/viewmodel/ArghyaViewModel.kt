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
import com.kishan.arghya.data.local.MudraCatalog
import com.kishan.arghya.data.local.PanchangRepository
import com.kishan.arghya.data.local.RitualRepository
import com.kishan.arghya.data.local.SlokaDatabase
import com.kishan.arghya.data.local.SlokaRepository
import com.kishan.arghya.data.local.UserProfileStore
import com.kishan.arghya.data.model.AchamanamType
import com.kishan.arghya.data.model.AppThemeMode
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.CityKshetraDirectory
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.LocationMode
import com.kishan.arghya.data.model.MudraGroup
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.RitualDocument
import com.kishan.arghya.data.model.RitualKind
import com.kishan.arghya.data.model.SandhyaPeriod
import com.kishan.arghya.data.model.SankalpaResult
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.SlokaEntity
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.BirthPlaceCity
import com.kishan.arghya.domain.LocationHelper
import com.kishan.arghya.domain.PanchangEngine
import com.kishan.arghya.domain.SankalpaGenerator
import kotlinx.coroutines.Dispatchers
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
import kotlinx.coroutines.withContext
import org.json.JSONArray

enum class MainTab { TODAY, SLOKAS, PROFILE }

enum class SlokaFilter { MY_SLOKAS, ALL }

data class YagnopavitaMantraItem(
    val id: String,
    val titleDevanagari: String,
    val titleIast: String,
    val contentDevanagari: String,
    val contentTelugu: String,
    val contentIast: String
)

sealed interface ReaderTarget {
    data class Sloka(val slug: String) : ReaderTarget
    data object FullSankalpa : ReaderTarget
    data object Yagnopavita : ReaderTarget
    data object PratahSandhya : ReaderTarget
    data object SayamSandhya : ReaderTarget
    data class MudraGuide(val initialGroup: MudraGroup = MudraGroup.PURVA) : ReaderTarget
}

@OptIn(ExperimentalCoroutinesApi::class)
class ArghyaViewModel(application: Application) : AndroidViewModel(application) {

    private val profileStore = UserProfileStore(application)
    private val slokaDatabase = SlokaDatabase.getInstance(application)
    private val slokaRepository = SlokaRepository(application, slokaDatabase.slokaDao())
    private val familyProfileRepository = FamilyProfileRepository(slokaDatabase.familyProfileDao())
    private val lineageRepository = GotraPravaraRepository(application)
    private val panchangRepository = PanchangRepository(application)
    private val ritualRepository = RitualRepository(application)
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

    private val _selectedTab = MutableStateFlow(MainTab.TODAY)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _readerTarget = MutableStateFlow<ReaderTarget?>(null)
    val readerTarget: StateFlow<ReaderTarget?> = _readerTarget.asStateFlow()
    private var returnToReaderTarget: ReaderTarget? = null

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

    private val _yagnopavitaMantras = MutableStateFlow<Map<String, YagnopavitaMantraItem>>(emptyMap())
    val yagnopavitaMantras: StateFlow<Map<String, YagnopavitaMantraItem>> = _yagnopavitaMantras.asStateFlow()

    private val _pratahRitual = MutableStateFlow(RitualDocument(id = "pratah_sandhya", titleDevanagari = "प्रातः सन्ध्या वन्दनम्", titleIast = "Prātaḥ Sandhyā Vandanam", subtitle = ""))
    val pratahRitual: StateFlow<RitualDocument> = _pratahRitual.asStateFlow()

    private val _sayamRitual = MutableStateFlow(RitualDocument(id = "sayam_sandhya", titleDevanagari = "सायं सन्ध्या वन्दनम्", titleIast = "Sāyaṃ Sandhyā Vandanam", subtitle = ""))
    val sayamRitual: StateFlow<RitualDocument> = _sayamRitual.asStateFlow()

    private val _yagnopavitaRitual = MutableStateFlow(RitualDocument(id = "yagnopavita", titleDevanagari = "यज्ञोपवीत धारणम्", titleIast = "Yajñopavīta Dhāraṇam", subtitle = ""))
    val yagnopavitaRitual: StateFlow<RitualDocument> = _yagnopavitaRitual.asStateFlow()

    private val _mudraCatalog = MutableStateFlow(MudraCatalog())
    val mudraCatalog: StateFlow<MudraCatalog> = _mudraCatalog.asStateFlow()

    private val _isRefreshingLocation = MutableStateFlow(false)
    val isRefreshingLocation: StateFlow<Boolean> = _isRefreshingLocation.asStateFlow()

    init {
        viewModelScope.launch {
            slokaRepository.ensureSeeded()
        }
        viewModelScope.launch {
            _lineageCatalog.value = lineageRepository.loadCatalog()
        }
        viewModelScope.launch {
            _yagnopavitaMantras.value = loadYagnopavitaMantras()
        }
        viewModelScope.launch {
            _pratahRitual.value = runCatching { ritualRepository.loadRitual(RitualKind.PRATAH_SANDHYA) }
                .onFailure { android.util.Log.e("ArghyaViewModel", "Failed to load Pratah Sandhya JSON", it) }
                .getOrDefault(_pratahRitual.value)
            _sayamRitual.value = runCatching { ritualRepository.loadRitual(RitualKind.SAYAM_SANDHYA) }
                .onFailure { android.util.Log.e("ArghyaViewModel", "Failed to load Sayam Sandhya JSON", it) }
                .getOrDefault(_sayamRitual.value)
            _yagnopavitaRitual.value = runCatching { ritualRepository.loadRitual(RitualKind.YAGNOPAVITA) }
                .onFailure { android.util.Log.e("ArghyaViewModel", "Failed to load Yagnopavita JSON", it) }
                .getOrDefault(_yagnopavitaRitual.value)
            _mudraCatalog.value = runCatching { ritualRepository.loadMudras() }
                .onFailure { android.util.Log.e("ArghyaViewModel", "Failed to load Mudras JSON", it) }
                .getOrDefault(MudraCatalog())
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
            profileStore.saveLastResolvedCity(resolved.first)
            if (userProfile.value.hasAnyReminderEnabled) {
                SandhyaAlarmScheduler.scheduleFromProfile(
                    context = getApplication(),
                    city = resolved.first,
                    profile = userProfile.value
                )
            }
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

    private suspend fun loadYagnopavitaMantras(): Map<String, YagnopavitaMantraItem> =
        withContext(Dispatchers.IO) {
            val targetIds = setOf(
                "yagnopavita_achamanam",
                "yagnopavita_dharana_mantra",
                "yagnopavita_visarjana_mantra"
            )
            runCatching {
                val jsonText = getApplication<Application>().assets.open("slokas.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val array = JSONArray(jsonText)
                val result = LinkedHashMap<String, YagnopavitaMantraItem>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.getString("id")
                    if (id in targetIds) {
                        result[id] = YagnopavitaMantraItem(
                            id = id,
                            titleDevanagari = obj.getString("titleDevanagari"),
                            titleIast = obj.getString("titleIast"),
                            contentDevanagari = obj.getString("contentDevanagari"),
                            contentTelugu = obj.optString("contentTelugu", obj.getString("contentDevanagari")),
                            contentIast = obj.getString("contentIast")
                        )
                    }
                }
                result
            }.getOrDefault(emptyMap())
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

    fun openYagnopavitaGuide() {
        _readerTarget.value = ReaderTarget.Yagnopavita
    }

    fun openPratahSandhya() {
        returnToReaderTarget = null
        _readerTarget.value = ReaderTarget.PratahSandhya
    }

    fun openSayamSandhya() {
        returnToReaderTarget = null
        _readerTarget.value = ReaderTarget.SayamSandhya
    }

    fun openMudraGuide(group: MudraGroup = MudraGroup.PURVA) {
        val current = _readerTarget.value
        if (current == ReaderTarget.PratahSandhya || current == ReaderTarget.SayamSandhya) {
            returnToReaderTarget = current
        } else {
            returnToReaderTarget = null
        }
        _readerTarget.value = ReaderTarget.MudraGuide(group)
    }

    fun closeReader() {
        val prev = returnToReaderTarget
        if (_readerTarget.value is ReaderTarget.MudraGuide && prev != null) {
            returnToReaderTarget = null
            _readerTarget.value = prev
        } else {
            returnToReaderTarget = null
            _readerTarget.value = null
        }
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

    fun setAmoledTrueBlack(enabled: Boolean) {
        viewModelScope.launch {
            profileStore.updateAmoledTrueBlack(enabled)
        }
    }

    fun setSwaraColorCoding(enabled: Boolean) {
        viewModelScope.launch {
            profileStore.updateSwaraColorCoding(enabled)
        }
    }

    fun setPreferredLanguage(code: String) {
        viewModelScope.launch {
            profileStore.updatePreferredLanguage(code)
        }
    }

    fun setShowBilingualSideBySide(enabled: Boolean) {
        viewModelScope.launch {
            profileStore.updateShowBilingualSideBySide(enabled)
        }
    }

    fun setYagnopavitaThreadMode(mode: String) {
        viewModelScope.launch {
            profileStore.updateYagnopavitaThreadMode(mode)
        }
    }

    fun setAchamanamType(type: AchamanamType) {
        viewModelScope.launch {
            profileStore.updateAchamanamType(type)
        }
    }

    fun toggleMudraPracticed(id: String) {
        viewModelScope.launch {
            val current = userProfile.value.practicedMudraIds
            val updated = if (id in current) current - id else current + id
            profileStore.updatePracticedMudras(updated)
        }
    }

    fun resetMudraGroupProgress(group: MudraGroup) {
        viewModelScope.launch {
            val idsToRemove = if (group == MudraGroup.PURVA) {
                _mudraCatalog.value.purvaMudras.map { it.id }.toSet()
            } else {
                _mudraCatalog.value.uttaraMudras.map { it.id }.toSet()
            }
            profileStore.updatePracticedMudras(userProfile.value.practicedMudraIds - idsToRemove)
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
        _showOnboardingOverlay.value = false
        _isAddingFamilyMember.value = false
    }

    fun skipOnboarding() {
        viewModelScope.launch {
            profileStore.setOnboardingCompleted(true)
            _showOnboardingOverlay.value = false
            _isAddingFamilyMember.value = false
        }
    }

    fun completeOnboardingProfile(entity: FamilyProfileEntity, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            val idToSave = if (_isAddingFamilyMember.value) 0L else entity.id
            val savedId = familyProfileRepository.saveOrUpdate(entity.copy(id = idToSave))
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
            val saved = updated.copy(
                activeFamilyProfileId = syncedId,
                isOnboardingCompleted = true
            )
            profileStore.saveProfile(saved)
            val app = getApplication<Application>()
            if (saved.hasAnyReminderEnabled) {
                SandhyaAlarmScheduler.scheduleFromProfile(app, _resolvedCity.value.first, saved)
            } else {
                SandhyaAlarmScheduler.cancelAll(app)
            }
        }
    }

    suspend fun geocodeBirthPlace(query: String): BirthPlaceCity? =
        locationHelper.geocodeBirthPlace(query)

    fun updateNotificationSettings(updated: UserProfile) {
        viewModelScope.launch {
            profileStore.saveProfile(updated)
            val app = getApplication<Application>()
            if (updated.hasAnyReminderEnabled) {
                SandhyaAlarmScheduler.scheduleFromProfile(app, _resolvedCity.value.first, updated)
            } else {
                SandhyaAlarmScheduler.cancelAll(app)
            }
        }
    }

    fun sendTestNotification(): Boolean =
        SandhyaAlarmScheduler.sendTestNotification(getApplication(), _resolvedCity.value.first.displayName)

    fun setSandhyaRemindersEnabled(enabled: Boolean) {
        updateNotificationSettings(userProfile.value.copy(sandhyaRemindersEnabled = enabled))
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
