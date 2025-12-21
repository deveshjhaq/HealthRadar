# HealthRadar Android App

Native Android application for the HealthRadar healthcare management platform.

## Project Structure

The project follows MVVM (Model-View-ViewModel) architecture with the following structure:

```
app/
├── data/                    # Data layer
│   ├── local/              # Room database, DAOs, entities
│   ├── remote/             # Retrofit API service, DTOs, interceptors
│   ├── repository/         # Repository implementations
│   └── model/              # Data models
├── domain/                  # Domain layer
│   ├── usecase/            # Business logic use cases
│   └── repository/         # Repository interfaces
├── presentation/            # Presentation layer
│   ├── screens/            # Compose screens
│   ├── components/         # Reusable UI components
│   ├── viewmodel/          # ViewModels
│   ├── navigation/         # Navigation graph
│   └── theme/              # Material Design 3 theme
└── di/                     # Dependency injection modules
```

## Tech Stack

- **Language**: Kotlin 1.9.20
- **UI**: Jetpack Compose with Material Design 3
- **Architecture**: MVVM with Clean Architecture
- **Dependency Injection**: Hilt
- **Networking**: Retrofit + OkHttp
- **Local Database**: Room
- **Image Loading**: Coil
- **Async**: Kotlin Coroutines + Flow
- **Video Calls**: Jitsi Meet SDK
- **Payments**: Cashfree SDK
- **Testing**: JUnit 5, MockK, Kotest Property Testing

## Build Configuration

### Debug Build
- Backend URL: `http://10.0.2.2:8000/api/` (Android emulator)
- Logging: Enabled
- Crashlytics: Disabled

### Release Build
- Backend URL: `https://api.healthradar.com/api/`
- Logging: Disabled
- Crashlytics: Enabled
- ProGuard/R8: Enabled

## Requirements

- Android Studio Hedgehog | 2023.1.1 or later
- JDK 17
- Android SDK 34
- Minimum Android version: 8.0 (API 26)
- Target Android version: 14 (API 34)

## Setup

1. Clone the repository
2. Open the `android` folder in Android Studio
3. Sync Gradle files
4. Run the app on an emulator or physical device

## Testing

### Run Unit Tests
```bash
./gradlew test
```

### Run Property-Based Tests
```bash
./gradlew test --tests "*PropertyTest"
```

### Run Android Instrumentation Tests
```bash
./gradlew connectedAndroidTest
```

## Build

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

## Features

- User authentication and registration with OTP verification
- Provider search and discovery with location-based filtering
- Appointment booking and management
- Secure payment processing with Cashfree
- Video consultations with Jitsi Meet
- In-appointment chat messaging
- Medical records management
- Push notifications
- Reviews and ratings
- Health articles
- Multi-language support
- Offline support for critical features

## License

Copyright © 2024 HealthRadar. All rights reserved.
