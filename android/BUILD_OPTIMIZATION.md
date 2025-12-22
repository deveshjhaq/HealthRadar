# HealthRadar Android App - Build Optimization Guide

## Overview

This document outlines the ProGuard/R8 configuration and build optimizations implemented for the HealthRadar Android App release builds.

## ProGuard/R8 Configuration

### Enabled Features

- **Code Shrinking**: Removes unused code and resources
- **Code Obfuscation**: Renames classes, methods, and fields to reduce APK size
- **Resource Shrinking**: Removes unused resources from the APK
- **R8 Full Mode**: Maximum optimization with aggressive dead code elimination

### Configuration Files

1. **proguard-rules.pro**: Main ProGuard rules file with comprehensive library configurations
2. **gradle.properties**: Global R8 and build optimization settings
3. **build.gradle.kts**: Release build type configuration

## Key Optimizations

### 1. Code Shrinking and Obfuscation

```kotlin
release {
    isMinifyEnabled = true
    isShrinkResources = true
    isDebuggable = false
    proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
    )
}
```

### 2. R8 Full Mode

Enabled in `gradle.properties`:
```properties
android.enableR8.fullMode=true
```

### 3. Resource Optimization

```kotlin
packaging {
    resources {
        excludes += "/META-INF/{AL2.0,LGPL2.1}"
        excludes += "/META-INF/DEPENDENCIES"
        excludes += "/META-INF/LICENSE*"
        excludes += "/META-INF/NOTICE*"
        excludes += "/META-INF/*.kotlin_module"
        excludes += "META-INF/licenses/**"
    }
    
    jniLibs {
        useLegacyPackaging = false
    }
}
```

## Library-Specific Rules

### Core Libraries

- **Kotlin**: Metadata and coroutines preservation
- **Android Framework**: Native methods, Parcelable, Serializable
- **Jetpack Compose**: Runtime and compiler classes
- **Hilt/Dagger**: Dependency injection annotations

### Networking

- **Retrofit**: HTTP annotations and method signatures
- **OkHttp**: Internal classes and SSL configurations
- **Gson**: Type adapters and serialization classes

### Database

- **Room**: Entity classes, DAOs, and database classes
- **DataStore**: Preferences and proto classes

### UI and Media

- **Coil**: Image loading decoders and fetchers
- **Google Maps**: Maps API and utilities
- **Compose**: UI components and navigation

### Security

- **Security Crypto**: Encryption classes
- **Biometric**: Authentication classes
- **Firebase**: Messaging, Crashlytics, Analytics

### Payment and Video

- **Cashfree**: Payment gateway classes
- **Jitsi Meet**: Video calling SDK
- **ZegoCloud**: Alternative video SDK (when implemented)

## Application-Specific Rules

### Data Models
All data models, DTOs, and entities are preserved to ensure proper serialization:

```proguard
-keep class com.healthradar.app.data.model.** { *; }
-keep class com.healthradar.app.data.remote.dto.** { *; }
-keep class com.healthradar.app.domain.model.** { *; }
-keep class com.healthradar.app.data.local.entity.** { *; }
```

### Architecture Components
ViewModels, Use Cases, and Repositories are preserved:

```proguard
-keep class com.healthradar.app.presentation.viewmodel.** { *; }
-keep class com.healthradar.app.domain.usecase.** { *; }
-keep class com.healthradar.app.domain.repository.** { *; }
-keep class com.healthradar.app.data.repository.** { *; }
```

## Build Performance Optimizations

### Gradle Properties

```properties
# Parallel builds
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configureondemand=true

# Memory allocation
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8

# Android optimizations
android.useAndroidX=true
android.enableJetifier=true
android.nonTransitiveRClass=true
```

## Testing the Release Build

### Build Commands

```bash
# Dry run to check configuration
./gradlew assembleRelease --dry-run

# Build release APK
./gradlew assembleRelease

# Build release AAB (for Play Store)
./gradlew bundleRelease

# Analyze APK size
./gradlew analyzeReleaseBundle
```

### Verification Steps

1. **Build Success**: Ensure the release build completes without errors
2. **APK Size**: Verify the APK size is optimized (target: <50MB)
3. **Functionality**: Test core app functionality on release build
4. **Performance**: Verify app startup time and responsiveness
5. **Crash Testing**: Test for any ProGuard-related crashes

## Expected Optimizations

### APK Size Reduction
- **Code Shrinking**: 20-30% reduction in code size
- **Resource Shrinking**: 10-15% reduction in resource size
- **Obfuscation**: Additional 5-10% reduction

### Performance Improvements
- **Faster App Startup**: Reduced class loading time
- **Lower Memory Usage**: Optimized code paths
- **Better Runtime Performance**: R8 optimizations

## Troubleshooting

### Common Issues

1. **Missing Classes**: Add keep rules for classes accessed via reflection
2. **Serialization Errors**: Ensure data models are properly preserved
3. **Crash on Startup**: Check for missing dependency injection rules
4. **Network Errors**: Verify Retrofit and OkHttp rules are correct

### Debug Commands

```bash
# Generate mapping file for crash analysis
./gradlew assembleRelease -Pandroid.enableR8.fullMode=true

# Verbose ProGuard output
./gradlew assembleRelease --info | grep -i proguard
```

## Maintenance

### Regular Updates

1. **Library Updates**: Update ProGuard rules when upgrading dependencies
2. **New Features**: Add keep rules for new reflection-based code
3. **Testing**: Regularly test release builds during development
4. **Monitoring**: Monitor crash reports for ProGuard-related issues

### Best Practices

1. **Incremental Testing**: Test ProGuard rules with each major change
2. **Documentation**: Document any custom keep rules and their purpose
3. **Version Control**: Track ProGuard rule changes in version control
4. **Team Communication**: Share ProGuard issues and solutions with the team

## Signing Configuration

For production releases, configure signing in `local.properties` or CI/CD:

```properties
# local.properties (not committed to version control)
RELEASE_STORE_FILE=path/to/keystore.jks
RELEASE_STORE_PASSWORD=store_password
RELEASE_KEY_ALIAS=key_alias
RELEASE_KEY_PASSWORD=key_password
```

Then update `build.gradle.kts`:

```kotlin
signingConfigs {
    create("release") {
        storeFile = file(project.findProperty("RELEASE_STORE_FILE") as String)
        storePassword = project.findProperty("RELEASE_STORE_PASSWORD") as String
        keyAlias = project.findProperty("RELEASE_KEY_ALIAS") as String
        keyPassword = project.findProperty("RELEASE_KEY_PASSWORD") as String
    }
}

buildTypes {
    release {
        signingConfig = signingConfigs.getByName("release")
        // ... other configurations
    }
}
```

## Conclusion

This comprehensive ProGuard/R8 configuration ensures optimal APK size and performance for the HealthRadar Android App while maintaining full functionality across all features and libraries.