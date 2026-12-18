# GameVault – Gaming Collection Manager

GameVault is a native Android application designed to help gamers organise their video game collections, manage their backlog, track completion progress and discover what to play next.

The application was developed as part of a Mobile Applications assignment using Kotlin, Jetpack Compose and Material 3.

## Features

- Dashboard with dynamic collection statistics and recently added games.
- Game library with search, filtering and sorting.
- Detailed game information, ratings, completion progress and personal notes.
- Add, edit and delete games using a persistent Room database.
- CameraX integration for capturing and attaching photographs to games.
- Accelerometer-based random game selection through shaking the device.
- Ambient light sensor integration for automatic theme switching.
- Configurable haptic feedback and unfinished-game prioritisation.
- WorkManager background reminders based on the user's gaming backlog.
- Persistent application preferences.
- Custom light and dark Material 3 themes.
- Responsive portrait and landscape layouts.

## Application Screens

| Screen | Purpose |
|---|---|
| Dashboard | Displays collection statistics and recently added games. |
| Library | Browse, search, filter and sort the game collection. |
| Game Details | View game information, photographs, progress and ratings. |
| Add Game | Create a new game entry with input validation. |
| Edit Game | Update an existing game entry. |
| Camera | Capture, review and attach photographs to games. |
| Settings | Manage appearance, sensors and background reminders. |

## Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Declarative user interface |
| Material 3 | UI components and theming |
| Navigation Compose | Screen navigation |
| ViewModel | Application state and business logic |
| StateFlow | Reactive state management |
| Room | Persistent local database |
| CameraX | Camera preview and image capture |
| SensorManager | Accelerometer and ambient light sensor integration |
| WorkManager | Background reminder scheduling |
| SharedPreferences | Persistent application settings |
| Git and GitHub | Version control |
| Figma | Wireframing and interactive prototyping |

## Application Architecture

GameVault separates its user interface, application state, database operations and device integrations into dedicated packages.

```text
com.example.gamevault/
├── MainActivity.kt
├── data/
│   ├── Game.kt
│   ├── GameDao.kt
│   └── GameDatabase.kt
├── viewmodel/
│   └── GameViewModel.kt
├── ui/
│   ├── screens/
│   │   ├── DashboardScreen.kt
│   │   ├── LibraryScreen.kt
│   │   ├── GameDetailsScreen.kt
│   │   ├── GameFormScreen.kt
│   │   ├── CameraScreen.kt
│   │   ├── SettingsScreen.kt
│   │   └── PhotoUtils.kt
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
├── sensors/
│   └── DeviceSensors.kt
└── workers/
    ├── BacklogReminderWorker.kt
    └── ReminderScheduler.kt
```

The application uses ViewModel and StateFlow to expose reactive application state to Compose screens. Room provides persistent game storage, while SharedPreferences stores user configuration.

## Database Operations

GameVault supports all four CRUD operations:

- **Create:** Add new games to the collection.
- **Read:** Retrieve and display stored games.
- **Update:** Edit game information, completion progress and photographs.
- **Delete:** Remove games following user confirmation.

Collection data remains available after the application is closed and reopened.

## Device Integration

### Camera

CameraX provides a live camera preview, image capture and photograph review. Captured photographs are stored locally and associated with game entries. EXIF orientation correction is used when displaying captured images.

### Accelerometer

When enabled, shaking the device on the Dashboard or Library selects a random game and opens its Details screen. Users can prioritise unfinished games and enable haptic feedback.

### Ambient Light Sensor

Adaptive lighting automatically changes the application theme according to surrounding light levels.

- Below 40 lux: dark theme.
- Above 100 lux: light theme.
- Between these thresholds: retain the current theme.

Users can disable adaptive lighting and select a theme manually.

### WorkManager

Background reminders query the Room database for games with Backlog status. Notifications are generated when eligible games exist and notification permission has been granted.

Supported reminder frequencies include daily, weekly and every 30 days. A one-time test reminder is also available.

Periodic delivery times are approximate and subject to Android background scheduling restrictions.

## Installation and Running

### Requirements

- Android Studio with the required Android SDK and Gradle support.
- Android 8.0 (API 26) or later.
- A physical Android device is recommended for camera and sensor testing.

### Setup

1. Clone the repository:

```bash
git clone https://github.com/S00266759/GameVault.git
```

2. Open the GameVault project in Android Studio.
3. Allow Gradle to synchronise the project dependencies.
4. Connect an Android device with USB debugging enabled or configure a compatible emulator.
5. Select the device and press Run.
6. Grant camera and notification permissions when requested.

The application starts with an empty collection. Games can be added through the Dashboard or Library.

## Design and Prototype

The application was planned using Figma wireframes and an interactive prototype covering the main screens, navigation flows, interface states, responsive layouts and light and dark themes.

[Figma – GameVault Wireframes and Prototype](https://www.figma.com/proto/FnVob8OTwt3fFPF532J9Dp/GameVault-%E2%80%93-Mobile-App-Wireframes---Prototype?node-id=2-2&t=pKU2IieLCjvFVAvv-1&scaling=scale-down&content-scaling=fixed&page-id=0%3A1&starting-point-node-id=2%3A2&show-proto-sidebar=1)

The visual identity uses a dark green background, lime green accents, rounded Material 3 components and consistent typography.

## Testing

Manual functional testing was performed on a physical Samsung Galaxy S25 Android device.

| Test Area | Result |
|---|---|
| Screen navigation | Pass |
| Required field validation | Pass |
| Room CRUD operations | Pass |
| Database persistence | Pass |
| Search, filtering and sorting | Pass |
| Light and dark themes | Pass |
| Portrait and landscape rotation | Pass |
| Camera preview and capture | Pass |
| Photograph display and persistence | Pass |
| Accelerometer game selection | Pass |
| Ambient light theme switching | Pass |
| Persistent application preferences | Pass |
| Notification permission | Pass |
| One-time WorkManager reminder | Pass |
| Reminder frequency selection | Pass |

Full daily, weekly and monthly reminder intervals were not observed during the available testing period. The one-time reminder was used to verify background worker execution and notification delivery.

## Known Limitations

- Collection information is stored locally without cloud synchronisation.
- Game information must be entered manually.
- Camera and sensor functionality depends on device hardware availability.
- Periodic notifications are subject to Android background scheduling.
- Testing was primarily conducted on one physical Android device.

## Project Information

**Application:** GameVault

**Version:** 1.0.0

**Module:** Mobile Applications

**Project type:** Academic Android application

**Repository:** https://github.com/S00266759/GameVault
