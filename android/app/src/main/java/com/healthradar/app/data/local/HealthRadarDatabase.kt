package com.healthradar.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.healthradar.app.data.local.dao.AppointmentDao
import com.healthradar.app.data.local.dao.ArticleDao
import com.healthradar.app.data.local.dao.DocumentDao
import com.healthradar.app.data.local.dao.NotificationDao
import com.healthradar.app.data.local.dao.ProviderDao
import com.healthradar.app.data.local.dao.UserDao
import com.healthradar.app.data.local.entity.AppointmentEntity
import com.healthradar.app.data.local.entity.ArticleEntity
import com.healthradar.app.data.local.entity.DocumentEntity
import com.healthradar.app.data.local.entity.NotificationEntity
import com.healthradar.app.data.local.entity.ProviderEntity
import com.healthradar.app.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        AppointmentEntity::class,
        ProviderEntity::class,
        DocumentEntity::class,
        NotificationEntity::class,
        ArticleEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class HealthRadarDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun providerDao(): ProviderDao
    abstract fun documentDao(): DocumentDao
    abstract fun notificationDao(): NotificationDao
    abstract fun articleDao(): ArticleDao
}
