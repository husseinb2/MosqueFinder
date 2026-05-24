# Mosque Finder

[![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-blue?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-purple?logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![API](https://img.shields.io/badge/Min_SDK-24-brightgreen)](https://developer.android.com/about/versions/nougat)
[![License](https://img.shields.io/badge/License-Private-lightgrey)]()

A native Android app that shows mosques on an interactive map and lets you keep
a private record of each one — including automatically calculated prayer times,
Khutbah schedule, school of thought, facilities, and more.

**All data stays on your device.** No server, no account, no sync. Nothing you
enter ever leaves the phone.

---

## Screenshots

<!-- Replace the placeholder comments below with actual screenshot paths -->
<!-- To add a screenshot: place the image in the screenshots/ folder, then update the src -->

<p align="center">
  <img src="screenshots/map_screen.png" alt="Map Screen" width="250" />
  &nbsp;&nbsp;
  <img src="screenshots/add_mosque.png" alt="Add Mosque" width="250" />
  &nbsp;&nbsp;
  <img src="screenshots/mosque_detail.png" alt="Mosque Detail" width="250" />
</p>

<p align="center">
  <em>Map view</em>
  &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
  <em>Add / Edit mosque</em>
  &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
  <em>Mosque details & prayer times</em>
</p>

> **Note:** Screenshots are placeholders. To add your own, place images in the `screenshots/` folder and name them `map_screen.png`, `add_mosque.png`, and `mosque_detail.png`.

---

## Features

- **Interactive map** — browse, pan, and zoom anywhere using OpenStreetMap (no API key required)
- **Add your own mosques** — place a pin on the map and fill in the details
- **Automatic prayer times** — Fajr, Sunrise, Dhuhr, Asr, Maghrib, and Isha calculated offline from coordinates
- **Multiple calculation methods** — MWL, ISNA, Egyptian, Umm al-Qura, Karachi, Tehran, Ja'fari
- **School of thought** — Hanafi (Asr shadow factor 2) vs. Shafi'i/Maliki/Hanbali (factor 1)
- **Mosque details** — Khutbah time, ladies' section, madrassah, parking, imam profile, photo, YouTube link, president's phone number
- **Quick actions** — tap to dial the president or open the YouTube channel
- **Fully offline** — prayer calculation works without internet; only map tiles need a connection on first view

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Map | osmdroid (OpenStreetMap) |
| Database | Room (SQLite) |
| Prayer times | Self-contained PrayTimes algorithm (pure Kotlin) |
| Build | Gradle 8.7 + AGP 8.5.2 + KSP |

## Requirements

- Android Studio (Koala / 2024.1 or newer recommended)
- **JDK 17** (bundled with recent Android Studio versions)
- Android SDK Platform 34
- A device or emulator running **Android 7.0 (API 24)** or higher

## Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/husseinb2/MosqueFinder.git
   ```
2. Open the `MosqueFinder` folder in Android Studio.
3. Let Gradle sync — it will download all dependencies (first run needs internet).
4. Press **Run** on a device or emulator.

> The map needs internet to download tiles the first time you view an area.
> Everything else, including prayer-time calculation, works offline.

## Usage

1. The map opens centered on a default location — pan and zoom anywhere.
2. Tap the **location button** (bottom-left) to center on your current position (grant the location permission when asked).
3. Move the map so the gold pin sits on a mosque, then tap **Add mosque here**.
4. Fill in the form and save.
5. Tap any mosque marker to see its details and today's prayer times.
6. Use the edit and delete actions in the detail screen's top bar.

## Prayer Time Settings

Each mosque stores its own calculation method and school of thought:

| Method | Fajr Angle | Isha Angle |
|--------|-----------|-----------|
| Muslim World League | 18.0 | 17.0 |
| ISNA | 15.0 | 15.0 |
| Egyptian General Authority | 19.5 | 17.5 |
| Umm al-Qura, Makkah | 18.5 | 90 min after Maghrib |
| Karachi | 18.0 | 18.0 |
| Tehran | 17.7 | 14.0 |
| Ja'fari | 16.0 | 14.0 |

Times are computed from the mosque's coordinates and your device's current time zone.

## Project Structure

```
app/src/main/java/com/example/mosquefinder/
  MainActivity.kt            Screen navigation + photo picker
  MosqueApp.kt               osmdroid initialization
  data/
    Mosque.kt                 Room entity + enums
    MosqueDao.kt              Database queries
    MosqueDatabase.kt         Room database
    MosqueRepository.kt       Data access layer
    Converters.kt             Room type converters
  prayer/
    PrayerTimes.kt            Offline prayer-time calculator
  ui/
    MapScreen.kt              Main map view
    MosqueFormScreen.kt       Add/edit mosque form
    MosqueDetailScreen.kt     Mosque details + prayer times
    MosqueViewModel.kt        UI state management
    theme/                    Material 3 theme, colors, typography
```

## Future Ideas

- **Export/Import** — save and restore mosque data as JSON
- **Auto-discover mosques** — query OpenStreetMap Overpass API for nearby mosques
- **Manual time overrides** — override calculated times with fixed Iqamah times
- **Notifications** — prayer time reminders / adhan alerts

## License

This project is private. All rights reserved.
