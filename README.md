# Mosque Finder

A native Android app that shows mosques on a map and lets you keep your own
private record of each one — prayer times (calculated automatically from the
mosque's location), Khutbah time, school of thought, facilities, the imam's
profile, a photo, a YouTube link, and the president's phone number.

All data is **local and personal to your device**. There is no server, no
account, and no sync. Nothing you enter ever leaves the phone.

## Tech stack

- **Kotlin + Jetpack Compose** (Material 3) for the UI
- **osmdroid** (OpenStreetMap) for the map — **no API key required**
- **Room** (SQLite) for on-device storage; photos are copied into the app's
  private files directory
- A **self-contained prayer-time calculator** (a pure-Kotlin port of the
  standard PrayTimes astronomical algorithm) — works fully offline, no library

## Requirements

- Android Studio (Koala / 2024.1 or newer recommended)
- **JDK 17** (bundled with recent Android Studio versions)
- Android SDK Platform 34
- Gradle **8.7** and Android Gradle Plugin **8.5.2** — Gradle is downloaded
  automatically by the wrapper on first sync
- A device or emulator running **Android 7.0 (API 24)** or higher

## Open and run

1. Unzip the project.
2. In Android Studio choose **File ▸ Open** and select the `MosqueFinder` folder.
3. Let Gradle sync — it will download all dependencies (first run needs internet).
4. Press **Run** ▶ on a device or emulator.

> The map needs internet to download map tiles the first time you view an area.
> Everything else, including prayer-time calculation, works offline.

## How to use

- The map opens centered on a default location; pan/zoom anywhere.
- Tap the location button (bottom-left) to center on your current position
  (grant the location permission when asked).
- Move the map so the gold pin in the center sits on a mosque, then tap
  **Add mosque here** to create it and fill in the form.
- Tap any mosque marker to see its details and today's prayer times.
- Use the edit (✏️) and delete (🗑️) actions in the detail screen's top bar.
- In the detail screen, tap the president's number to dial, or the YouTube
  button to open the channel.

## Prayer-time settings

Each mosque stores its own **calculation method** (Muslim World League, ISNA,
Egyptian, Umm al-Qura, Karachi, Tehran, Ja'fari) and **school of thought**.
Hanafi uses the Asr shadow factor of 2; the others use 1. Times are computed
from the mosque's coordinates and your device's current time zone.

## Notes and possible extensions

- **Data lifetime:** because storage is local, data is lost if the app is
  uninstalled or its data is cleared. Android's automatic backup is enabled in
  the manifest, which can restore data on reinstall on supported devices. A
  natural next feature is a manual **export/import** to a JSON file the user
  can save.
- **Auto-discovering mosques:** this version is "add your own pins." You could
  query the OpenStreetMap **Overpass API** for `amenity=place_of_worship` +
  `religion=muslim` to pre-populate nearby mosques, then let the user attach
  their personal details to those pins. The personal data would still stay
  local — only the pin coordinates would come from outside.
- **Per-mosque manual time override:** prayer times are calculated. If a mosque
  announces a fixed Iqamah time that differs, you could add optional manual
  override fields.

## Project layout

```
app/src/main/java/com/example/mosquefinder/
  MainActivity.kt          screen-state navigation + photo picker
  MosqueApp.kt             osmdroid initialization
  data/                    Room entity, DAO, database, repository
  prayer/PrayerTimes.kt    offline prayer-time calculator
  ui/                      MapScreen, MosqueFormScreen, MosqueDetailScreen,
                           MosqueViewModel, theme/
```
