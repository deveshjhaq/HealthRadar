package com.healthradar.app.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.healthradar.app.data.local.HealthRadarDatabase
import com.healthradar.app.data.local.entity.AppointmentEntity
import com.healthradar.app.data.local.entity.ArticleEntity
import com.healthradar.app.data.local.entity.DocumentEntity
import com.healthradar.app.data.local.entity.NotificationEntity
import com.healthradar.app.data.mapper.toDomain
import com.healthradar.app.data.mapper.toDto
import com.healthradar.app.data.mapper.toEntity
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.data.remote.dto.AppointmentDto
import com.healthradar.app.data.remote.dto.ArticleDto
import com.healthradar.app.data.remote.dto.DocumentDto
import com.healthradar.app.data.remote.dto.NotificationDto
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.*
import io.kotest.property.checkAll
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.Response

/**
 * Feature: healthradar-android-app, Property 76: Data sync on connectivity restore
 * Validates: Requirements 16.5
 * 
 * Property-based tests for data synchronization when connectivity is restored.
 * Tests that local data is properly synced with backend when internet connectivity returns.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class DataSyncPropertyTest : StringSpec({

    lateinit var database: HealthRadarDatabase
    lateinit var context: Context
    lateinit var mockApiService: HealthRadarApiService

    beforeTest {
        context = ApplicationProvider.getApplicationContext()
        // Create in-memory database for testing
        database = Room.inMemoryDatabaseBuilder(
            context,
            HealthRadarDatabase::class.java
        ).allowMainThreadQueries().build()
        
        mockApiService = mockk()
    }

    afterTest {
        database.close()
    }

    // Custom generators for test data
    fun arbAppointmentId() = Arb.stringPattern("[a-f0-9]{24}")
    fun arbUserId() = Arb.stringPattern("user_[a-f0-9]{20}")
    fun arbProviderId() = Arb.stringPattern("provider_[a-f0-9]{20}")
    fun arbServiceId() = Arb.stringPattern("service_[a-f0-9]{20}").orNull()
    fun arbBranchId() = Arb.stringPattern("branch_[a-f0-9]{20}").orNull()
    fun arbDate() = Arb.stringPattern("202[3-5]-[0-1][0-9]-[0-3][0-9]")
    fun arbTime() = Arb.stringPattern("[0-2][0-9]:[0-5][0-9]")
    fun arbConsultationType() = Arb.of("in-person", "video")
    fun arbStatus() = Arb.of("pending", "confirmed", "completed", "cancelled")
    fun arbNotes() = Arb.string(0..200).orNull()
    fun arbTimestamp() = Arb.stringPattern("202[3-5]-[0-1][0-9]-[0-3][0-9]T[0-2][0-9]:[0-5][0-9]:[0-5][0-9]Z")
    
    fun arbDocumentId() = Arb.stringPattern("[a-f0-9]{24}")
    fun arbDocType() = Arb.of("prescription", "report", "document")
    fun arbFileUrl() = Arb.stringPattern("https://[a-z]+\\.cloudinary\\.com/[a-z0-9/]+\\.(jpg|png|pdf)")
    fun arbFileName() = Arb.stringPattern("[a-zA-Z0-9_-]{5,30}\\.(jpg|png|pdf|doc)")
    fun arbFileSize() = Arb.long(1024L..10485760L)
    
    fun arbNotificationId() = Arb.stringPattern("[a-f0-9]{24}")
    fun arbNotificationType() = Arb.of("appointment", "message", "reminder", "system")
    fun arbTitle() = Arb.string(10..50)
    fun arbMessage() = Arb.string(20..200)
    fun arbBoolean() = Arb.bool()
    
    fun arbArticleId() = Arb.stringPattern("[a-f0-9]{24}")
    fun arbArticleTitle() = Arb.string(10..100)
    fun arbSummary() = Arb.string(50..300)
    fun arbContent() = Arb.string(200..1000)
    fun arbAuthorName() = Arb.string(5..50)
    fun arbCategory() = Arb.of("general", "nutrition", "fitness", "mental-health", "disease")
    fun arbTags() = Arb.list(Arb.string(3..15), 0..5)
    fun arbViewsCount() = Arb.int(0..10000)

    fun arbAppointmentEntity() = arbitrary {
        AppointmentEntity(
            id = arbAppointmentId().bind(),
            userId = arbUserId().bind(),
            providerId = arbProviderId().bind(),
            serviceId = arbServiceId().bind(),
            branchId = arbBranchId().bind(),
            appointmentDate = arbDate().bind(),
            appointmentTime = arbTime().bind(),
            consultationType = arbConsultationType().bind(),
            status = arbStatus().bind(),
            notes = arbNotes().bind(),
            createdAt = arbTimestamp().bind()
        )
    }

    fun arbDocumentEntity() = arbitrary {
        DocumentEntity(
            id = arbDocumentId().bind(),
            userId = arbUserId().bind(),
            docType = arbDocType().bind(),
            fileUrl = arbFileUrl().bind(),
            fileName = arbFileName().bind(),
            fileSize = arbFileSize().bind(),
            uploadedAt = arbTimestamp().bind()
        )
    }

    fun arbNotificationEntity() = arbitrary {
        NotificationEntity(
            id = arbNotificationId().bind(),
            userId = arbUserId().bind(),
            type = arbNotificationType().bind(),
            title = arbTitle().bind(),
            message = arbMessage().bind(),
            isRead = arbBoolean().bind(),
            createdAt = arbTimestamp().bind()
        )
    }

    fun arbArticleEntity() = arbitrary {
        val imageUrl = if (Arb.bool().bind()) arbFileUrl().bind() else null
        val publishedAt = if (Arb.bool().bind()) arbTimestamp().bind() else null
        
        ArticleEntity(
            id = arbArticleId().bind(),
            title = arbArticleTitle().bind(),
            summary = arbSummary().bind(),
            content = arbContent().bind(),
            authorId = arbUserId().bind(),
            authorName = arbAuthorName().bind(),
            authorType = "provider",
            category = arbCategory().bind(),
            imageUrl = imageUrl,
            tags = arbTags().bind(),
            viewsCount = arbViewsCount().bind(),
            publishedAt = publishedAt
        )
    }

    "Property 76: Data sync - appointment sync updates local cache with remote data" {
        checkAll(100, Arb.list(arbAppointmentEntity(), 1..10)) { remoteAppointments ->
            runBlocking {
                // Setup: Start with empty local cache
                database.appointmentDao().deleteAllAppointments()
                
                // Mock API to return remote appointments
                val appointmentDtos = remoteAppointments.map { it.toDto() }
                coEvery { mockApiService.getAppointments() } returns Response.success(appointmentDtos)
                
                // Create repository
                val repository = AppointmentRepositoryImpl(mockApiService, database.appointmentDao())
                
                // Simulate connectivity restore by calling sync
                val result = repository.syncAppointments()
                
                // Verify sync succeeded
                result.isSuccess shouldBe true
                
                // Verify local cache now contains all remote appointments
                val cachedAppointments = database.appointmentDao()
                    .getAppointmentsByUserId(remoteAppointments.first().userId)
                    .first()
                
                // At least the appointments for the first user should be synced
                val expectedIds = remoteAppointments
                    .filter { it.userId == remoteAppointments.first().userId }
                    .map { it.id }
                    .toSet()
                
                cachedAppointments.map { it.id }.toSet() shouldContainAll expectedIds
            }
        }
    }

    "Property 76: Data sync - document sync updates local cache with remote data" {
        checkAll(100, Arb.list(arbDocumentEntity(), 1..10)) { remoteDocuments ->
            runBlocking {
                // Setup: Start with empty local cache
                database.documentDao().deleteAllDocuments()
                
                // Mock API to return remote documents
                val documentDtos = remoteDocuments.map { it.toDto() }
                coEvery { mockApiService.getMedicalRecords() } returns Response.success(documentDtos)
                
                // Create repository
                val repository = MedicalRecordRepositoryImpl(mockApiService, database.documentDao())
                
                // Simulate connectivity restore by calling sync
                val result = repository.syncMedicalRecords()
                
                // Verify sync succeeded
                result.isSuccess shouldBe true
                
                // Verify local cache now contains all remote documents
                val cachedDocuments = database.documentDao()
                    .getDocumentsByUserId(remoteDocuments.first().userId)
                    .first()
                
                // At least the documents for the first user should be synced
                val expectedIds = remoteDocuments
                    .filter { it.userId == remoteDocuments.first().userId }
                    .map { it.id }
                    .toSet()
                
                cachedDocuments.map { it.id }.toSet() shouldContainAll expectedIds
            }
        }
    }

    "Property 76: Data sync - notification sync updates local cache with remote data" {
        checkAll(100, Arb.list(arbNotificationEntity(), 1..10)) { remoteNotifications ->
            runBlocking {
                // Setup: Start with empty local cache
                database.notificationDao().deleteAllNotifications()
                
                // Mock API to return remote notifications
                val notificationDtos = remoteNotifications.map { it.toDto() }
                coEvery { mockApiService.getNotifications() } returns Response.success(notificationDtos)
                
                // Create repository
                val repository = NotificationRepositoryImpl(mockApiService, database.notificationDao())
                
                // Simulate connectivity restore by calling sync
                val result = repository.syncNotifications()
                
                // Verify sync succeeded
                result.isSuccess shouldBe true
                
                // Verify local cache now contains all remote notifications
                val cachedNotifications = database.notificationDao()
                    .getNotificationsByUserId(remoteNotifications.first().userId)
                    .first()
                
                // At least the notifications for the first user should be synced
                val expectedIds = remoteNotifications
                    .filter { it.userId == remoteNotifications.first().userId }
                    .map { it.id }
                    .toSet()
                
                cachedNotifications.map { it.id }.toSet() shouldContainAll expectedIds
            }
        }
    }

    "Property 76: Data sync - article sync updates local cache with remote data" {
        checkAll(100, Arb.list(arbArticleEntity(), 1..10)) { remoteArticles ->
            runBlocking {
                // Setup: Start with empty local cache
                database.articleDao().deleteAllArticles()
                
                // Mock API to return remote articles
                val articleDtos = remoteArticles.map { it.toDto() }
                coEvery { mockApiService.getArticles(any()) } returns Response.success(articleDtos)
                
                // Create repository
                val repository = ArticleRepositoryImpl(mockApiService, database.articleDao())
                
                // Simulate connectivity restore by calling sync
                val result = repository.syncArticles()
                
                // Verify sync succeeded
                result.isSuccess shouldBe true
                
                // Verify local cache now contains all remote articles
                val cachedArticles = database.articleDao().getAllArticles().first()
                
                // All articles should be synced
                val expectedIds = remoteArticles.map { it.id }.toSet()
                cachedArticles.map { it.id }.toSet() shouldContainAll expectedIds
            }
        }
    }

    "Property 76: Data sync - sync replaces stale local data with fresh remote data" {
        checkAll(100, arbAppointmentEntity(), arbStatus()) { oldAppointment, newStatus ->
            runBlocking {
                // Setup: Insert stale appointment in local cache
                database.appointmentDao().insertAppointment(oldAppointment)
                
                // Create updated version from remote
                val updatedAppointment = oldAppointment.copy(status = newStatus)
                val appointmentDto = updatedAppointment.toDto()
                
                // Mock API to return updated appointment
                coEvery { mockApiService.getAppointments() } returns Response.success(listOf(appointmentDto))
                
                // Create repository
                val repository = AppointmentRepositoryImpl(mockApiService, database.appointmentDao())
                
                // Simulate connectivity restore by calling sync
                val result = repository.syncAppointments()
                
                // Verify sync succeeded
                result.isSuccess shouldBe true
                
                // Verify local cache now has updated data
                val cachedAppointment = database.appointmentDao()
                    .getAppointmentById(oldAppointment.id)
                    .first()
                
                cachedAppointment?.status shouldBe newStatus
            }
        }
    }

    "Property 76: Data sync - sync preserves data integrity across multiple entities" {
        checkAll(50, arbUserId()) { userId ->
            runBlocking {
                // Setup: Clear all caches
                database.appointmentDao().deleteAllAppointments()
                database.documentDao().deleteAllDocuments()
                database.notificationDao().deleteAllNotifications()
                
                // Create related data for same user
                val appointment = AppointmentEntity(
                    id = "apt_1", userId = userId, providerId = "p1", serviceId = null,
                    branchId = null, appointmentDate = "2024-01-15", appointmentTime = "10:00",
                    consultationType = "in-person", status = "confirmed", notes = null,
                    createdAt = "2024-01-01T10:00:00Z"
                )
                
                val document = DocumentEntity(
                    id = "doc_1", userId = userId, docType = "prescription",
                    fileUrl = "https://cloudinary.com/file.pdf", fileName = "prescription.pdf",
                    fileSize = 102400L, uploadedAt = "2024-01-01T10:00:00Z"
                )
                
                val notification = NotificationEntity(
                    id = "notif_1", userId = userId, type = "appointment",
                    title = "Appointment Confirmed", message = "Your appointment is confirmed",
                    isRead = false, createdAt = "2024-01-01T10:00:00Z"
                )
                
                // Mock APIs
                coEvery { mockApiService.getAppointments() } returns Response.success(listOf(appointment.toDto()))
                coEvery { mockApiService.getMedicalRecords() } returns Response.success(listOf(document.toDto()))
                coEvery { mockApiService.getNotifications() } returns Response.success(listOf(notification.toDto()))
                
                // Create repositories
                val appointmentRepo = AppointmentRepositoryImpl(mockApiService, database.appointmentDao())
                val documentRepo = MedicalRecordRepositoryImpl(mockApiService, database.documentDao())
                val notificationRepo = NotificationRepositoryImpl(mockApiService, database.notificationDao())
                
                // Sync all data
                val aptResult = appointmentRepo.syncAppointments()
                val docResult = documentRepo.syncMedicalRecords()
                val notifResult = notificationRepo.syncNotifications()
                
                // All syncs should succeed
                aptResult.isSuccess shouldBe true
                docResult.isSuccess shouldBe true
                notifResult.isSuccess shouldBe true
                
                // Verify all data is synced correctly
                val cachedAppointment = database.appointmentDao().getAppointmentById("apt_1").first()
                val cachedDocument = database.documentDao().getDocumentById("doc_1").first()
                val cachedNotification = database.notificationDao().getNotificationById("notif_1").first()
                
                cachedAppointment?.userId shouldBe userId
                cachedDocument?.userId shouldBe userId
                cachedNotification?.userId shouldBe userId
            }
        }
    }

    "Property 76: Data sync - sync handles empty remote data gracefully" {
        checkAll(100, arbUserId()) { userId ->
            runBlocking {
                // Setup: Insert some local data
                val localAppointment = AppointmentEntity(
                    id = "apt_local", userId = userId, providerId = "p1", serviceId = null,
                    branchId = null, appointmentDate = "2024-01-15", appointmentTime = "10:00",
                    consultationType = "in-person", status = "pending", notes = null,
                    createdAt = "2024-01-01T10:00:00Z"
                )
                database.appointmentDao().insertAppointment(localAppointment)
                
                // Mock API to return empty list
                coEvery { mockApiService.getAppointments() } returns Response.success(emptyList())
                
                // Create repository
                val repository = AppointmentRepositoryImpl(mockApiService, database.appointmentDao())
                
                // Sync should succeed even with empty remote data
                val result = repository.syncAppointments()
                
                result.isSuccess shouldBe true
            }
        }
    }

    "Property 76: Data sync - sync maintains data consistency after multiple sync operations" {
        checkAll(50, arbUserId(), Arb.list(arbAppointmentEntity(), 1..5)) { userId, appointments ->
            runBlocking {
                // Setup: Clear cache
                database.appointmentDao().deleteAllAppointments()
                
                // Update all appointments to have same userId
                val userAppointments = appointments.mapIndexed { index, apt ->
                    apt.copy(id = "apt_$index", userId = userId)
                }
                
                // First sync
                coEvery { mockApiService.getAppointments() } returns Response.success(
                    userAppointments.map { it.toDto() }
                )
                val repository = AppointmentRepositoryImpl(mockApiService, database.appointmentDao())
                repository.syncAppointments()
                
                val afterFirstSync = database.appointmentDao().getAppointmentsByUserId(userId).first()
                val firstSyncCount = afterFirstSync.size
                
                // Second sync with same data
                repository.syncAppointments()
                
                val afterSecondSync = database.appointmentDao().getAppointmentsByUserId(userId).first()
                
                // Should have same count (no duplicates)
                afterSecondSync.size shouldBe firstSyncCount
                
                // Should have same IDs
                afterSecondSync.map { it.id }.toSet() shouldBe afterFirstSync.map { it.id }.toSet()
            }
        }
    }
})
