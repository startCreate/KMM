# iOS App Setup Instructions

## Настройка iOS приложения для Compose Multiplatform

### 1. Откройте проект в IntelliJ IDEA

1. Откройте IntelliJ IDEA
2. Выберите "Open" и откройте папку `kmm` (корневая папка проекта)
3. Дождитесь синхронизации Gradle

### 2. Создайте iOS приложение через IntelliJ IDEA

1. В IntelliJ IDEA выберите `File` → `New` → `Project`
2. Выберите `Kotlin Multiplatform`
3. Настройте проект:
   - **Name**: `iosApp`
   - **Group**: `com.example.kmm`
   - **Artifact**: `iosapp`
4. Выберите только **iOS** target
5. Убедитесь что **Share UI** опция выбрана для iOS
6. Нажмите `Create`

### 3. Альтернативный способ - через Xcode

Если у вас есть Xcode, вы можете:

1. Открыть `iosApp/iosApp.xcodeproj` в Xcode
2. Выбрать симулятор iOS
3. Нажать Run (⌘+R)

### 4. Сборка через Gradle

```bash
# Собрать для iOS симулятора (x64)
./gradlew :iosApp:linkIosX64

# Собрать для реального устройства (ARM64)
./gradlew :iosApp:linkIosArm64

# Собрать для всех архитектур
./gradlew :iosApp:linkIosX64 :iosApp:linkIosArm64 :iosApp:linkIosSimulatorArm64
```

### 5. Структура проекта

```
kmm/
├── androidApp/          # Android приложение
├── shared/              # Общий код (UI + бизнес-логика)
├── iosApp/              # iOS приложение
│   ├── iosApp.xcodeproj/ # Xcode проект
│   └── iosApp/          # iOS исходный код
└── build.gradle.kts     # Корневой Gradle файл
```

### 6. Запуск на iOS симуляторе

1. Откройте Xcode
2. Откройте `iosApp/iosApp.xcodeproj`
3. Выберите iOS симулятор в схеме
4. Нажмите Run (⌘+R)

### 7. Запуск на реальном устройстве

1. Подключите iPhone к Mac
2. В Xcode выберите ваше устройство
3. Настройте Team ID в настройках проекта
4. Нажмите Run

### 8. Troubleshooting

**Проблема**: Framework не найден
**Решение**: Убедитесь что выполнили `./gradlew :iosApp:linkIosX64`

**Проблема**: Ошибки компиляции Swift
**Решение**: Проверьте что все файлы Swift находятся в правильных папках

**Проблема**: Не работает Compose UI
**Решение**: Убедитесь что используете правильные импорты для Compose Multiplatform

### 9. Полезные ссылки

- [Compose Multiplatform Documentation](https://www.jetbrains.com/help/kotlin-multiplatform-dev/compose-multiplatform-create-first-app.html)
- [Kotlin Multiplatform Mobile](https://kotlinlang.org/docs/multiplatform-mobile-getting-started.html)
- [Compose Multiplatform 1.8.0 Release Notes](https://blog.jetbrains.com/kotlin/2025/05/compose-multiplatform-1-8-0-released-compose-multiplatform-for-ios-is-stable-and-production-ready/)
