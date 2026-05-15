# Kelvin — Weather App

> A clean, minimal Android weather app built with Jetpack Compose and Clean Architecture.  
> Shows current conditions and a 7-day forecast for your location or any searched city, with configurable push notifications.

---

## Features

- **Current weather** — temperature, feels-like, wind speed, humidity, condition
- **7-day forecast** — daily high/low, condition, precipitation probability
- **City search** — search any city worldwide and save it as the active location
- **GPS auto-detection** — falls back to device location when no city is saved
- **Push notifications** — periodic weather updates via WorkManager (1 h / 3 h / 6 h / 12 h interval)
- **Localization** — English and Russian, switchable in-app without leaving to system settings
- **Adaptive icon** — custom thermometer icon with dark-blue gradient background
- **Edge-to-edge UI** — full-bleed design with dynamic gradient backgrounds per weather condition

---

## Architecture

The project follows **Clean Architecture** with a strict layer separation:

```
┌─────────────────────────────────────────────┐
│                   app                        │  Compose UI · ViewModels · WorkManager
├──────────────┬──────────────────────────────┤
│  data:weather│ data:location │ data:places  │  Repository implementations · Room · Retrofit
├──────────────┴──────────────────────────────┤
│              core:network  core:database     │  HTTP client · Room setup · DI
│              core:common                     │  AppError · DispatcherProvider
├─────────────────────────────────────────────┤
│                  domain                      │  Use cases · Repository interfaces · Models
│           (pure Kotlin JVM module)           │
└─────────────────────────────────────────────┘
```

### Layer responsibilities

| Layer | Module | Responsibility |
|---|---|---|
| **Presentation** | `app` | Compose screens, ViewModels, navigation, notifications |
| **Data** | `data:weather` | Open-Meteo API + Room cache, staleness refresh |
| **Data** | `data:location` | Fused Location Provider, permission guard |
| **Data** | `data:places` | Geocoding API, saved-location Room DAO |
| **Core** | `core:network` | Retrofit + OkHttp + Kotlinx Serialization |
| **Core** | `core:database` | Room database, shared entity config |
| **Core** | `core:common` | `AppError` sealed hierarchy, `DispatcherProvider` |
| **Domain** | `domain` | Use cases, repository contracts, domain models |

### Data flow

```
UI State (StateFlow)
     ^
     │  collect
ViewModel
     │  invoke
Use Case  ──────────────► Repository (interface)
                                │  impl
                         Data module
                         ┌──────┴──────┐
                      Network        Room DB
                    (Retrofit)      (cache)
```

---

## Tech Stack

### Core

| Technology | Version |
|---|---|
| Kotlin | 2.2.10 |
| Android Gradle Plugin | 9.2.1 |
| KSP | 2.2.10-2.0.2 |
| Min SDK / Target SDK | 24 / 36 |

### UI

| Library | Version |
|---|---|
| Jetpack Compose BOM | 2026.02.01 |
| Material 3 | (BOM) |
| Activity Compose | 1.13.0 |
| Navigation Compose | 2.9.0 |
| Lifecycle ViewModel Compose | 2.10.0 |
| Material Icons Extended | (BOM) |

### Dependency Injection

| Library | Version |
|---|---|
| Hilt Android | 2.59.2 |
| Hilt Navigation Compose | 1.2.0 |
| Hilt Work | 1.2.0 |

### Networking

| Library | Version |
|---|---|
| Retrofit 2 | 2.11.0 |
| OkHttp Logging Interceptor | 4.12.0 |
| Kotlinx Serialization JSON | 1.7.3 |
| Retrofit Kotlinx Serialization Converter | 1.0.0 |

### Storage & Background

| Library | Version |
|---|---|
| Room | 2.7.0 |
| WorkManager | 2.10.1 |
| Play Services Location | 21.3.0 |

### Async

| Library | Version |
|---|---|
| Kotlinx Coroutines | 1.9.0 |

### Testing

| Library | Version |
|---|---|
| JUnit 4 | 4.13.2 |
| MockK | 1.14.2 |
| Turbine | 1.1.0 |
| Kotlinx Coroutines Test | 1.9.0 |

---

## Project Structure

