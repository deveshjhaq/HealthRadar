# HealthRadar Android App - Project Structure

## Directory Structure

```
android/
├── app/
│   ├── build.gradle.kts                    # App-level Gradle configuration
│   ├── proguard-rules.pro                  # ProGuard rules for release builds
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml         # App manifest with permissions
│       │   ├── java/com/healthradar/app/
│       │   │   ├── HealthRadarApplication.kt    # Hilt application class
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   ├── HealthRadarDatabase.kt    # Room database
│       │   │   │   │   ├── Converters.kt             # Type converters
│       │   │   │   │   ├── dao/
│       │   │   │   │   │   ├── UserDao.kt
│       │   │   │   │   │   ├── AppointmentDao.kt
│       │   │   │   │   │   ├── ProviderDao.kt
│       │   │   │   │   │   ├── DocumentDao.kt
│       │   │   │   │   │   ├── NotificationDao.kt
│       │   │   │   │   │   └── ArticleDao.kt
│       │   │   │   │   └── entity/
│       │   │   │   │       ├── UserEntity.kt
│       │   │   │   │       ├── AppointmentEntity.kt
│       │   │   │   │       ├── ProviderEntity.kt
│       │   │   │   │       ├── DocumentEntity.kt
│       │   │   │   │       ├── NotificationEntity.kt
│       │   │   │   │       └── ArticleEntity.kt
│       │   │   │   └── remote/
│       │   │   │       ├── HealthRadarApiService.kt  # Retrofit API interface
│       │   │   │       ├── dto/
│       │   │   │       │   ├── AuthDtos.kt           # Auth-related DTOs
│       │   │   │       │   └── CommonDtos.kt         # All other DTOs
│       │   │   │       └── interceptor/
│       │   │   │           ├── AuthInterceptor.kt    # JWT token injection
│       │   │   │           └── ErrorInterceptor.kt   # Error handling
│       │   │   ├── di/
│       │   │   │   ├── AppModule.kt                  # App-level DI
│       │   │   │   └── NetworkModule.kt              # Network DI
│       │   │   └── presentation/
│       │   │       ├── MainActivity.kt               # Main activity
│       │   │       └── theme/
│       │   │           ├── Color.kt                  # Color definitions
│       │   │           ├── Theme.kt                  # Material 3 theme
│       │   │           └── Type.kt                   # Typography
│       │   └── res/
│       │       ├── values/
│       │       │   ├── strings.xml                   # String resources
│       │       │   └── themes.xml                    # Theme definitions
│       │       └── xml/
│       │           ├── backup_rules.xml              # Backup configuration
│       │           └── data_extraction_rules.xml     # Data extraction rules
│       └── test/
│           └── java/com/healthradar/app/
│               └── BuildConfigPropertyTest.kt        # Build config property test
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties                 # Gradle wrapper config
├── build.gradle.kts                                  # Project-level Gradle
├── settings.gradle.kts                               # Gradle settings
├── gradle.properties                                 # Gradle properties
├── gradlew.bat                                       # Gradle wrapper (Windows)
├── .gitignore                                        # Git ignore rules
├── README.md                                         # Project documentation
├── SETUP_VERIFICATION.md                             # Setup verification guide
└── PROJECT_STRUCTURE.md                              # This file
```

## Key Components

### 1. Application Class
- **HealthRadarApplication**: Hilt-enabled application class for dependency injection

### 2. Data Layer

#### Local Storage (Room)
- **Database**: HealthRadarDatabase with 6 entities
- **DAOs**: Complete CRUD operations for all entities
- **Entities**: User, Appointment, Provider, Document, Notification, Article

#### Network (Retrofit)
- **API Service**: Complete REST API interface
- **DTOs**: Data transfer objects for all API operations
- **Interceptors**: Auth, Error, and Logging interceptors

### 3. Dependency Injection (Hilt)
- **AppModule**: Provides database instance
- **NetworkModule**: Provides network components (Retrofit, OkHttp, API service)

### 4. Presentation Layer
- **MainActivity**: Compose-based main activity
- **Theme**: Material Design 3 with custom colors and typography

### 5. Testing
- **BuildConfigPropertyTest**: Property-based test for build configuration validation

## Dependencies

### Core
- Kotlin 1.9.20
- AndroidX Core KTX 1.12.0
- Lifecycle Runtime KTX 2.6.2

### UI
- Jetpack Compose BOM 2023.10.01
- Material 3
- Navigation Compose 2.7.5

### Dependency Injection
- Hilt 2.48.1
- Hilt Navigation Compose 1.1.0

### Networking
- Retrofit 2.9.0
- OkHttp 4.12.0
- Gson 2.10.1

### Database
- Room 2.6.1

### Image Loading
- Coil 2.5.0

### Async
- Coroutines 1.7.3

### Security
- Security Crypto 1.1.0-alpha06

### Location
- Play Services Location 21.0.1
- Play Services Maps 18.2.0

### Video Calls
- Jitsi Meet SDK 8.1.2

### Payments
- Cashfree SDK 2.1.20

### Firebase
- Firebase BOM 32.7.0
- Firebase Messaging
- Firebase Crashlytics
- Firebase Analytics

### Testing
- JUnit 5.10.1
- MockK 1.13.8
- Kotest 5.8.0
- Turbine 1.0.0
- AndroidX Test
- Compose Testing

## Build Variants

### Debug
- Base URL: http://10.0.2.2:8000/api/
- Logging: Enabled
- Debuggable: true

### Release
- Base URL: https://api.healthradar.com/api/
- Logging: Disabled
- Minify: Enabled
- Shrink Resources: Enabled
- ProGuard: Enabled

## Next Steps

With the project setup complete, you can now:

1. Implement repository layer (Task 4)
2. Implement use case layer (Task 5)
3. Implement UI screens (Tasks 7-23)
4. Add property-based tests for each feature
5. Integrate third-party SDKs (Jitsi, Cashfree, Firebase)
