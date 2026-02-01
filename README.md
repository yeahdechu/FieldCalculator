# FieldCalculator

Polygon area measurement Android app. Tap points on a Google Map to form a polygon and instantly calculate its area using spherical geometry.

## Features

- **Tap-to-measure**: Tap on the map to place vertices; area updates in real-time
- **Spherical geometry**: Uses `SphericalUtil.computeArea()` for accurate earth-surface calculations
- **Snap-to-close**: Automatically closes the polygon when tapping near the starting point
- **Undo / Redo**: Easily correct mistakes during outdoor field work
- **Unit switching**: m², hectares, acres, 亩 (mu), ft²
- **Multiple map types**: Hybrid, Satellite, Terrain, Normal
- **GPS positioning**: Center the map on your current location
- **Localization**: English, 中文, Português (BR), Español, العربية

## Tech Stack

- Kotlin + Jetpack Compose
- Google Maps SDK + Maps Compose
- Google Maps Utils (SphericalUtil)
- Fused Location Provider
- Material 3 (Material You)

## Setup

1. Get a Google Maps API key from [Google Cloud Console](https://console.cloud.google.com/)
2. Create `secrets.properties` in the project root:
   ```
   MAPS_API_KEY=your_api_key_here
   ```
3. Build and run:
   ```
   ./gradlew assembleDebug
   ```

## Project Structure

```
app/src/main/java/com/fieldcalculator/app/
├── MainActivity.kt                  # Entry point
├── data/model/
│   ├── AreaUnit.kt                  # Area unit enum with conversions
│   └── MapState.kt                  # UI state data class
├── ui/
│   ├── theme/Theme.kt               # Material 3 theme
│   ├── map/
│   │   ├── MapScreen.kt             # Main map composable
│   │   └── MapViewModel.kt          # State management
│   └── components/
│       ├── AreaInfoPanel.kt          # Bottom area display panel
│       └── MapActionButtons.kt       # FAB action buttons
└── util/
    ├── GeoCalculator.kt             # Spherical geometry calculations
    └── NumberFormat.kt              # Number formatting utilities
```

## License

MIT
