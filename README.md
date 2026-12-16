# Arghya · अर्घ्य — Offline-First Vedic Panchangam, Trikala Sandhya & Stotra Companion

**Arghya (`com.kishan.arghya`)** is a calm, distraction-free, 100% offline-capable Android companion for daily **Trikala Sandhyavandanam**, **Drik Panchangam**, **personalized Sankalpa**, and **Vedic Stotra recitation**. Crafted in a Warm Paper / Ivory (`#FAF7F2`) and Sandalwood Dark (`#161513`) Material 3 design system, Arghya runs with **zero API keys, zero logins, zero ads, and zero cloud tracking**—keeping your family lineage and spiritual practice completely private on your device.

> **Direct Android APK Download:** Grab the latest signed build (`arghya.apk`) from the [GitHub Releases page](https://github.com/KishanGollamudi/arghya/releases).

---

## Visual Preview

| First-Launch Onboarding & Janma Chart | Today · Sandhya, Vrata & Muhurta | Full-Screen Daily Sankalpa | Offline FTS4 Slokas Library | Sloka Reader · Vedic Swara |
| :---: | :---: | :---: | :---: | :---: |
| ![Onboarding & Birth Chart Calculator](docs/screenshots/01-onboarding.png) | ![Today Panchang & Trikala Sandhya](docs/screenshots/02-today-panchang.png) | ![Full-Screen Sankalpa Mantra](docs/screenshots/03-sankalpa-fullscreen.png) | ![Offline FTS4 Slokas Library](docs/screenshots/04-slokas-library.png) | ![Sri Suktam with Vedic Swara Marks](docs/screenshots/05-sloka-reader-swara.png) |

---

## Core Features

### 1. Dual-Engine Astronomical Panchangam (`PanchangEngine` + Keyless Drik Sync)
- **Offline VSOP87 / NOVAS Ephemeris**: Powered locally by `io.github.cosinekitty:astronomy` with **Chitra Paksha (Lahiri) Ayanamsa**, calculating topocentric **Sunrise**, **Solar Noon**, **Sunset**, geocentric **Tithi** (with exact root-found end times via `searchMoonPhase`), **Nakshatra**, **Yoga**, **Karana**, **Paksha**, **Masa**, **Ritu**, **Ayana**, and **Samvatsara** completely offline.
- **Keyless Daily-Cached Drik Sync**: Automatically upgrades today's Panchangam with keyless JPL DE421 Drik Panchang endpoints cached once per day per city in Jetpack DataStore, falling back seamlessly to local VSOP87 math when offline.

### 2. Public User Onboarding & Offline Birth Chart Calculator (`BirthChartCalculator`)
- **First-Launch Setup Wizard**: Welcomes any new user with a 3-step Warm Paper wizard (plus a **"Skip for now"** option and re-entry from Profile).
- **Two-Way Janma Details**:
  - **Calculate from Birth Details (100% Offline)**: Enter Date of Birth, Time of Birth, and Place of Birth (searchable 60+ city offline database across India, UK/EU, US & APAC, plus optional `Geocoder` lookup) to compute **Sidereal Moon → Janma Rashi (1–12), Janma Nakshatra (1–27) + Pada (1–4)** and **Sidereal Ascendant → Janma Lagna (1–12)** using Local Sidereal Time, IAU obliquity, and Lahiri Ayanamsa.
  - **Enter Manually**: Clean bilingual pickers for Janma Rashi, Janma Nakshatra, Janma Lagna, and optional Pada.
- **Lineage Auto-Fill & Transliteration**: Automatic phonetic Latin-to-Devanagari name helper (`DevanagariTransliterator`), searchable Gotra & Pravara directory (`assets/gotra_pravara.json`) with custom manual entry, and Veda/Sutra presets (Krishna Yajurveda Apastamba/Bodhayana, Shukla Yajurveda, Rigveda, Samaveda, and General Smarta).
- **Multi-Profile Family Support**: Save and switch between **Self, Spouse, Parents, and Children** in Room (`family_profiles`), with 1-tap switching right inside the Today Sankalpa card.

### 3. Dynamic Location-Aware Sankalpa & Auto-Kshetra Mapping
- Generates complete **Pratah, Madhyahnika, and Sayam Sandhya Sankalpa** mantras in **Devanagari (देवनागरी)** with a 1-tap **English (IAST)** transliteration toggle, copy-to-clipboard, and full-screen wake-lock reading mode.
- **Travel / Auto-Kshetra Mapping (`CityKshetra.kt`)**: Resolves device GPS or manual city selection into traditional Sanskrit Kshetra phrases across major Indian cities (Hyderabad, Bengaluru, Chennai, Mumbai, Delhi, Kashi, Tirupati) as well as **London & 10 UK/European cities** (`क्रौञ्चद्वीपे, पश्चिमदेशे`) with offline bounding-box fallback.

### 4. Exact Trikala Sandhya Alarms, Vrata Alerts & Muhurta / Kaala Windows
- **Shifting Daily Sandhya Alarms**: `AlarmManager` + `BOOT_COMPLETED` scheduling (`SandhyaAlarmScheduler`, `SandhyaAlarmReceiver`, `BootCompletedReceiver`) recomputes each day's solar shifts and alerts 10 minutes before Pratah, Madhyahnika, and Sayam Sandhya with a gentle temple bell chime (`res/raw/temple_bell.ogg`) that respects Do Not Disturb and falls back gracefully when exact alarm permission is disabled.
- **Vrata & Lunar Observance Badges**: Offline detection for **Ekadashi**, **Pradosham**, **Purnima**, **Amavasya**, **Sankashti Chaturthi**, and **Masik Shivaratri**.
- **Muhurta & Kaala Card**: Computes exact weekday 8-segment **Rahu Kaal**, **Yamagandam**, and **Gulika Kaal** plus auspicious noon **Abhijit Muhurta** (`solarNoon ± dayDuration / 30`).

### 5. Offline Room FTS4 Sloka Library, Vedic Swara Marks & JSON Backup
- **Instant Full-Text Search (FTS4)**: Bundled offline collection including *Sri Suktam*, *Purusha Suktam*, *Sankata Nashana Ganesha Stotram*, *Mahalakshmi Ashtakam*, *Hanuman Chalisa*, *Ghora Kashtoddharana Stotram*, *Siddha Mangala Stotram*, *Vishnu Sahasranama*, and *Kalabhairava Ashtakam*.
- **Authentic Vedic Swara Notation**: Bundles full Devanagari `Noto Serif Devanagari` (`noto_serif_devanagari.ttf`) with **Anudatta (`॒`), Svarita (`॑`), and Dirgha Svarita (`᳚`)** marks rendered at generous `1.75em` line height so accents never clip.
- **Custom Slokas & SAF JSON Backup/Restore**: Add personal stotras directly into the Room FTS4 database (`+ Add Sloka`), and export or restore all saved family profiles, preferences, bookmarks, and custom slokas as a portable JSON file via Android's Storage Access Framework (`BackupManager`).

---

## Technical Architecture

```text
app/src/main/java/com/kishan/arghya/
├── MainActivity.kt                     # Edge-to-edge Compose host, adaptive BottomBar / NavigationRail, Onboarding gate
├── alarm/
│   ├── SandhyaAlarmScheduler.kt        # Daily shifting Trikala Sandhya AlarmManager scheduler + notification channel
│   ├── SandhyaAlarmReceiver.kt         # Fires quiet temple-bell alert & schedules next day's window
│   └── BootCompletedReceiver.kt        # Re-schedules alarms after device reboot
├── data/
│   ├── model/                          # PanchangData, UserProfile, FamilyProfileEntity, SlokaEntity, CityKshetra
│   └── local/                          # SlokaDatabase (Room v3 + FTS4 + Migrations), UserProfileStore (DataStore),
│                                       # PanchangRepository (keyless Drik + offline fallback), BackupManager (SAF JSON v2)
├── domain/
│   ├── PanchangEngine.kt               # VSOP87 / NOVAS ephemeris, Lahiri Ayanamsa, Tithi root-finding, Muhurta & Vrata
│   ├── BirthChartCalculator.kt         # Offline Sidereal Moon (Rashi/Nakshatra/Pada) & Ascendant (Lagna) calculator
│   ├── SankalpaGenerator.kt            # Dynamic Devanagari + IAST Sankalpa assembler
│   ├── DevanagariTransliterator.kt     # Phonetic English-to-Devanagari name helper
│   └── LocationHelper.kt               # Play Services FusedLocation + Geocoder + offline Kshetra fallback
└── ui/
    ├── theme/                          # Warm Paper (#FAF7F2) & Sandalwood Dark (#161513) Material 3 theme + Noto Serif Devanagari
    ├── viewmodel/ArghyaViewModel.kt    # Unidirectional StateFlow architecture
    ├── components/                     # PaperCard, ScriptTogglePill, CityPickerSheet, ProfileSetupComponents
    └── screens/                        # OnboardingScreen, TodayScreen, SlokasScreen, SlokaReaderScreen, ProfileScreen
```

### Key Build & Quality Highlights
- **Language & UI**: 100% Kotlin, Jetpack Compose, Material 3, edge-to-edge `WindowInsets.safeDrawing`, adaptive `NavigationRail` on tablets/foldables.
- **Persistence**: Room v3 (non-destructive migrations + FTS4 virtual table) + Jetpack Preferences DataStore.
- **Optimization**: R8 full code shrinking & resource shrinking enabled (`isMinifyEnabled = true`, `isShrinkResources = true`) with tailored `proguard-rules.pro`.
- **Privacy & Policy**: Zero third-party analytics, zero broad storage permissions (uses zero-permission SAF `CreateDocument` / `OpenDocument`), and least-privilege runtime permissions (`ACCESS_COARSE_LOCATION`/`ACCESS_FINE_LOCATION`, `POST_NOTIFICATIONS`).

### Building Locally

```bash
# Run JVM unit tests (ephemeris, birth chart, Sankalpa, Muhurta, Vrata, Auto-Kshetra)
./gradlew :app:testDebugUnitTest --tests "com.kishan.arghya.PanchangEngineAndSankalpaTest"

# Build release APK with R8 shrinking enabled
./gradlew :app:assembleRelease
```

---

## Store Release Roadmap (Google Play Store & Apple App Store)

### Phase 1 — Google Play Store Launch (Android)
- [x] Offline-first VSOP87 + keyless Drik Panchangam & Trikala Sandhya engine
- [x] Public onboarding wizard, offline Birth Chart calculator & multi-profile family support
- [x] R8 code/resource shrinking, ProGuard rules, SAF JSON backup, and Play-policy-compliant permissions
- [x] Automated GitHub Actions APK release pipeline (`.github/workflows/release-apk.yml`)
- [ ] Configure Play App Signing upload keystore & generate signed `.aab` (`./gradlew bundleRelease`)
- [ ] Complete Play Console Data Safety form (100% on-device storage, zero data collected/shared) & Closed Testing track (14-day requirement)
- [ ] Publish Store Listing with localized English + Hindi metadata and Warm Paper screenshots

### Phase 2 — Apple App Store Expansion (iOS via Kotlin Multiplatform / SwiftUI)
- [ ] Extract shared pure-Kotlin domain layer (`PanchangEngine`, `BirthChartCalculator`, `SankalpaGenerator`, `DevanagariTransliterator`, `CityKshetra`) into a **Kotlin Multiplatform (KMP)** shared framework (`ArghyaCore.xcframework`)
- [ ] Build native **SwiftUI** presentation layer preserving the identical Warm Paper / Sandalwood design tokens, `UNUserNotificationCenter` daily shifting Trikala Sandhya notifications, and CoreLocation Kshetra mapping
- [ ] Add Home Screen & Lock Screen **WidgetKit** widgets for active Sandhya countdowns, Tithi, and Rahu Kaal
- [ ] Ship TestFlight beta followed by public Apple App Store release
