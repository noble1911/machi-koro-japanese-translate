# Machi Koro Card Translator

An Android app that instantly translates Japanese Machi Koro cards to English using your phone's camera.

Point your camera at any Japanese Machi Koro card and get the English name, card effect, cost, activation numbers, and card type — all in real time.

## Features

- **Camera Translation** — Point at a Japanese card, get an instant English overlay with the card name, effect text, cost, and activation numbers
- **Hand Tracker** — Tap "Add to Hand" to collect scanned cards into a visual grid with photos captured from the camera. Tap a card to review its details, long-press to remove it
- **Card Browser** — Browse the full catalog of 100+ cards with search by game version
- **Game Filtering** — Filter by Machi Koro 1 (Base, Harbor, Millionaire's Row) or Machi Koro 2 to resolve cards that share the same Japanese name across versions
- **Fuzzy Matching** — Handles imperfect OCR reads using edit-distance algorithms with confidence scoring
- **Phonetic Readings** — Shows romaji pronunciation for each card name

## Supported Games

| Game | Cards |
|------|-------|
| Machi Koro 1 — Base | All 15 establishment + 4 landmark cards |
| Machi Koro 1 — Harbor Expansion | All expansion cards |
| Machi Koro 1 — Millionaire's Row Expansion | All expansion cards |
| Machi Koro 2 | All cards |

## Screenshots

```
┌─────────────────────────────────┐    ┌─────────────────────────────────┐
│ 🎲 Machi Koro  🃏 Hand(3) 📋   │    │ ← Camera    My Hand    5 cards  │
│ [All] [MK1] [Harbor] [M.Row]   │    ├─────────────────────────────────┤
├─────────────────────────────────┤    │ ┌─────┐ ┌─────┐ ┌─────┐       │
│                                 │    │ │ 🌾  │ │ 🐄  │ │ ☕  │       │
│        Camera Preview           │    │ │Wheat│ │Ranch│ │Café │       │
│                                 │    │ │Field│ │     │ │  ×2 │       │
├─────────────────────────────────┤    │ └─────┘ └─────┘ └─────┘       │
│  Wheat Field (🌾 Primary)       │    │                                 │
│  麦畑 (mugibatake)              │    │ Long-press to remove a card     │
│  🎲 1  | Cost: 1               │    └─────────────────────────────────┘
│  [➕ Add to Hand]  Scan another │          Hand View
└─────────────────────────────────┘
       Camera Scan View
```

## How It Works

1. **OCR** — CameraX captures frames and sends them to Google ML Kit's Japanese text recognition
2. **Matching** — Recognized text is matched against the card database using a multi-strategy approach: exact match, substring match, then fuzzy edit-distance matching
3. **Display** — The best match is shown as a color-coded overlay (blue = primary industry, green = secondary, red = restaurant, purple = major establishment, gold = landmark)
4. **Hand Capture** — When you tap "Add to Hand", the app grabs a snapshot of the current camera frame and saves it alongside the card data

## Tech Stack

- **Kotlin** + **Jetpack Compose** (Material 3)
- **CameraX** for camera preview and frame capture
- **Google ML Kit** Japanese text recognition
- **Coil** for image loading (captured card photos)
- **MVVM** architecture with StateFlow

## Building from Source

Requires Java 21 and Android SDK.

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Run tests
./gradlew testDebugUnitTest

# Install on connected device
adb install -r app/build/outputs/apk/release/app-release.apk
```

**Requirements:**
- Android 7.0+ (API 24)
- Camera permission

## Install

Download the latest APK from the [Releases](https://github.com/noble1911/machi-koro-japanese-translate/releases) page and install it on your Android device.
