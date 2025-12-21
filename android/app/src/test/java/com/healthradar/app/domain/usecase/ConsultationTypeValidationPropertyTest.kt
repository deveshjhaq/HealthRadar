package com.healthradar.app.domain.usecase

import com.healthradar.app.domain.model.Appointment
import com.healthradar.app.domain.repository.AppointmentRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.*
import io.kotest.property.checkAll
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Feature: healthradar-android-app, Property 16: Consultation type validation
 * Validates: Requirements 4.4
 * 
 * Property-based tests for consultation type validation in appointment booking.
 * Tests that only "in-person" or "video" consultation types are accepted.
 */
class ConsultationTypeValidationPropertyTest : StringSpec({

    lateinit var appointmentRepository: AppointmentRepository
    lateinit var bookAppointmentUseCase: BookAppointmentUseCase

    beforeTest {
        appointmentRepository = mockk()
        bookAppointmentUseCase = BookAppointmentUseCase(appointmentRepository)
    }

    "Property 16: Consultation type validation - only in-person and video are valid" {
        checkAll(100,
            Arb.uuid().map { it.toString() }, // providerId
            Arb.uuid().map { it.toString() }, // serviceId
            Arb.uuid().map { it.toString() }, // branchId
            Arb.localDate(
                minDate = LocalDate.now(),
                maxDate = LocalDate.now().plusMonths(3)
            ).map { it.format(DateTimeFormatter.ISO_LOCAL_DATE) }, // appointmentDate
            Arb.localTime().map { it.format(DateTimeFormatter.ofPattern("HH:mm")) }, // appointmentTime
            Arb.string(0..100) // notes
        ) { providerId, serviceId, branchId, appointmentDate, appointmentTime, notes ->
            // Test valid consultation types
            val validTypes = listOf("in-person", "video")
            
            validTypes.forEach { consultationType ->
                // Mock successful appointment creation
                val mockAppointment = Appointment(
                    id = "apt_${System.currentTimeMillis()}",
                    userId = "user_123",
                    providerId = providerId,
                    serviceId = serviceId,
                    branchId = branchId,
                    appointmentDate = appointmentDate,
                    appointmentTime = appointmentTime,
                    consultationType = consultationType,
                    status = "pending",
                    notes = notes,
                    createdAt = "2024-01-01T00:00:00Z"
                )
                
                coEvery {
                    appointmentRepository.createAppointment(
                        providerId = providerId,
                        serviceId = serviceId,
                        branchId = branchId,
                        appointmentDate = appointmentDate,
                        appointmentTime = appointmentTime,
                        consultationType = consultationType,
                        notes = any()
                    )
                } returns Result.success(mockAppointment)
                
                // Execute booking
                val result = runBlocking {
                    bookAppointmentUseCase(
                        providerId = providerId,
                        serviceId = serviceId,
                        branchId = branchId,
                        appointmentDate = appointmentDate,
                        appointmentTime = appointmentTime,
                        consultationType = consultationType,
                        notes = notes
                    )
                }
                
                // Verify booking was successful for valid types
                result.isSuccess shouldBe true
            }
        }
    }

    "Property 16: Consultation type validation - invalid types should be rejected" {
        checkAll(100,
            Arb.uuid().map { it.toString() },
            Arb.uuid().map { it.toString() },
            Arb.uuid().map { it.toString() },
            Arb.localDate(
                minDate = LocalDate.now(),
                maxDate = LocalDate.now().plusMonths(3)
            ).map { it.format(DateTimeFormatter.ISO_LOCAL_DATE) },
            Arb.localTime().map { it.format(DateTimeFormatter.ofPattern("HH:mm")) },
            Arb.string(1..20).filter { it !in listOf("in-person", "video") }, // invalid consultation type
            Arb.string(0..100)
        ) { providerId, serviceId, branchId, appointmentDate, appointmentTime, invalidType, notes ->
            // Execute booking with invalid consultation type
            val result = runBlocking {
                bookAppointmentUseCase(
                    providerId = providerId,
                    serviceId = serviceId,
                    branchId = branchId,
                    appointmentDate = appointmentDate,
                    appointmentTime = appointmentTime,
                    consultationType = invalidType,
                    notes = notes
                )
            }
            
            // Verify booking failed
            result.isFailure shouldBe true
            result.exceptionOrNull()?.message shouldBe "Consultation type must be either 'in-person' or 'video'"
        }
    }

    "Property 16: Consultation type validation - case sensitivity check" {
        val invalidCaseVariations = listOf(
            "In-Person", "IN-PERSON", "In-person", "IN-person",
            "Video", "VIDEO", "VIdeo"
        )
        
        checkAll(100,
            Arb.uuid().map { it.toString() },
            Arb.uuid().map { it.toString() },
            Arb.uuid().map { it.toString() },
            Arb.localDate(
                minDate = LocalDate.now(),
                maxDate = LocalDate.now().plusMonths(3)
            ).map { it.format(DateTimeFormatter.ISO_LOCAL_DATE) },
            Arb.localTime().map { it.format(DateTimeFormatter.ofPattern("HH:mm")) },
            Arb.of(invalidCaseVariations),
            Arb.string(0..100)
        ) { providerId, serviceId, branchId, appointmentDate, appointmentTime, invalidCase, notes ->
            // Execute booking with wrong case
            val result = runBlocking {
                bookAppointmentUseCase(
                    providerId = providerId,
                    serviceId = serviceId,
                    branchId = branchId,
                    appointmentDate = appointmentDate,
                    appointmentTime = appointmentTime,
                    consultationType = invalidCase,
                    notes = notes
                )
            }
            
            // Verify booking failed (case-sensitive validation)
            result.isFailure shouldBe true
        }
    }

    "Property 16: Consultation type validation - empty or whitespace should be rejected" {
        val invalidValues = listOf("", " ", "  ", "\t", "\n")
        
        checkAll(100,
            Arb.uuid().map { it.toString() },
            Arb.uuid().map { it.toString() },
            Arb.uuid().map { it.toString() },
            Arb.localDate(
                minDate = LocalDate.now(),
                maxDate = LocalDate.now().plusMonths(3)
            ).map { it.format(DateTimeFormatter.ISO_LOCAL_DATE) },
            Arb.localTime().map { it.format(DateTimeFormatter.ofPattern("HH:mm")) },
            Arb.of(invalidValues),
            Arb.string(0..100)
        ) { providerId, serviceId, branchId, appointmentDate, appointmentTime, emptyType, notes ->
            // Execute booking with empty consultation type
            val result = runBlocking {
                bookAppointmentUseCase(
                    providerId = providerId,
                    serviceId = serviceId,
                    branchId = branchId,
                    appointmentDate = appointmentDate,
                    appointmentTime = appointmentTime,
                    consultationType = emptyType,
                    notes = notes
                )
            }
            
            // Verify booking failed
            result.isFailure shouldBe true
        }
    }
})
