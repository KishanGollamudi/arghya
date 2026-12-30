# Arghya · अर्घ्य — Offline-First Vedic Panchangam, Trikala Sandhya & Stotra Companion

**Arghya (`com.kishan.arghya`)** — **v1.2** — is a calm, distraction-free, **100% offline-first** Android companion for daily **Trikala Sandhyavandanam**, **Yagnopavita Dharana**, **illustrated Gayatri Mudras**, **Drik Panchangam**, **personalized Sankalpa**, and **Vedic Stotra recitation**—in **English (IAST) and all 22 Eighth Schedule Indian languages**.

Designed around a serene **Warm Paper (`#FBF8F1`)**, **Saffron (`#C86D1F`)**, **Sandalwood Dark (`#161513`)**, and optional **AMOLED True-Black (`#000000`)** Material 3 palette, Arghya runs with **zero PDF viewers, zero Firebase, zero cloud accounts, zero API keys, zero ads, and zero trackers**. Your family profiles, birth details, custom stotras, Mudra practice tracker, bookmarks, and ritual settings stay strictly private on your device inside Room and Jetpack DataStore.

> **Direct Android APK Download:** Grab the latest signed release (`arghya.apk`) from the [GitHub Releases page](https://github.com/KishanGollamudi/arghya/releases).

---

## Screenshots

| Vedic Identity & Live Preview | Today · Solar Arc & Calm Layout | Full-Screen Sankalpa | Yagnopavita Dharana Flow | Sloka Reader · Vedic Swaras | Karanyāsa & Aṅganyāsa Plates | 24 Pūrva Gayatri Mudrās |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| ![Vedic Identity Onboarding and Live Sankalpa Preview](docs/screenshots/01-onboarding.png) | ![Today Panchangam with Solar Arc and Family Switcher](docs/screenshots/02-today-panchang.png) | ![Full-Screen Sankalpa Mantra in Devanagari, Telugu, and IAST](docs/screenshots/03-sankalpa-fullscreen.png) | ![12-Step Yagnopavita Dharana Guided Flow with Haptic Japa Counter](docs/screenshots/04-yagnopavita-flow.png) | ![AMOLED Sloka Reader with Color-Coded Vedic Swaras](docs/screenshots/05-sloka-reader-swara.png) | ![Illustrated Karanyasa and Anganyasa Nyasa Manuscript Plates](docs/screenshots/06-nyasa-anganyasa-karanyasa.png) | ![24 Purva Gayatri Mudras Guide with Manuscript Line-Art Cards](docs/screenshots/07-gayatri-24-mudras.png) |

---

## Highlights & Digital Ritual Engine

### 1. Full 20-Step Offline Pratah & Sayam Sandhya Runner (`RitualRunnerScreen.kt`)
- Complete structured Krishna Yajurveda digital runners backed by `ritual_pratah_sandhya.json` and `ritual_sayam_sandhya.json` (zero PDF viewers, zero network calls).
- Covers Opening Dhyanam, Achamanam (**24 Keshava names**, Smriti & Shrauta), Pranayamam, personalized **Sankalpam**, Marjanam, Mantrachamanam (**Surya** in morning / **Agni** in evening), Punar Marjanam, **Arghya Pradanam**, **Upasthanam** (Mitra / Varuna), **Karanyasa & Anganyasa**, **Gayatri Japa** (**10 / 28 / 108** with haptics), **24 Purva + 8 Uttara Mudras**, Digdevata Vandanam, Abhivadanam, and Samarpanam.
- Live profile/Panchang placeholder injection, step jump sheet, checklist badges, keep-screen-on toggle, font scaling slider, and edge-to-edge status bar inset handling.

### 2. Upgraded 12-Step Yagnopavita Dharana Guide (`YagnopavitaScreen.kt`)
- Expanded offline runner backed by `ritual_yagnopavita.json` featuring **16 Upacharas**, **Brahmachari / Grihastha** thread mode toggle, Significance & Story cards, personalized Sankalpa, Dharana & Visarjana mantras, and haptic **Gayatri Japa Counter** (**10 / 28 / 108**).

### 3. Illustrated Nyasa & 24 Purva + 8 Uttara Gayatri Mudras (`MudraGuideScreen.kt`)
- **36 bundled manuscript engraving plates** in `app/src/main/res/drawable/`:
  - **6 Karanyāsa poses** (`nyasa_karanyasa_1_angushtha.png` … `nyasa_karanyasa_6_karatala.png`)
  - **6 Aṅganyāsa / Hṛdayādi Nyāsa poses** (`nyasa_anganyasa_1_hridaya.png` … `nyasa_anganyasa_6_astra.png`)
  - **24 Pūrva Mudrās** (`mudra_01_sumukham.png` … `mudra_24_pallavam.png`)
- Rendered directly above each mantra inside a Warm Paper (`#FBF8F1`) rounded card with **tap-to-zoom modal preview** (`ManuscriptZoomDialog`), **List / Swipe Deck** toggle, step-by-step finger placement instructions, symbolism, and persisted practice progress.
- Graceful monoline Compose `Canvas` artwork fallback for items without bundled PNG plates (including the **8 Uttara Mudras**).

### 4. English (IAST) + All 22 Eighth Schedule Indian Languages (`IndicScriptTransliterator.kt`)
- **100% offline transliteration** across **23 scripts/languages**: English (IAST), Assamese, Bengali, Bodo, Dogri, Gujarati, Hindi, Kannada, Kashmiri *(RTL)*, Konkani, Maithili, Malayalam, Manipuri (Meitei Mayek), Marathi, Nepali, Odia, Punjabi (Gurmukhi), Sanskrit, Santali (Ol Chiki), Sindhi, Tamil, Telugu, and Urdu *(RTL)*.
- Quick `LanguageChip` and `LanguagePickerSheet` inside rituals, Mudra guide, and reader screens, with optional bilingual side-by-side rendering and **preserve/strip Vedic Swara** support.

---

## Core Features

### Adaptive Lighting & Vedic Swara Sight-Reading
- **Auto Twilight & AMOLED True-Black Modes:** Switches automatically between **Warm Paper (`#FBF8F1`)** during daylight and **Sandalwood Dark (`#161513`)** between sunset and sunrise using the local `PanchangEngine`, plus optional **AMOLED True-Black (`#000000`)**.
- **In-Verse Swara Color Coding:** Optional toggle subtly tints **Anudātta (`॒`)**, **Svarita (`॑`)**, and **Dīrgha Svarita (`᳚`)** marks in Devanagari without disrupting ligature shaping.

### 100% Offline-First Privacy & Family Profiles
- Zero logins, zero Firebase/Firestore, zero analytics SDKs, zero ads, and zero broad storage permissions.
- All personal profiles, bookmarks, custom stotras, Mudra progress, and preferences reside solely in local **Room (SQLite + FTS4)** and **Jetpack Preferences DataStore**, with portable JSON export/restore via **Storage Access Framework (`BackupManager`)**.
- **Live 3-Script Identity Form:** English / IAST name entry auto-transliterates in real time to **Devanagari** and **Telugu**, with cascading **Veda → Shakha & Sutra** dropdowns, searchable **Gotra & Pravara** directory (`gotra_pravara.json`), and **Quick Family Profile Switcher** sheet on Today.
- **Two-Way Janma Details (`BirthChartCalculator`):** Computes sidereal **Janma Rashi**, **Janma Nakshatra + Pada**, and **Janma Lagna** completely offline from Date, Time, and Place of Birth.

### Live Drik Panchangam, Auto-Kshetra Sankalpa & Exact Alarms
- **Local VSOP87 / NOVAS Ephemeris (`io.github.cosinekitty:astronomy`):** Chitra Paksha (Lahiri) Ayanamsa, topocentric Sunrise/Solar Noon/Sunset, exact Tithi/Nakshatra/Yoga/Karana transition times, **Rahu Kaal**, **Yamagandam**, **Gulika Kaal**, **Abhijit Muhurta**, **Brahma Muhurta**, and Vrata/Parva flags.
- **Auto-Kshetra Sankalpa (`CityKshetra.kt`):** Region-accurate Sankalpa mantras across India, UK/Europe, US, and APAC via GPS or manual city selection.
- **Exact Alarms (`AlarmManager` + `BOOT_COMPLETED`):** Reminders for Trikala Sandhya, Brahma Muhurta, Abhijit Muhurta, Rahu Kaal, and Vrata/Festival alerts with quiet temple-bell chime (`res/raw/temple_bell.ogg`).
- **Offline FTS4 Stotra Library:** Bundled stotras (*Sri Suktam*, *Purusha Suktam*, *Sankata Nashana Ganesha Stotram*, *Mahalakshmi Ashtakam*, *Hanuman Chalisa*, *Vishnu Sahasranama*, *Kalabhairava Ashtakam*, etc.) plus **+ Add Custom Sloka**.

---

## Tech Stack & Architecture

- **Language & UI:** 100% Kotlin, Jetpack Compose, Material Design 3, strict edge-to-edge `WindowInsets.safeDrawing` (`statusBarsPadding()`, `navigationBarsPadding()`, `imePadding()`), adaptive `NavigationRail` on tablets/foldables.
- **Local Persistence:** Room v4 (FTS4 full-text search, non-destructive migrations, `family_profiles`, `slokas`, `yagnopavita_mantras`) + Jetpack Preferences DataStore.
- **Astronomy Engine:** `io.github.cosinekitty:astronomy` (VSOP87 / NOVAS C 3.1) + Lahiri Ayanamsa.
- **Typography:** Bundled local fonts — `Plus Jakarta Sans`, `Noto Serif Devanagari`, `Noto Sans Devanagari`, and `Noto Serif Telugu`.
- **Shrinking & Optimization:** R8 full code & resource shrinking enabled (`isMinifyEnabled = true`, `isShrinkResources = true`).

```text
app/src/main/
├── assets/
│   ├── ritual_pratah_sandhya.json   # 20-step Pratah Sandhya + Nyasa drawableName mapping
│   ├── ritual_sayam_sandhya.json    # 20-step Sayam Sandhya + Nyasa drawableName mapping
│   ├── ritual_yagnopavita.json      # 12-step Yagnopavita Dharana + 16 Upacharas
│   ├── mudras.json                  # 24 Purva + 8 Uttara Mudras + drawableName mapping
│   ├── gotra_pravara.json           # Gotra, Pravara & cascading Veda → Shakha/Sutra tree
│   └── slokas.json                  # Bundled stotras with Vedic Swara marks
├── res/
│   ├── drawable/                    # 36 manuscript engraving PNGs (12 Nyasa + 24 Purva Mudras)
│   ├── font/                        # Bundled TTF fonts (Plus Jakarta Sans, Noto Serif/Sans)
│   └── raw/temple_bell.ogg          # Quiet Sandhya reminder chime
└── java/com/kishan/arghya/
    ├── MainActivity.kt              # Edge-to-edge Compose host, onboarding gate, BottomBar / NavRail
    ├── alarm/                       # Exact AlarmManager scheduler, receivers & BOOT_COMPLETED
    ├── data/
    │   ├── model/                   # UserProfile, AppThemeMode, RitualModels, FamilyProfileEntity, PanchangData
    │   └── local/                   # SlokaDatabase (Room v4 + FTS4), RitualRepository, UserProfileStore, BackupManager
    ├── domain/                      # PanchangEngine, BirthChartCalculator, SankalpaGenerator,
    │                                # IndicScriptTransliterator (22+1), Devanagari/TeluguTransliterator, LocationHelper
    └── ui/
        ├── theme/                   # Warm Paper, Sandalwood Dark, AMOLED True-Black & SwaraAccentPalette
        ├── viewmodel/ArghyaViewModel.kt
        ├── components/              # MudraArtwork (+ ManuscriptZoomDialog), LanguagePickerSheet,
        │                            # ArghyaArtwork, ArghyaComponents, ProfileSetupComponents, CityPickerSheet
        └── screens/                 # OnboardingScreen, TodayScreen, RitualRunnerScreen, MudraGuideScreen,
                                     # YagnopavitaScreen, SlokasScreen, SlokaReaderScreen, ProfileScreen
```

---

## Roadmap

### `v1.2` (Current)
- [x] Full 20-step offline **Pratah Sandhya** & **Sayam Sandhya** digital runners
- [x] Upgraded 12-step **Yagnopavita Dharana** guide (16 Upacharas, Brahmachari/Grihastha toggle, Significance & Story)
- [x] 36 bundled manuscript illustration plates for **Karanyāsa**, **Aṅganyāsa**, and **24 Pūrva Mudrās** with tap-to-zoom modal preview
- [x] **English (IAST) + all 22 Eighth Schedule Indian languages** (100% offline, RTL support)
- [x] Strict edge-to-edge `statusBarsPadding()` insets across all screens and dialogs

### `v2.0.0` (Planned) — Offline Jyotish
- [ ] **Offline D-1 Kundali Charts:** South Indian and North Indian diamond charts computed completely on-device from saved birth details
- [ ] **Vimshottari Dasha Timeline:** Offline Mahadasha / Antardasha / Pratyantardasha tree synced with Janma Nakshatra longitude
- [ ] **Gochara (Transit) Overlays:** Daily planetary transit highlights and personal Tara Bala / Chandra Bala cues

---

## Build & Install

### Install Prebuilt APK
1. Open the [Releases page](https://github.com/KishanGollamudi/arghya/releases) and download `arghya.apk`.
2. Open the downloaded file on Android and allow installation from your browser/file manager if prompted.

### Build Locally from Source

```bash
# Run JVM unit tests (ephemeris, birth chart, Sankalpa, 22+1 scripts, rituals & all 36 drawables)
./gradlew :app:testDebugUnitTest --tests "com.kishan.arghya.PanchangEngineAndSankalpaTest"

# Build debug APK -> app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleDebug

# Build R8-shrunk release APK
./gradlew assembleRelease
```
