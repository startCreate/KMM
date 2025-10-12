# KMM Games App

A Kotlin Multiplatform Mobile (KMM) application that displays video games from the RAWG API. The app supports both Android and iOS platforms with a shared business logic layer.

## Features

-  Browse games by genres
-  Native UI on both Android and iOS
-  Offline-first approach with local caching
-  Pull-to-refresh functionality
-  Dark/Light theme support
-  Game details with ratings and descriptions
-  Search and filter games
-  Adaptive UI for tablets

## Architecture

This app follows Clean Architecture principles with MVVM pattern:

- **Data Layer**: API services, local database, repository implementations
- **Domain Layer**: Business logic, use cases, entities
- **Presentation Layer**: UI screens, view models, UI models

See [ARCHITECTURE.md](ARCHITECTURE.md) for detailed architectural decisions.

## Technology Stack

- **Kotlin Multiplatform Mobile (KMM)**
- **Compose Multiplatform** for UI
- **SQLDelight** for local database
- **Ktor** for network requests
- **Koin** for dependency injection
- **Firebase** for crash reporting and remote config

## Project Structure

```
shared/
├── src/
│   ├── commonMain/
│   │   └── kotlin/com/example/kmm/shared/
│   │       ├── data/           # Data layer
│   │       ├── domain/         # Business logic
│   │       ├── presentation/   # UI layer
│   │       ├── di/            # Dependency injection
│   │       └── firebase/      # Firebase integration
│   ├── androidMain/           # Android-specific code
│   └── iosMain/              # iOS-specific code
├── androidApp/               # Android app module
└── iosApp/                  # iOS app module
```

## Getting Started

### Prerequisites

- Android Studio or IntelliJ IDEA
- Xcode (for iOS development)
- Kotlin 1.9.0+
- Android SDK
- iOS SDK

### Setup

1. **Clone the repository**
2. **Get RAWG API Key**:
   - Visit [RAWG API](https://rawg.io/apidocs)
   - Sign up for a free account
   - Verify your email address
   - Get your API key from the dashboard
3. **Create `api-keys.properties` file** in the root directory:
   - Replace `YOUR_RAWG_API_KEY_HERE` with your actual API key
   ```properties
   # RAWG API Configuration
   api.base.url=https://api.rawg.io
   api.key=YOUR_ACTUAL_API_KEY_HERE

   # Development environment (optional)
   api.base.url.develop=https://api.rawg.io
   api.key.develop=YOUR_DEV_API_KEY

   # Production environment (optional)
   api.base.url.production=https://api.rawg.io
   api.key.production=YOUR_PROD_API_KEY
   ```
4. **Open the project** in Android Studio
5. **Build and run** on Android or iOS

**Note**: The `api-keys.properties` file is added to git just for demonstration purposes. In a production app, consider using secure storage solutions.

## Building the Project

### Android
```bash
./gradlew :androidApp:assembleDebug
```

### iOS
```bash
./gradlew :shared:embedAndSignAppleFrameworkForXcode
```

### Shared Module Tests
```bash
./gradlew :shared:testDebugUnitTest
```

## Key Features Implementation

### Offline-First Strategy
- Games are cached locally using SQLDelight
- App works without internet connection
- Data is refreshed in the background

### Adaptive UI
- Responsive design for phones and tablets
- Dynamic column count based on screen size
- Optimized layouts for different screen sizes

### Theme Support
- Dark and light themes
- Remote configuration for default theme

### Error Handling
- Comprehensive error handling with Kotlin Result
- Crash reporting with Firebase

## Testing

The project includes comprehensive unit tests:

- **UseCase Tests**: Business logic testing with fake repositories
- **Mapper Tests**: Data transformation testing

Run tests:
```bash
./gradlew :shared:testDebugUnitTest
```

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Acknowledgments

- [RAWG API](https://rawg.io/apidocs) for game data
- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) community
- [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/) team