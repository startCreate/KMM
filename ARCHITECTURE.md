# KMM Games App - Architecture Documentation

## Overview

This is a Kotlin Multiplatform Mobile (KMM) application that displays video games from the RAWG API. The app supports both Android and iOS platforms with a shared business logic layer.

## Architecture Decisions

### 1. Clean Architecture with MVVM Pattern

**Decision**: I chose Clean Architecture with MVVM (Model-View-ViewModel) pattern.

**Reasoning**:
- **Separation of Concerns**: Each layer has a single responsibility
- **Testability**: Business logic is isolated and easy to test
- **Maintainability**: Changes in one layer don't affect others
- **Platform Independence**: Business logic works on both Android and iOS

**Structure**:
```
├── data/           # Data layer (API, Database, Repository implementations)
├── domain/         # Business logic (UseCases, Entities, Repository interfaces)
├── presentation/   # UI layer (Screens, ViewModels, UI models)
└── di/            # Dependency injection (Koin modules)
```

### 2. Repository Pattern with Offline-First Strategy

**Decision**: I implemented Repository pattern with offline-first approach.

**Reasoning**:
- **Data Consistency**: Local database provides consistent data
- **Better UX**: App works even without internet connection
- **Performance**: Fast loading from local cache
- **Reliability**: Fallback mechanism when API fails

**Implementation**:
- SQLDelight for local database, ROOM was avoided due to issues with propper KMP support and need additional time to implement workaround
- Ktor for API calls
- Repository handles both local and remote data sources

### 3. UseCase Pattern for Business Logic

**Decision**: I wrapped business logic in UseCase classes.

**Reasoning**:
- **Single Responsibility**: Each UseCase handles one specific operation
- **Reusability**: UseCases can be used by different ViewModels
- **Testability**: Easy to unit test business logic
- **Error Handling**: Centralized error handling in UseCases

**Examples**:
- `GetGenresUseCase` - Fetches game genres
- `GetGamesByGenresUseCase` - Fetches games by selected genres
- `GetGameDetailsUseCase` - Fetches detailed game information


### 4. Dependency Injection with Koin

**Decision**: I use Koin for dependency injection.

**Reasoning**:
- **Lightweight**: No code generation, pure Kotlin
- **KMP Support**: Works well with Kotlin Multiplatform
- **Easy Setup**: Simple configuration
- **Testability**: Easy to provide test dependencies

### 5. Compose Multiplatform for UI

**Decision**: I use Compose Multiplatform for the user interface.

**Reasoning**:
- **Code Sharing**: Single UI codebase for both platforms
- **Modern UI**: Declarative UI framework
- **Performance**: Efficient rendering
- **Jetpack Compose**: Familiar API for Android developers

### 6. SQLDelight for Database

**Decision**: I chose SQLDelight over Room for local database.

**Reasoning**:
- **KMP Support**: Native Kotlin Multiplatform support
- **Type Safety**: Compile-time SQL validation
- **Performance**: Efficient database operations
- **Code Generation**: Automatic model generation

### 7. Ktor for Network Requests

**Decision**: I use Ktor for API communication.

**Reasoning**:
- **KMP Support**: Works on all platforms
- **Coroutines**: Built-in coroutine support
- **Flexible**: Easy to configure and extend
- **Lightweight**: Minimal overhead

### 8. Expect/Actual Pattern for Platform-Specific Code

**Decision**: I use expect/actual pattern for platform-specific implementations.

**Reasoning**:
- **Code Sharing**: Maximum code reuse
- **Platform Integration**: Access to platform-specific APIs
- **Type Safety**: Compile-time checking
- **Clean Separation**: Clear distinction between common and platform code

**Examples**:
- `StatusBarConfig` - Different implementations for Android and iOS
- `DataStoreFactory` - Platform-specific data storage
- `CrashlyticsManager` - Platform-specific crash reporting

### 9. Firebase Integration

**Decision**: I integrated Firebase for crash reporting and remote configuration. For now only Android is supported, iOS will be added in future.

**Reasoning**:
- **Crash Reporting**: Better error tracking and debugging
- **Remote Config**: Dynamic app configuration without updates
- **Analytics**: User behavior insights
- **Platform Support**: Works on both Android and iOS

### 10. Offline-First Data Strategy

**Decision**: I implemented different strategies for different data types.

**Reasoning**:
- **Genres**: API-first (always fresh data)
- **Games**: Database-first (show cached data, then update)
- **Game Details**: API-first with database fallback

### 11. Testing Strategy

**Decision**: I focus on business logic testing with fake repositories.

## Key Benefits

1. **Code Reuse**: ~80% of code is shared between platforms
2. **Consistency**: Same business logic on both platforms
3. **Performance**: Offline-first approach provides fast loading
4. **Maintainability**: Clean architecture makes changes easy
5. **Testability**: Business logic is well-tested
6. **Scalability**: Easy to add new features and platforms

## Technology Stack

- **Language**: Kotlin
- **Platform**: Kotlin Multiplatform Mobile (KMM)
- **UI**: Compose Multiplatform
- **Database**: SQLDelight
- **Network**: Ktor
- **DI**: Koin
- **Architecture**: Clean Architecture + MVVM
- **Testing**: kotlin-test, kotlinx-coroutines-test
- **Firebase**: Crashlytics, Remote Config
- **Build**: Gradle with Kotlin DSL