```
Kelvin/
├── app/
│   └── src/main/
│       ├── java/com/topit/kelvin/
│       │   ├── MainActivity.kt          # Single activity, screen state machine
│       │   ├── KelvinApp.kt             # Application — Hilt + WorkManager init, notification channel
│       │   ├── notification/
│       │   │   └── NotificationScheduler.kt
│       │   ├── worker/
│       │   │   └── WeatherNotificationWorker.kt
│       │   └── ui/
│       │       ├── WeatherViewModel.kt
│       │       ├── WeatherUiState.kt
│       │       ├── PlacesViewModel.kt
│       │       ├── PlacesUiState.kt
│       │       ├── WeatherConditionExt.kt  # emoji / labelRes / gradientColors
│       │       ├── home/HomeScreen.kt
│       │       ├── search/CitySearchScreen.kt
│       │       ├── settings/SettingsScreen.kt
│       │       ├── permission/PermissionScreen.kt
│       │       └── theme/
│       └── res/
│           ├── drawable/               # Adaptive icon layers (vector)
│           ├── mipmap-anydpi[-v26]/    # Adaptive + legacy icon definitions
│           ├── values/strings.xml      # English strings
│           ├── values-ru/strings.xml   # Russian strings
│           └── xml/locales_config.xml
│
├── domain/                             # Pure Kotlin JVM module — no Android deps
│   ├── model/
│   │   ├── Coordinates · LocationInfo
│   │   ├── WeatherCondition (enum)
│   │   ├── CurrentWeather · DailyForecast · WeatherSnapshot
│   │   └── PlaceResult
│   ├── repository/
│   │   └── LocationRepository · WeatherRepository · PlacesRepository
│   └── usecase/
│       └── GetCurrentLocation · ObserveForecast · RefreshForecast
│           SearchPlaces · SaveLocation · GetSavedLocation
│
├── data/
│   ├── weather/    WeatherRepositoryImpl · Open-Meteo API · Room cache
│   ├── location/   LocationRepositoryImpl · FusedLocationProviderClient
│   └── places/     PlacesRepositoryImpl · Geocoding API · SavedLocation DAO
│
├── core/
│   ├── common/     AppError · DispatcherProvider
│   ├── network/    RetrofitClient · OkHttpClient · NetworkModule
│   └── database/   KelvinDatabase · DatabaseModule
│
└── gradle/
    └── libs.versions.toml              # Centralized version catalog
```

---

## Getting Started

### Requirements

- Android Studio Meerkat (2025.1.1) or later
- JDK 17+
- Android device / emulator with API 24+

### Clone & run

```bash
git clone https://github.com/your-username/Kelvin.git
cd Kelvin
./gradlew assembleDebug
```

### Permissions

| Permission | When |
|---|---|
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | On first launch — required to show weather for the current location |
| `POST_NOTIFICATIONS` | When enabling weather notifications in Settings (Android 13+) |

---

## Screens

| Home | City Search | Settings |
|---|---|---|
| Dynamic gradient background based on current weather condition and time of day. Current temperature, feels-like, wind, humidity, and a 7-day forecast strip. Pull-to-refresh supported. | Debounced search with autocomplete results showing city, region, and country. Tap any result to save it as the active location. | Language selector (English / Russian). Notification toggle with interval picker (1 h / 3 h / 6 h / 12 h). |

---

## Notifications

Weather notifications are delivered by a **WorkManager** periodic task. On each firing it reads the latest cached forecast from Room (no background GPS required), applies the user's chosen language, and posts a notification with current temperature and condition.

- Channel is registered in `KelvinApp.onCreate()`
- `HiltWorkerFactory` is provided via `Configuration.Provider` — Hilt injects use cases directly into the worker
- Rescheduled automatically when the interval is changed or notifications are re-enabled
- Gracefully skips firing if no city has been saved yet

---

## Localization

All user-visible strings live in `values/strings.xml` (English) and `values-ru/strings.xml` (Russian). The chosen language is stored in `SharedPreferences` and applied in `Activity.attachBaseContext()` via `createConfigurationContext()`. Switching the language calls `recreate()` to reload resources.

---

## License

```
MIT License — see LICENSE for details.
```
