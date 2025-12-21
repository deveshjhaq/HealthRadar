package com.healthradar.app.di

import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.healthradar.app.data.local.HealthRadarDatabase
import com.healthradar.app.data.local.TokenStorage
import com.healthradar.app.data.local.SecureTokenStorage
import com.healthradar.app.data.local.dao.*
import com.healthradar.app.data.payment.CashfreePaymentService
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.data.repository.*
import com.healthradar.app.data.service.FCMTokenManager
import com.healthradar.app.data.service.TokenRefreshService
import com.healthradar.app.domain.repository.*
import com.healthradar.app.data.security.SecurityManager
import com.healthradar.app.util.BiometricAuthHelper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            .create()
    }

    @Provides
    @Singleton
    fun provideHealthRadarDatabase(
        @ApplicationContext context: Context
    ): HealthRadarDatabase {
        return Room.databaseBuilder(
            context,
            HealthRadarDatabase::class.java,
            "healthradar_database"
        ).build()
    }
    
    // DAOs
    @Provides
    @Singleton
    fun provideUserDao(database: HealthRadarDatabase): UserDao {
        return database.userDao()
    }
    
    @Provides
    @Singleton
    fun provideAppointmentDao(database: HealthRadarDatabase): AppointmentDao {
        return database.appointmentDao()
    }
    
    @Provides
    @Singleton
    fun provideProviderDao(database: HealthRadarDatabase): ProviderDao {
        return database.providerDao()
    }
    
    @Provides
    @Singleton
    fun provideDocumentDao(database: HealthRadarDatabase): DocumentDao {
        return database.documentDao()
    }
    
    @Provides
    @Singleton
    fun provideNotificationDao(database: HealthRadarDatabase): NotificationDao {
        return database.notificationDao()
    }
    
    @Provides
    @Singleton
    fun provideArticleDao(database: HealthRadarDatabase): ArticleDao {
        return database.articleDao()
    }
    
    // Repositories
    @Provides
    @Singleton
    fun provideAuthRepository(
        apiService: HealthRadarApiService,
        tokenStorage: TokenStorage,
        userDao: UserDao,
        fcmTokenManager: FCMTokenManager
    ): AuthRepository {
        return AuthRepositoryImpl(apiService, tokenStorage, userDao, fcmTokenManager)
    }
    
    @Provides
    @Singleton
    fun provideProviderRepository(
        apiService: HealthRadarApiService,
        providerDao: ProviderDao
    ): ProviderRepository {
        return ProviderRepositoryImpl(apiService, providerDao)
    }
    
    @Provides
    @Singleton
    fun provideAppointmentRepository(
        apiService: HealthRadarApiService,
        appointmentDao: AppointmentDao
    ): AppointmentRepository {
        return AppointmentRepositoryImpl(apiService, appointmentDao)
    }
    
    @Provides
    @Singleton
    fun providePaymentRepository(
        apiService: HealthRadarApiService
    ): PaymentRepository {
        return PaymentRepositoryImpl(apiService)
    }
    
    @Provides
    @Singleton
    fun provideMedicalRecordRepository(
        apiService: HealthRadarApiService,
        documentDao: DocumentDao
    ): MedicalRecordRepository {
        return MedicalRecordRepositoryImpl(apiService, documentDao)
    }
    
    @Provides
    @Singleton
    fun provideChatRepository(
        apiService: HealthRadarApiService
    ): ChatRepository {
        return ChatRepositoryImpl(apiService)
    }
    
    @Provides
    @Singleton
    fun provideNotificationRepository(
        apiService: HealthRadarApiService,
        notificationDao: NotificationDao
    ): NotificationRepository {
        return NotificationRepositoryImpl(apiService, notificationDao)
    }
    
    @Provides
    @Singleton
    fun provideArticleRepository(
        apiService: HealthRadarApiService,
        articleDao: ArticleDao
    ): ArticleRepository {
        return ArticleRepositoryImpl(apiService, articleDao)
    }
    
    @Provides
    @Singleton
    fun provideProfileRepository(
        apiService: HealthRadarApiService,
        userDao: UserDao
    ): ProfileRepository {
        return ProfileRepositoryImpl(apiService, userDao)
    }
    
    @Provides
    @Singleton
    fun provideComingSoonRepository(
        apiService: HealthRadarApiService
    ): ComingSoonRepository {
        return ComingSoonRepositoryImpl(apiService)
    }
    
    @Provides
    @Singleton
    fun provideRefundRepository(
        apiService: HealthRadarApiService
    ): RefundRepository {
        return RefundRepositoryImpl(apiService)
    }
    
    // Payment Services
    @Provides
    @Singleton
    fun provideCashfreePaymentService(): CashfreePaymentService {
        return CashfreePaymentService()
    }
    
    // FCM Token Manager
    @Provides
    @Singleton
    fun provideFCMTokenManager(
        tokenStorage: TokenStorage,
        apiService: HealthRadarApiService
    ): FCMTokenManager {
        return FCMTokenManager(tokenStorage, apiService)
    }
    
    // Security Services
    @Provides
    @Singleton
    fun provideSecureTokenStorage(
        @ApplicationContext context: Context
    ): SecureTokenStorage {
        return SecureTokenStorage(context)
    }
    
    @Provides
    @Singleton
    fun provideTokenRefreshService(
        secureTokenStorage: SecureTokenStorage,
        apiService: HealthRadarApiService
    ): TokenRefreshService {
        return TokenRefreshService(secureTokenStorage, apiService)
    }
    
    @Provides
    @Singleton
    fun provideBiometricAuthHelper(
        @ApplicationContext context: Context
    ): BiometricAuthHelper {
        return BiometricAuthHelper(context)
    }
    
    @Provides
    @Singleton
    fun provideSecurityManager(
        secureTokenStorage: SecureTokenStorage,
        tokenRefreshService: TokenRefreshService,
        biometricAuthHelper: BiometricAuthHelper
    ): SecurityManager {
        return SecurityManager(secureTokenStorage, tokenRefreshService, biometricAuthHelper)
    }
}
