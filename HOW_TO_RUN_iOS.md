# 🚀 Как запустить iOS приложение

## Способ 1: Через Xcode (Рекомендуемый)

### 1. Откройте Xcode
```bash
open iosApp/iosApp.xcodeproj
```

### 2. Выберите симулятор
- В Xcode выберите iOS симулятор (например, iPhone 15)
- Или подключите реальное устройство

### 3. Запустите приложение
- Нажмите кнопку **Run** (▶️) или `Cmd + R`
- Приложение запустится на симуляторе

## Способ 2: Через IntelliJ IDEA

### 1. Откройте проект в IntelliJ IDEA
- Откройте папку `kmm` (корневая папка проекта)
- Дождитесь синхронизации Gradle

### 2. Создайте iOS run configuration
- `Run` → `Edit Configurations`
- `+` → `Xcode Application`
- Настройте:
  - **Name**: `iOS App`
  - **Working directory**: `iosApp`
  - **Execution target**: iOS Simulator

### 3. Запустите
- Выберите созданную конфигурацию
- Нажмите **Run**

## Способ 3: Через Gradle (Для разработчиков)

### Сборка для разных архитектур:
```bash
# iOS симулятор (x64)
./gradlew :iosApp:linkIosX64

# Реальное устройство (ARM64)
./gradlew :iosApp:linkIosArm64

# Симулятор ARM64 (новые Mac)
./gradlew :iosApp:linkIosSimulatorArm64

# Все архитектуры
./gradlew :iosApp:linkIosX64 :iosApp:linkIosArm64 :iosApp:linkIosSimulatorArm64
```

## Что вы увидите

После запуска вы увидите:
- ✅ **iOS приложение** с нативным UI
- ✅ **"Hello from iOS!"** сообщение
- ✅ **Compose Multiplatform готов** к использованию

## Troubleshooting

### Проблема: Framework не найден
**Решение**: Выполните сборку:
```bash
./gradlew :iosApp:linkIosX64
```

### Проблема: Ошибки компиляции Swift
**Решение**: Проверьте что все файлы Swift находятся в правильных папках

### Проблема: Не работает на реальном устройстве
**Решение**: 
1. Настройте Team ID в Xcode
2. Выберите правильный Bundle Identifier
3. Подключите устройство к Mac

## Следующие шаги

После успешного запуска вы можете:
1. **Интегрировать Compose UI** - заменить UILabel на Compose компоненты
2. **Добавить навигацию** - между экранами
3. **Настроить API** - подключить RAWG API
4. **Добавить функции** - жанры, игры, настройки

## Полезные ссылки

- [Compose Multiplatform Documentation](https://www.jetbrains.com/help/kotlin-multiplatform-dev/compose-multiplatform-create-first-app.html)
- [Kotlin Multiplatform Mobile](https://kotlinlang.org/docs/multiplatform-mobile-getting-started.html)
- [Compose Multiplatform 1.8.0 Release Notes](https://blog.jetbrains.com/kotlin/2025/05/compose-multiplatform-1-8-0-released-compose-multiplatform-for-ios-is-stable-and-production-ready/)
