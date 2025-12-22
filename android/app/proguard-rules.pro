# HealthRadar Android App ProGuard Rules
# Comprehensive configuration for release builds with code shrinking and obfuscation

# ================================
# GENERAL CONFIGURATION
# ================================

# Keep line numbers for debugging stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep generic signatures for reflection
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes *Annotation*

# Remove logging in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
    public static int e(...);
}

# ================================
# KOTLIN SPECIFIC
# ================================

# Kotlin metadata
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings {
    <fields>;
}
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}

# Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}

# ================================
# ANDROID FRAMEWORK
# ================================

# Keep all native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep all classes that have a constructor used from XML
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet);
}
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# Keep all enum classes
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Parcelable implementations
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep Serializable classes
-keepnames class * implements java.io.Serializable
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# ================================
# JETPACK COMPOSE
# ================================

# Keep Compose runtime
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }
-keep class androidx.compose.foundation.** { *; }
-keep class androidx.compose.material3.** { *; }
-keep class androidx.compose.material.** { *; }

# Keep Compose compiler generated classes
-keep class androidx.compose.compiler.** { *; }
-keepclassmembers class androidx.compose.** {
    *;
}

# Keep Navigation Compose
-keep class androidx.navigation.** { *; }
-keepnames class androidx.navigation.** { *; }

# ================================
# DEPENDENCY INJECTION - HILT
# ================================

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-keepnames @dagger.hilt.android.lifecycle.HiltViewModel class * extends androidx.lifecycle.ViewModel

# Dagger
-dontwarn com.google.errorprone.annotations.**
-keep class dagger.** { *; }
-keep class javax.inject.** { *; }
-keepclassmembers,allowobfuscation class * {
    @javax.inject.* <fields>;
    @javax.inject.* <methods>;
}

# ================================
# NETWORKING - RETROFIT & OKHTTP
# ================================

# Retrofit
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# ================================
# JSON SERIALIZATION - GSON
# ================================

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Keep generic signature of Call, Response (R8 full mode strips signatures from non-kept items)
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# With R8 full mode generic signatures are stripped for classes that are not kept
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# ================================
# DATABASE - ROOM
# ================================

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-dontwarn androidx.room.paging.**

# ================================
# IMAGE LOADING - COIL
# ================================

# Coil
-keep class coil.** { *; }
-keep interface coil.** { *; }
-keep class * implements coil.decode.Decoder
-keep class * implements coil.fetch.Fetcher
-keep class * implements coil.map.Mapper

# ================================
# SECURITY & BIOMETRICS
# ================================

# Security Crypto
-keep class androidx.security.crypto.** { *; }
-dontwarn androidx.security.crypto.**

# Biometric
-keep class androidx.biometric.** { *; }
-dontwarn androidx.biometric.**

# ================================
# GOOGLE PLAY SERVICES
# ================================

# Google Play Services
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**
-keep class com.google.android.gms.maps.** { *; }
-keep interface com.google.android.gms.maps.** { *; }

# Google Maps
-keep class com.google.android.gms.maps.** { *; }
-keep interface com.google.android.gms.maps.** { *; }
-keep class com.google.maps.android.** { *; }

# ================================
# FIREBASE
# ================================

# Firebase
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Firebase Messaging
-keep class com.google.firebase.messaging.** { *; }
-keep class com.google.firebase.iid.** { *; }

# Firebase Crashlytics
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception

# ================================
# VIDEO CALLING - JITSI & ZEGO
# ================================

# Jitsi Meet
-keep class org.jitsi.meet.** { *; }
-keep class org.webrtc.** { *; }
-dontwarn org.jitsi.meet.**
-dontwarn org.webrtc.**

# ZegoCloud (when implemented)
-keep class im.zego.** { *; }
-dontwarn im.zego.**

# WebRTC
-keep class org.webrtc.** { *; }
-dontwarn org.webrtc.**

# ================================
# PAYMENT GATEWAY - CASHFREE
# ================================

# Cashfree
-keep class com.cashfree.** { *; }
-dontwarn com.cashfree.**
-keep class com.cashfree.pg.** { *; }
-keepclassmembers class com.cashfree.pg.** { *; }

# ================================
# APPLICATION SPECIFIC
# ================================

# Keep all data models and DTOs
-keep class com.healthradar.app.data.model.** { *; }
-keep class com.healthradar.app.data.remote.dto.** { *; }
-keep class com.healthradar.app.domain.model.** { *; }
-keep class com.healthradar.app.data.local.entity.** { *; }

# Keep ViewModels
-keep class com.healthradar.app.presentation.viewmodel.** { *; }

# Keep Use Cases
-keep class com.healthradar.app.domain.usecase.** { *; }

# Keep Repository interfaces and implementations
-keep class com.healthradar.app.domain.repository.** { *; }
-keep class com.healthradar.app.data.repository.** { *; }

# Keep API service interfaces
-keep class com.healthradar.app.data.remote.** { *; }

# Keep Mappers
-keep class com.healthradar.app.data.mapper.** { *; }

# Keep Navigation classes
-keep class com.healthradar.app.presentation.navigation.** { *; }

# Keep utility classes that might be used via reflection
-keep class com.healthradar.app.util.** { *; }

# ================================
# DATASTORE
# ================================

# DataStore
-keep class androidx.datastore.** { *; }
-dontwarn androidx.datastore.**

# ================================
# TESTING EXCLUSIONS
# ================================

# Remove test-only code
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    static void checkParameterIsNotNull(java.lang.Object, java.lang.String);
}

# ================================
# OPTIMIZATION SETTINGS
# ================================

# Enable aggressive optimizations
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*
-optimizationpasses 5
-allowaccessmodification
-dontpreverify

# Reduce APK size by removing unused resources
-dontwarn android.support.**
-dontwarn androidx.**

# ================================
# WARNINGS TO IGNORE
# ================================

# Ignore warnings for optional dependencies
-dontwarn java.lang.instrument.ClassFileTransformer
-dontwarn sun.misc.SignalHandler
-dontwarn java.lang.instrument.Instrumentation
-dontwarn sun.misc.Signal
-dontwarn java.beans.**
-dontwarn javax.naming.**
-dontwarn javax.servlet.**
-dontwarn org.slf4j.**
