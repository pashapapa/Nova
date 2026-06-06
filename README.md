# Nova — Space Companion App

Kotlin Multiplatform приложение под Android и iOS на открытых API NASA.
Бизнес-логика и ViewModel'и (MVI) лежат в общем модуле `shared`, UI нативный — Jetpack Compose на Android и SwiftUI на iOS.

## Команда

Сушков Павел Андреевич — iOS (SwiftUI, дизайн-система, навигация), Android (Compose UI) и общий `shared`-модуль (MVI, Ktor, SQLDelight).

## Экраны

- **Auth** — регистрация и вход через локальную базу (SQLDelight), пароль хранится в виде хеша.
- **APOD** — картинка дня NASA.
- **Mars** — свежие снимки ровера Perseverance с фильтром по камерам (All / NavCam / Mastcam-Z / Hazcam / SuperCam).
- **Asteroids** — околоземные объекты на текущую неделю (NeoWs).
- **Journal** — личный дневник наблюдений, хранится локально.
- **Profile** — профиль пользователя и выход.

## Стек

- Kotlin 2.0, общий ViewModel + MVI (Intent / State / Effect)
- Ktor 2.3 — сеть
- SQLDelight 2.0 — локальная база
- Koin 3.5 — DI
- Firebase Analytics + Crashlytics
- Android: Jetpack Compose, Navigation Compose
- iOS: SwiftUI, TabView-навигация, мост к Kotlin через SKIE

Версии библиотек собраны в `gradle/libs.versions.toml`.

## Архитектура

Общий код в `shared` содержит модели, репозитории, сетевой клиент, базу и ViewModel'и. Каждая фича построена по MVI: `State`, `Intent`, `Effect` и `ViewModel` на базе `BaseViewModel`. Платформенный UI подписывается на состояние ViewModel и отправляет в неё интенты — на Android напрямую, на iOS через тонкие `ObservableObject`-обёртки.

Тёмная и светлая темы поддержаны на обеих платформах: на Android через `isSystemInDarkTheme()`, на iOS через адаптивные цвета. Цвета, типографика и базовые компоненты вынесены в дизайн-систему (`androidApp/ui/theme`, `iosApp/DesignSystem`). На открытие каждого экрана уходит событие в Firebase Analytics (`launch_auth`, `launch_apod`, `launch_mars` и т.д.).

## Требования к окружению

- macOS с Xcode 15+
- Android Studio (Hedgehog или новее), Android SDK (API 35)
- JDK 17 или новее (на JDK 11 Gradle 8.10 / AGP 8.2 не запускаются)
- Минимальные версии: Android 9 (API 28), iOS 17

Gradle wrapper включён в репозиторий, отдельно ставить Gradle не нужно.

## Запуск — Android

Firebase-конфиг (`androidApp/google-services.json`) уже в репозитории, NASA-ключ зашит в `NasaApiClient.kt`, так что проект собирается сразу после клонирования.

```bash
./gradlew :androidApp:installDebug
```

Либо открыть корневую папку в Android Studio (Gradle JDK 17+) и запустить конфигурацию `androidApp` на эмуляторе или устройстве с API 28+.

## Запуск — iOS

1. Открыть `iosApp/iosApp.xcodeproj` в Xcode.
2. Выбрать симулятор iPhone с iOS 17+ и нажать Run.

KMM-фреймворк собирается автоматически: в проекте есть build-фаза, которая перед компиляцией Swift вызывает `./gradlew :shared:embedAndSignAppleFrameworkForXcode`. Firebase iOS SDK подключён через Swift Package Manager, `GoogleService-Info.plist` в репозитории.

Свой NASA-ключ (бесплатно на api.nasa.gov) при желании можно подставить в `shared/src/commonMain/kotlin/com/nova/data/network/NasaApiClient.kt`.

## Структура проекта

```
Nova/
├── shared/                 — Kotlin Multiplatform
│   └── src/
│       ├── commonMain/     — MVI ViewModels, Ktor, SQLDelight, DI, analytics
│       ├── androidMain/    — Android-драйвер БД, даты
│       └── iosMain/        — iOS-драйвер БД, инициализация Koin, даты
├── androidApp/             — Jetpack Compose UI
│   └── src/main/kotlin/com/nova/android/
│       ├── ui/theme/       — дизайн-система, темы
│       ├── ui/components/  — компоненты
│       ├── ui/screens/     — экраны
│       └── ui/navigation/  — NavGraph
└── iosApp/iosApp/
    ├── DesignSystem/       — цвета, типографика, компоненты
    ├── ViewModels/         — обёртки над shared ViewModel
    ├── Screens/            — SwiftUI-экраны
    ├── Navigation/         — навигация (TabView)
    └── Analytics/          — мост к Firebase
```

## Примечания

NASA вывела из эксплуатации `api.nasa.gov/mars-photos`, а зеркало на Heroku отключено, поэтому экран Mars берёт данные из живого фида JPL `mars.nasa.gov/rss/api` (raw images Perseverance) — ключ для него не нужен. APOD и Asteroids работают через `api.nasa.gov`. Авторизация эмулируется локально: пользователи создаются и хранятся только в SQLDelight.
