# Games App - Kotlin Multiplatform Mobile (KMM)

A modern Android application built with Kotlin Multiplatform Mobile (KMM) and Jetpack Compose that allows users to discover games based on their preferred genres using the RAWG API.

## Features

- **Onboarding Screen**: Users can select their favorite game genres during the first launch
- **Games List**: Displays games filtered by selected genres with beautiful cards
- **Game Details**: Detailed view of individual games with ratings, platforms, and descriptions
- **Settings**: Users can modify their genre preferences at any time
- **Local Storage**: Genre preferences are saved locally and persist between app launches
- **Modern UI**: Built with Jetpack Compose for a smooth, modern user experience

## Architecture Decisions

### Kotlin Multiplatform Mobile (KMM)
I chose KMM over traditional Android development to create a shared business logic layer that can be reused across platforms. This approach provides several benefits:

1. **Code Reuse**: The data layer, API services, and business logic are shared between platforms
2. **Consistency**: Ensures consistent behavior across different platforms
3. **Maintainability**: Changes to business logic only need to be made once
4. **Future Scalability**: Easy to extend to iOS or other platforms in the future

### Clean Architecture
The project follows Clean Architecture principles with clear separation of concerns:

- **Data Layer**: API services, repositories, and local storage
- **Domain Layer**: Business logic and data models
- **Presentation Layer**: UI components, ViewModels, and navigation

### Dependency Injection with Koin
Koin was chosen for dependency injection because:
- It's lightweight and easy to set up
- Works seamlessly with KMM
- Provides compile-time safety
- Has excellent Compose integration

### State Management
The app uses StateFlow for reactive state management:
- ViewModels expose StateFlow for UI state
- UI components observe state changes reactively
- Ensures consistent state across configuration changes

### Navigation
Jetpack Navigation Component is used for type-safe navigation:
- Compose integration for modern navigation
- Type-safe argument passing
- Proper back stack management

## Technical Stack

- **Kotlin Multiplatform Mobile (KMM)**
- **Jetpack Compose** for UI
- **Ktor** for networking
- **Kotlinx Serialization** for JSON parsing
- **Koin** for dependency injection
- **StateFlow** for state management
- **Jetpack Navigation** for navigation
- **Coil** for image loading

## Setup Instructions

1. Clone the repository
2. Open the project in Android Studio
3. Replace `YOUR_API_KEY_HERE` in `RawgApiService.kt` with your actual RAWG API key
4. Build and run the project

## API Key Setup

To use the RAWG API, you need to:
1. Visit [RAWG API](https://rawg.io/apidocs)
2. Sign up for a free account
3. Get your API key
4. Replace the placeholder in the code

## Project Structure

```
kmm/
├── androidApp/                 # Android-specific code
│   ├── src/main/java/
│   │   └── com/example/kmm/
│   │       ├── ui/             # UI components and screens
│   │       ├── di/             # Dependency injection
│   │       └── MainActivity.kt
│   └── build.gradle.kts
├── shared/                     # Shared KMM code
│   └── src/commonMain/kotlin/
│       └── com/example/kmm/shared/
│           ├── data/           # Data layer
│           ├── domain/         # Domain models
│           └── di/             # Shared DI modules
└── build.gradle.kts
```

## Future Enhancements

- iOS support using the shared KMM module
- Offline caching with Room database
- Push notifications for new game releases
- User authentication and personalized recommendations
- Dark theme support
- Search functionality
- Favorites system

## Contributing

Feel free to submit issues and enhancement requests!
