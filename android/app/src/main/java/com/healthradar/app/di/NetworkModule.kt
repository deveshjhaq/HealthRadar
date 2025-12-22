package com.healthradar.app.di

import com.healthradar.app.BuildConfig
import com.healthradar.app.data.local.SecureTokenStorage
import com.healthradar.app.data.local.TokenStorage
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.data.remote.interceptor.AuthInterceptor
import com.healthradar.app.data.remote.interceptor.ErrorInterceptor
import com.healthradar.app.data.remote.interceptor.RequestSigningInterceptor
import com.healthradar.app.data.security.CertificatePinningConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(tokenStorage: TokenStorage): AuthInterceptor {
        return AuthInterceptor(tokenStorage)
    }

    @Provides
    @Singleton
    fun provideErrorInterceptor(
        errorHandler: com.healthradar.app.util.ErrorHandler,
        authErrorHandler: com.healthradar.app.util.AuthErrorHandler
    ): ErrorInterceptor {
        return ErrorInterceptor(errorHandler, authErrorHandler)
    }

    @Provides
    @Singleton
    fun provideRequestSigningInterceptor(secureTokenStorage: SecureTokenStorage): RequestSigningInterceptor {
        return RequestSigningInterceptor(secureTokenStorage)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        authInterceptor: AuthInterceptor,
        errorInterceptor: ErrorInterceptor,
        requestSigningInterceptor: RequestSigningInterceptor
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(requestSigningInterceptor)
            .addInterceptor(errorInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)

        // Configure certificate pinning for production
        CertificatePinningConfig.configureCertificatePinning(builder)

        return builder.build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideHealthRadarApiService(retrofit: Retrofit): HealthRadarApiService {
        return retrofit.create(HealthRadarApiService::class.java)
    }
}
