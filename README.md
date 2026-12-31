# Arghya · अर्घ्य

*100% Offline Krishna Yajurveda Sandhya Vandanam, Yagnopavita Dharana & Panchang Companion*

![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Offline-First](https://img.shields.io/badge/Offline--First-100%25_Local-C86D1F?style=flat-square)
![Platform](https://img.shields.io/badge/Android-API_24%2B-3DDC84?style=flat-square&logo=android&logoColor=white)

**Arghya (`com.kishan.arghya`)** is a calm, distraction-free Android companion for daily **Trikala Sandhyavandanam**, **Yagnopavita Dharana**, **illustrated Gayatri Mudras**, **Drik Panchangam**, **personalized Sankalpa**, and **Vedic Stotra recitation**—in **English (IAST) and all 22 Eighth Schedule Indian languages**.

Built around a serene **Warm Paper (`#FBF8F1`)**, **Saffron (`#C86D1F`)**, **Sandalwood Dark (`#161513`)**, and optional **AMOLED True-Black (`#000000`)** Material 3 palette, Arghya runs with **zero PDF viewers, zero Firebase, zero cloud accounts, zero ads, and zero trackers**. Family profiles, birth details, custom stotras, Mudra practice progress, and ritual preferences remain strictly on your device inside Room and Jetpack DataStore.

> **Direct Android APK Download:** Grab the latest signed release (`arghya.apk`) from the [GitHub Releases page](https://github.com/KishanGollamudi/arghya/releases).

---

## Screenshots

| Onboarding · Language & Theme | Today · Solar Arc & Stacked Panchangam | Full-Screen Sankalpa | Yagnopavita & 3-Mode Āchamanam |
| :---: | :---: | :---: | :---: |
| ![Onboarding flow with language picker and theme selection](docs/screenshots/01-onboarding.png) | ![Today screen with solar arc, Sandhya countdown, and stacked Tithi ending time](docs/screenshots/02-today-panchang.png) | ![Fullscreen Sankalpa card with Devanagari, Telugu, and IAST](docs/screenshots/03-sankalpa-fullscreen.png) | ![Yagnopavita Dharana step screen with status bar inset and 3-mode Achamanam selector](docs/screenshots/04-yagnopavita-flow.png) |

| Sloka Reader · Vedic Swaras | Karanyāsa & Aṅganyāsa Plates | 24 Pūrva & 8 Uttara Mudrās | App-Wide 23-Language Switch |
| :---: | :---: | :---: | :---: |
| ![AMOLED Sloka Reader with Swara color coding, font scaling, and Keep Screen On](docs/screenshots/05-sloka-reader-swara.png) | ![Pratah and Sayam Sandhya runner showing Karanyasa and Anganyasa manuscript plates](docs/screenshots/06-nyasa-anganyasa-karanyasa.png) | ![MudraGuideScreen showcasing 24 Purva Mudras and 8 Uttara Mudras with tap-to-zoom](docs/screenshots/07-gayatri-24-mudras.png) | ![App-wide localization comparing Telugu and Tamil UI, app title, bottom nav, and mantras](docs/screenshots/08-app-wide-telugu-tamil.png) |

---

## What's New & Core Features

### 20-Step Offline Pratah & Sayam Sandhya Runner + Yagnopavita Dharana
- Complete Krishna Yajurveda digital runners powered by bundled offline JSON assets (`ritual_pratah_sandhya.json`, `ritual_sayam_sandhya.json`, and `ritual_yagnopavita.json`)—no PDF viewers and no network required.
- Covers Opening Dhyanam, Achamanam, Pranayamam, personalized **Sankalpam**, Marjanam, Mantrachamanam (**Surya** morning / **Agni** evening), Punar Marjanam, **Arghya Pradanam**, **Upasthanam** (Mitra / Varuna), **Karanyasa & Anganyasa**, **Gayatri Japa** (**10 / 28 / 108** with haptics), **24 Purva + 8 Uttara Mudras**, Digdevata Vandanam, Abhivadanam, and Samarpanam.
- Upgraded 12-step **Yagnopavita Dharana** guide featuring **16 Upacharas**, **Brahmachari / Grihastha** thread mode toggle, Significance & Story tab, and edge-to-edge `statusBarsPadding()` header handling.

### 3-Mode Āchamanam Selector (*Purāṇa · Smṛti · Śrauta*)
- Switch seamlessly between **Purāṇāchamanam** (with **24 Keśava** / **12 Acyuta** variant toggle), **Smṛtyāchamanam**, and Swara-coded **Śrautāchamanam** directly inside ritual flows via `AchamanamSelectorCard`.
- Persisted locally in Jetpack DataStore and paired with physical hand/body-touch cues for every mantra line.

### 36 Illustrated Manuscript Gesture Plates
- **6 Karanyāsa poses** (`nyasa_karanyasa_1_angushtha.png` … `nyasa_karanyasa_6_karatala.png`)
- **6 Aṅganyāsa / Hṛdayādi Nyāsa poses** (`nyasa_anganyasa_1_hridaya.png` … `nyasa_anganyasa_6_astra.png`)
- **24 Pūrva Gayatri Mudrās** (`mudra_01_sumukham.png` … `mudra_24_pallavam.png`) plus **8 Uttara Mudrās** reference in `MudraGuideScreen`
- Displayed inside Warm Paper rounded cards with **tap-to-zoom preview** (`ManuscriptZoomDialog`), **List / Swipe Deck** modes, finger placement guides, symbolism, and persisted practice progress.

### App-Wide 23-Language Support (100% Offline)
- Reactive root `CompositionLocal` state (`LocalAppLanguage` / `LocalAppStrings`) switches **both** Sanskrit/mantra text (via `IndicScriptTransliterator`) **and** 100% of UI chrome—including the app title (`Arghya` → `అర్ఘ్య` in Telugu, `அர்க்ய` in Tamil), bottom navigation, chips, settings, and onboarding—immediately with zero restart.
- Supports **English (IAST)** plus **all 22 Eighth Schedule Indian languages**: Assamese, Bengali, Bodo, Dogri, Gujarati, Hindi, Kannada, Kashmiri *(RTL)*, Konkani, Maithili, Malayalam, Manipuri (Meitei Mayek), Marathi, Nepali, Odia, Punjabi (Gurmukhi), Sanskrit, Santali (Ol Chiki), Sindhi, Tamil, Telugu, and Urdu *(RTL)*.
- Non-Devanagari outputs are strictly sanitized against stray Devanagari/Vedic glyphs unless bilingual side-by-side IAST mode is enabled.

### Today's Panchangam, Adaptive Themes & Reader Comfort
- **Clean Stacked Ending Times:** Tithi, Nakshatra, Yoga, and Karana display their ending time directly underneath the primary value without crowding or parentheses, localized per language (`ends` / `ముగింపు` / `முடிவு`).
- **Local Ephemeris (`io.github.cosinekitty:astronomy`):** VSOP87 / NOVAS calculations with Chitra Paksha (Lahiri) Ayanamsa, **Solar Arc**, live **Trikala Sandhya countdown**, **Rahu Kaal**, **Yamagandam**, **Gulika Kaal**, **Abhijit Muhurta**, **Brahma Muhurta**, Vrata flags, and **Auto-Kshetra Sankalpa** across India, UK/Europe, US, and APAC.
- **Exact Alarms:** Local `AlarmManager` reminders (with `BOOT_COMPLETED` recovery) and temple-bell chime (`res/raw/temple_bell.ogg`).
- **Reading Comfort & Themes:** **Warm Paper**, **Sandalwood Dark**, **Auto Twilight** (sunset-to-sunrise switch via local Panchang times), and **AMOLED True-Black**, plus in-verse **Swara Color Coding** (*Anudātta*, *Svarita*, *Dīrgha Svarita*), **Keep Screen On**, font scaling, **108 Japa counter**, and FTS4-searchable **Sloka Library** with custom entries.
- **Multi-Profile Family & Backup:** Live English → Devanagari/Telugu identity transliteration, cascading **Veda → Shakha & Sutra** dropdowns, searchable **Gotra & Pravara** directory, offline **Janma Rashi / Nakshatra / Lagna** calculator (`BirthChartCalculator`), and local JSON backup/restore via Storage Access Framework.

---

## Tech Stack & Architecture

- **Language & UI:** Kotlin, Jetpack Compose, Material Design 3, edge-to-edge `WindowInsets.safeDrawing` (`statusBarsPadding()`, `navigationBarsPadding()`, `imePadding()`), adaptive `NavigationRail` on larger screens.
- **Local Persistence:** Room (SQLite + FTS4 full-text search) & Jetpack Preferences DataStore (zero cloud dependencies).
- **Astronomy Engine:** `io.github.cosinekitty:astronomy` (VSOP87 / Lahiri Ayanamsa).
- **Typography:** Bundled local TTFs (`Plus Jakarta Sans`, `Noto Serif Devanagari`, `Noto Sans Devanagari`, `Noto Serif Telugu`).
- **Build & Shrinking:** Gradle Kotlin DSL, R8 code & resource shrinking for release builds.

```text
app/src/main/
├── assets/
│   ├── ritual_pratah_sandhya.json   # 20-step Pratah Sandhya + Nyasa drawable mapping
│   ├── ritual_sayam_sandhya.json    # 20-step Sayam Sandhya + Nyasa drawable mapping
│   ├── ritual_yagnopavita.json      # 12-step Yagnopavita Dharana + 16 Upacharas
│   ├── mudras.json                  # 24 Purva + 8 Uttara Mudras + drawable mapping
│   ├── gotra_pravara.json           # Gotra, Pravara & Veda → Shakha/Sutra tree
│   └── slokas.json                  # Bundled stotras with Vedic Swara marks
├── res/
│   ├── drawable/                    # 36 manuscript engraving PNGs (12 Nyasa + 24 Purva Mudras)
│   ├── font/                        # Bundled TTF fonts
│   └── raw/temple_bell.ogg          # Quiet reminder chime
└── java/com/kishan/arghya/
    ├── MainActivity.kt              # Edge-to-edge host, CompositionLocal language root, BottomBar/NavRail
    ├── alarm/                       # AlarmManager scheduler, receivers & BOOT_COMPLETED
    ├── data/
    │   ├── model/                   # UserProfile, AchamanamType, AppThemeMode, RitualModels, PanchangData
    │   └── local/                   # SlokaDatabase (Room + FTS4), AchamanamCatalog, RitualRepository, UserProfileStore
    ├── domain/                      # AppStrings (+ Dravidian/Regional), IndicScriptTransliterator (23 languages),
    │                                # PanchangEngine, BirthChartCalculator, SankalpaGenerator
    └── ui/
        ├── theme/                   # Warm Paper, Sandalwood Dark, AMOLED True-Black & Swara palettes
        ├── viewmodel/ArghyaViewModel.kt
        ├── components/              # AchamanamSelectorCard, MudraArtwork, LanguagePickerSheet, RitualHubCards
        └── screens/                 # OnboardingScreen, TodayScreen, RitualRunnerScreen, YagnopavitaScreen,
                                     # MudraGuideScreen, SlokasScreen, SlokaReaderScreen, ProfileScreen
```

---

## Build & Verification

```bash
# Run JVM unit tests (ephemeris, birth chart, Sankalpa, 3-mode Achamanam, 23-language zero-leak checks & 36 drawables)
./gradlew :app:testDebugUnitTest --tests "com.kishan.arghya.PanchangEngineAndSankalpaTest"

# Build debug APK -> app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease
```

---

## Roadmap

### `v2.0.0` (Planned) — Offline Jyotish
- [ ] **Offline D-1 Kundali Charts:** South Indian and North Indian diamond charts computed completely on-device from saved birth details
- [ ] **Vimshottari Dasha Timeline:** Offline Mahadasha / Antardasha / Pratyantardasha tree synced with Janma Nakshatra longitude
- [ ] **Gochara (Transit) Overlays:** Daily planetary transit highlights
