package com.healthradar.app.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.healthradar.app.data.local.entity.AppointmentEntity
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.*
import io.kotest.property.checkAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Feature: healthradar-android-app, Property 74: Appointment caching
 * Validates: Requirements 16.1
 * 
 * Property-based tests for appointment caching functionality.
 * Tests that appointments viewed while online are properly cached locally.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AppointmentCachingPropertyTest : StringSpec({

    lateinit var database: HealthRadarDatabase
    lateinit var context: Context

    beforeTest {
        context = ApplicationProvider.getApplicationContext()
        // Create in-memory database for testing
        database = Room.inMemoryDatabaseBuilder(
            context,
            HealthRadarDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    afterTest {
        database.close()
    }

    // Custom generators for appointment data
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

    "Property 74: Appointment caching - any appointment inserted should be retrievable" {
        checkAll(100, arbAppointmentEntity()) { appointment ->
            runBlocking {
                // Insert appointment (simulating caching)
                database.appointmentDao().insertAppointment(appointment)
                
                // Retrieve appointment
                val cached = database.appointmentDao().getAppointmentById(appointment.id).first()
                
                // Appointment should be cached correctly
                cached shouldBe appointment
            }
        }
    }

    "Property 74: Appointment caching - multiple appointments for same user should all be cached" {
        checkAll(100, arbUserId(), Arb.list(arbAppointmentEntity(), 1..10)) { userId, appointments ->
            runBlocking {
                // Update all appointments to have the same userId
                val userAppointments = appointments.mapIndexed { index, apt ->
                    apt.copy(
                        id = "apt_${userId}_$index",
                        userId = userId
                    )
                }
                
                // Insert all appointments
                database.appointmentDao().insertAppointments(userAppointments)
                
                // Retrieve all appointments for user
                val cached = database.appointmentDao().getAppointmentsByUserId(userId).first()
                
                // All appointments should be cached
                cached.size shouldBe userAppointments.size
                cached.map { it.id }.toSet() shouldBe userAppointments.map { it.id }.toSet()
            }
        }
    }

    "Property 74: Appointment caching - appointments should be sorted by date descending" {
        checkAll(100, arbUserId()) { userId ->
            runBlocking {
                // Create appointments with different dates
                val appointments = listOf(
                    AppointmentEntity(
                        id = "apt1", userId = userId, providerId = "p1", serviceId = null,
                        branchId = null, appointmentDate = "2024-01-15", appointmentTime = "10:00",
                        consultationType = "in-person", status = "confirmed", notes = null,
                        createdAt = "2024-01-01T10:00:00Z"
                    ),
                    AppointmentEntity(
                        id = "apt2", userId = userId, providerId = "p2", serviceId = null,
                        branchId = null, appointmentDate = "2024-03-20", appointmentTime = "14:00",
                        consultationType = "video", status = "pending", notes = null,
                        createdAt = "2024-01-02T10:00:00Z"
                    ),
                    AppointmentEntity(
                        id = "apt3", userId = userId, providerId = "p3", serviceId = null,
                        branchId = null, appointmentDate = "2024-02-10", appointmentTime = "09:00",
                        consultationType = "in-person", status = "completed", notes = null,
                        createdAt = "2024-01-03T10:00:00Z"
                    )
                )
                
                // Insert appointments
                database.appointmentDao().insertAppointments(appointments)
                
                // Retrieve appointments
                val cached = database.appointmentDao().getAppointmentsByUserId(userId).first()
                
                // Should be sorted by date descending (most recent first)
                cached.map { it.appointmentDate } shouldBe listOf("2024-03-20", "2024-02-10", "2024-01-15")
            }
        }
    }

    "Property 74: Appointment caching - updating cached appointment should persist changes" {
        checkAll(100, arbAppointmentEntity(), arbStatus()) { appointment, newStatus ->
            runBlocking {
                // Insert original appointment
                database.appointmentDao().insertAppointment(appointment)
                
                // Update appointment status
                val updated = appointment.copy(status = newStatus)
                database.appointmentDao().updateAppointment(updated)
                
                // Retrieve updated appointment
                val cached = database.appointmentDao().getAppointmentById(appointment.id).first()
                
                // Status should be updated
                cached?.status shouldBe newStatus
                cached?.id shouldBe appointment.id
            }
        }
    }

    "Property 74: Appointment caching - deleting cached appointment should remove it" {
        checkAll(100, arbAppointmentEntity()) { appointment ->
            runBlocking {
                // Insert appointment
                database.appointmentDao().insertAppointment(appointment)
                
                // Verify it exists
                val beforeDelete = database.appointmentDao().getAppointmentById(appointment.id).first()
                beforeDelete shouldBe appointment
                
                // Delete appointment
                database.appointmentDao().deleteAppointment(appointment.id)
                
                // Should no longer exist
                val afterDelete = database.appointmentDao().getAppointmentById(appointment.id).first()
                afterDelete shouldBe null
            }
        }
    }

    "Property 74: Appointment caching - inserting duplicate appointment should replace existing" {
        checkAll(100, arbAppointmentEntity(), arbStatus()) { appointment, newStatus ->
            runBlocking {
                // Insert original appointment
                database.appointmentDao().insertAppointment(appointment)
                
                // Insert same appointment with different status (should replace)
                val updated = appointment.copy(status = newStatus)
                database.appointmentDao().insertAppointment(updated)
                
                // Should have the new status
                val cached = database.appointmentDao().getAppointmentById(appointment.id).first()
                cached?.status shouldBe newStatus
                
                // Should only have one appointment with this ID
                val allForUser = database.appointmentDao().getAppointmentsByUserId(appointment.userId).first()
                allForUser.count { it.id == appointment.id } shouldBe 1
            }
        }
    }

    "Property 74: Appointment caching - clearing all appointments should empty cache" {
        checkAll(100, Arb.list(arbAppointmentEntity(), 1..20)) { appointments ->
            runBlocking {
                // Insert multiple appointments
                database.appointmentDao().insertAppointments(appointments)
                
                // Clear all
                database.appointmentDao().deleteAllAppointments()
                
                // All should be gone
                for (appointment in appointments) {
                    val cached = database.appointmentDao().getAppointmentById(appointment.id).first()
                    cached shouldBe null
                }
            }
        }
    }

    "Property 74: Appointment caching - appointments with all consultation types should be cached" {
        checkAll(100, arbUserId()) { userId ->
            runBlocking {
                val inPersonApt = AppointmentEntity(
                    id = "apt_in_person", userId = userId, providerId = "p1", serviceId = null,
                    branchId = null, appointmentDate = "2024-01-15", appointmentTime = "10:00",
                    consultationType = "in-person", status = "confirmed", notes = null,
                    createdAt = "2024-01-01T10:00:00Z"
                )
                val videoApt = AppointmentEntity(
                    id = "apt_video", userId = userId, providerId = "p2", serviceId = null,
                    branchId = null, appointmentDate = "2024-01-16", appointmentTime = "14:00",
                    consultationType = "video", status = "pending", notes = null,
                    createdAt = "2024-01-02T10:00:00Z"
                )
                
                // Insert both types
                database.appointmentDao().insertAppointments(listOf(inPersonApt, videoApt))
                
                // Both should be cached
                val cached = database.appointmentDao().getAppointmentsByUserId(userId).first()
                cached.size shouldBe 2
                cached.map { it.consultationType }.toSet() shouldBe setOf("in-person", "video")
            }
        }
    }

    "Property 74: Appointment caching - appointments with all statuses should be cached" {
        checkAll(100, arbUserId()) { userId ->
            runBlocking {
                val statuses = listOf("pending", "confirmed", "completed", "cancelled")
                val appointments = statuses.mapIndexed { index, status ->
                    AppointmentEntity(
                        id = "apt_$status", userId = userId, providerId = "p$index", serviceId = null,
                        branchId = null, appointmentDate = "2024-01-${15 + index}", appointmentTime = "10:00",
                        consultationType = "in-person", status = status, notes = null,
                        createdAt = "2024-01-0${index + 1}T10:00:00Z"
                    )
                }
                
                // Insert all
                database.appointmentDao().insertAppointments(appointments)
                
                // All should be cached
                val cached = database.appointmentDao().getAppointmentsByUserId(userId).first()
                cached.size shouldBe statuses.size
                cached.map { it.status }.toSet() shouldBe statuses.toSet()
            }
        }
    }

    "Property 74: Appointment caching - appointments with optional fields should be cached correctly" {
        checkAll(100, arbUserId()) { userId ->
            runBlocking {
                // Appointment with all optional fields null
                val minimalApt = AppointmentEntity(
                    id = "apt_minimal", userId = userId, providerId = "p1", serviceId = null,
                    branchId = null, appointmentDate = "2024-01-15", appointmentTime = "10:00",
                    consultationType = "in-person", status = "pending", notes = null,
                    createdAt = "2024-01-01T10:00:00Z"
                )
                
                // Appointment with all optional fields populated
                val fullApt = AppointmentEntity(
                    id = "apt_full", userId = userId, providerId = "p2", serviceId = "service123",
                    branchId = "branch456", appointmentDate = "2024-01-16", appointmentTime = "14:00",
                    consultationType = "video", status = "confirmed", notes = "Patient has allergies",
                    createdAt = "2024-01-02T10:00:00Z"
                )
                
                // Insert both
                database.appointmentDao().insertAppointments(listOf(minimalApt, fullApt))
                
                // Both should be cached correctly
                val cached = database.appointmentDao().getAppointmentsByUserId(userId).first()
                cached.size shouldBe 2
                
                val cachedMinimal = cached.find { it.id == "apt_minimal" }
                cachedMinimal?.serviceId shouldBe null
                cachedMinimal?.branchId shouldBe null
                cachedMinimal?.notes shouldBe null
                
                val cachedFull = cached.find { it.id == "apt_full" }
                cachedFull?.serviceId shouldBe "service123"
                cachedFull?.branchId shouldBe "branch456"
                cachedFull?.notes shouldBe "Patient has allergies"
            }
        }
    }
})
