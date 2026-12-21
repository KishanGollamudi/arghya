# Arghya · अर्घ्य — Offline-First Vedic Panchangam, Trikala Sandhya & Stotra Companion

**Arghya (`com.kishan.arghya`)** — **v1.1** — is a calm, distraction-free, **100% offline-first** Android companion for daily **Trikala Sandhyavandanam**, **Drik Panchangam**, **personalized Sankalpa**, **Yagnopavita Dharana**, and **Vedic Stotra recitation**.

Designed around a serene **Warm Paper (`#FBF8F1`)**, **Saffron (`#C86D1F`)**, **Sandalwood Dark (`#161513`)**, and optional **AMOLED True-Black (`#000000`)** Material 3 palette, Arghya runs with **zero Firebase, zero cloud accounts, zero API keys, zero ads, and zero trackers**. Your family profiles, birth details, custom stotras, bookmarks, and ritual settings stay strictly private on your device inside Room and Jetpack DataStore.

> **Direct Android APK Download:** Grab the latest signed release (`arghya.apk`) from the [GitHub Releases page](https://github.com/KishanGollamudi/arghya/releases).

---

## Screenshots (v1.1)

| Vedic Identity & Live Preview | Today · Solar Arc & Calm Layout | Full-Screen Sankalpa | Yagnopavita Dharana Flow | Sloka Reader · Vedic Swaras |
| :---: | :---: | :---: | :---: | :---: |
| ![Vedic Identity Onboarding and Live Sankalpa Preview](docs/screenshots/01-onboarding.png) | ![Today Panchangam with Solar Arc and Family Switcher](docs/screenshots/02-today-panchang.png) | ![Full-Screen Sankalpa Mantra in Devanagari, Telugu, and IAST](docs/screenshots/03-sankalpa-fullscreen.png) | ![5-Step Yagnopavita Dharana Guided Flow with Haptic Japa Counter](docs/screenshots/04-yagnopavita-flow.png) | ![AMOLED Sloka Reader with Color-Coded Vedic Swaras](docs/screenshots/05-sloka-reader-swara.png) |

---

## What's New in v1.1

- **Auto Twilight & AMOLED True-Black Modes:** Switch automatically between **Warm Paper** during daylight and **Sandalwood Dark** between sunset and sunrise using the local `PanchangEngine`, or enable **AMOLED True-Black (`#000000`)** with muted amber/saffron accents for low-light altar recitation.
- **In-Verse Swara Color Coding:** Optional reader toolbar toggle subtly tints **Anudātta (`॒`)**, **Svarita (`॑`)**, and **Dīrgha Svarita (`᳚`)** syllables in Devanagari without disrupting ligature shaping.
- **Quick Family Profile Switcher Sheet:** Tap the active devotee pill in the Today header to switch Sankalpa lineage across Self, Spouse, Parents, or Children from a modal bottom sheet without leaving Today.
- **Progressive Disclosure on Today:** A calm top viewport surfaces the monoline **Solar Arc**, active Sandhya countdown, Tithi/Nakshatra strip, and 1-tap Sankalpa, while **Vrata / Upakarma Notes**, **Muhurta & Kaala**, and **Panchangam Details** expand smoothly on tap.
- **Animated Yagnopavita Dharana & Haptic Japa:** Smooth animated progress indicators, cross-faded step transitions across the 5-step ritual guide, and subtle haptic feedback on step changes and Gayatri Japa milestones (**10 / 28 / 108**).
- **Live Inline Sankalpa Preview & Empty-State Artwork:** Real-time Devanagari, Telugu, and IAST preview directly inside Onboarding & Profile forms, `48dp` minimum touch targets with `FlowRow` wrapping for large font scaling, and minimal monoline **Diya** and **Palm-Leaf Manuscript** empty states.

---

## Core Features

### 1. 100% Offline-First Privacy Philosophy
- Zero logins, zero Firebase/Firestore, zero analytics SDKs, zero ads, and zero broad storage permissions.
- All personal profiles, bookmarks, custom stotras, and preferences reside solely in local **Room (SQLite + FTS4)** and **Jetpack Preferences DataStore**.
- Export or restore everything anytime as a portable JSON file via Android's zero-permission **Storage Access Framework (`BackupManager`)**.

### 2. Vedic Identity, Transliteration & Multi-Profile Family Support
- **Live 3-Script Identity Form:** English / IAST name entry automatically transliterates in real time to **Devanagari (देवनागरी)** and **Telugu (తెలుగు)** using bundled `Noto Serif Devanagari` and `Noto Serif Telugu` fonts, with editable fields and auto-calculated or manual age.
- **Cascading Veda → Shakha & Sutra Picker:** Structured dropdowns covering Rigveda, Krishna Yajurveda, Shukla Yajurveda, Samaveda, and Atharvaveda lineages.
- **4-Field Synced Gotra & Pravara Directory:** Searchable offline catalog (`assets/gotra_pravara.json`) plus custom manual entry keeping `gotraIast`, `gotraDevanagari`, `pravaraIast`, and `pravaraDevanagari` synchronized automatically.
- **Two-Way Janma Details (`BirthChartCalculator`):** Calculate sidereal **Janma Rashi**, **Janma Nakshatra + Pada**, and **Janma Lagna** completely offline from Date of Birth, Time of Birth, and Place of Birth (60+ bundled global cities + optional `Geocoder` lookup), or choose manually. All inputs persist per profile with `remember(activeProfileId)` scoping.

### 3. Live Drik Panchangam, Auto-Kshetra Sankalpa & Muhurta Engine
- **Local VSOP87 / NOVAS Ephemeris (`io.github.cosinekitty:astronomy`):** Computes Chitra Paksha (Lahiri) Ayanamsa, topocentric Sunrise/Solar Noon/Sunset, exact Tithi/Nakshatra/Yoga/Karana transition times, Paksha, Masa, Ritu, Ayana, and Samvatsara offline.
- **Keyless Daily-Cached Drik Sync:** Optionally refreshes once per day per city in DataStore with zero API keys required, falling back silently to the local ephemeris when offline.
- **Auto-Kshetra Sankalpa (`CityKshetra.kt`):** Generates Pratah, Madhyahnika, and Sayam Sandhya Sankalpa mantras in **Devanagari, Telugu, and IAST** across Indian, UK/European, US, and APAC locations via GPS or manual city selection.
- **Muhurta & Vrata Detection:** Daily 8-segment **Rahu Kaal**, **Yamagandam**, and **Gulika Kaal**, auspicious **Abhijit Muhurta**, **Brahma Muhurta**, and Vrata/Parva flags (**Ekadashi**, **Pradosham**, **Purnima**, **Amavasya**, **Sankashti**, **Masik Shivaratri**, and **Shravana Purnima / Upakarma**).

### 4. Exact Notifications & Lead-Time Controls
- Offline `AlarmManager` + `BOOT_COMPLETED` scheduling for **Trikala Sandhya**, **Brahma Muhurta**, **Abhijit Muhurta**, **Rahu Kaal**, and **Vrata & Festival Alerts** (evening before & morning of).
- Configurable lead times (**At start / 5 / 10 / 15 / 30 min**), quiet temple-bell chime (`res/raw/temple_bell.ogg`) respecting Do Not Disturb, graceful fallback when exact alarm permission is off, and a **Send Test Notification** button in Profile.

### 5. Guided Yagnopavita Dharana & Offline FTS4 Stotra Library
- **5-Step Yagnopavita Dharana (Janeu / Jandhyam) Guide:** Achamanam, personalized Sankalpa, Dharana Mantra, Old Thread Removal, and Gayatri Japa Counter (**10 / 28 / 108** with haptics & animated progress) in Devanagari, Telugu, and IAST.
- **Instant Room FTS4 Search:** Bundled collection (*Sri Suktam*, *Purusha Suktam*, *Sankata Nashana Ganesha Stotram*, *Mahalakshmi Ashtakam*, *Hanuman Chalisa*, *Vishnu Sahasranama*, *Kalabhairava Ashtakam*, and more) plus **+ Add Custom Sloka** saved locally.

---

## Roadmap

### `v1.1` (Current)
- [x] Auto Twilight & AMOLED True-Black adaptive altar lighting
- [x] Optional in-verse Vedic Swara color coding (`Anudātta`, `Svarita`, `Dīrgha Svarita`)
- [x] Quick Family Profile Switcher modal sheet & progressive disclosure on Today
- [x] Animated 5-step Yagnopavita Dharana flow with haptic Japa milestones
- [x] Live inline Devanagari / Telugu / IAST Sankalpa preview, `48dp` accessibility targets, and monoline empty-state illustrations

### `v2.0.0` (Planned) — Offline Jyotish
- [ ] **Offline D-1 Kundali Charts:** Authentic South Indian and North Indian diamond chart rendering computed completely on-device from saved birth details
- [ ] **Vimshottari Dasha Timeline:** Offline Mahadasha / Antardasha / Pratyantardasha tree synced with Janma Nakshatra longitude
- [ ] **Gochara (Transit) Overlays:** Daily planetary transit highlights and personal Tara Bala / Chandra Bala cues

---

## Tech Stack & Architecture

- **Language & UI:** 100% Kotlin, Jetpack Compose, Material Design 3, strict edge-to-edge `WindowInsets.safeDrawing` (`statusBarsPadding()`, `navigationBarsPadding()`, `imePadding()`), adaptive `NavigationRail` on tablets/foldables.
- **Local Persistence:** Room v4 (FTS4 full-text search, non-destructive migrations, `family_profiles`, `slokas`, `yagnopavita_mantras`) + Jetpack Preferences DataStore.
- **Astronomy Engine:** `io.github.cosinekitty:astronomy` (VSOP87 / NOVAS C 3.1) + Lahiri Ayanamsa.
- **Typography:** Bundled local fonts — `Plus Jakarta Sans`, `Noto Serif Devanagari`, `Noto Sans Devanagari`, and `Noto Serif Telugu`.
- **Shrinking & Optimization:** R8 full code & resource shrinking enabled (`isMinifyEnabled = true`, `isShrinkResources = true`).

```text
app/src/main/java/com/kishan/arghya/
├── MainActivity.kt                  # Edge-to-edge Compose host, onboarding gate, BottomBar / NavigationRail
├── alarm/                           # Exact AlarmManager scheduler, receivers & BOOT_COMPLETED reschedule
├── data/
│   ├── model/                       # UserProfile, AppThemeMode, FamilyProfileEntity, PanchangData, SlokaEntity
│   └── local/                       # SlokaDatabase (Room v4 + FTS4), UserProfileStore (DataStore), BackupManager
├── domain/                          # PanchangEngine, BirthChartCalculator, SankalpaGenerator,
│                                    # DevanagariTransliterator, TeluguTransliterator, LocationHelper
└── ui/
    ├── theme/                       # Warm Paper, Sandalwood Dark, AMOLED True-Black & SwaraAccentPalette
    ├── viewmodel/ArghyaViewModel.kt # Unidirectional StateFlow state management
    ├── components/                  # ArghyaArtwork (SolarArc, Diya, Manuscript, FamilySwitcher, LivePreview),
    │                                # ArghyaComponents, ProfileSetupComponents, CityPickerSheet
    └── screens/                     # OnboardingScreen, TodayScreen, SlokasScreen, SlokaReaderScreen,
                                     # YagnopavitaScreen, ProfileScreen
```

---

## Build & Install

### Install Prebuilt APK
1. Open the [Releases page](https://github.com/KishanGollamudi/arghya/releases) and download `arghya.apk`.
2. Open the downloaded file on Android and allow installation from your browser/file manager if prompted.

### Build Locally from Source

```bash
# Run JVM unit tests (ephemeris, birth chart, Sankalpa, Auto Twilight, Swara coloring, backup)
./gradlew :app:testDebugUnitTest --tests "com.kishan.arghya.PanchangEngineAndSankalpaTest"

# Build debug APK -> app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleDebug

# Build R8-shrunk release APK
./gradlew assembleRelease
```
