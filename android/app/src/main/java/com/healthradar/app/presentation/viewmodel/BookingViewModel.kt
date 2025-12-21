package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.domain.model.Appointment
import com.healthradar.app.domain.model.Provider
import com.healthradar.app.domain.model.Service
import com.healthradar.app.domain.model.Branch
import com.healthradar.app.domain.usecase.BookAppointmentUseCase
import com.healthradar.app.domain.repository.ProviderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val bookAppointmentUseCase: BookAppointmentUseCase,
    private val providerRepository: ProviderRepository
) : ViewModel() {

    private val _bookingState = MutableStateFlow(BookingState())
    val bookingState: StateFlow<BookingState> = _bookingState.asStateFlow()

    private val _availabilityState = MutableStateFlow(AvailabilityState())
    val availabilityState: StateFlow<AvailabilityState> = _availabilityState.asStateFlow()

    private val _selectionState = MutableStateFlow(SelectionState())
    val selectionState: StateFlow<SelectionState> = _selectionState.asStateFlow()

    fun initializeBooking(providerId: String, serviceId: String? = null, branchId: String? = null) {
        viewModelScope.launch {
            _bookingState.value = _bookingState.value.copy(isLoading = true, error = null)

            try {
                // Load provider information
                val provider = providerRepository.getProviderById(providerId).first()
                if (provider != null) {
                    _bookingState.value = _bookingState.value.copy(
                        isLoading = false,
                        provider = provider
                    )

                    // Load services and branches
                    loadProviderServices(providerId)
                    loadProviderBranches(providerId)

                    // Pre-select service and branch if provided
                    serviceId?.let { selectService(it) }
                    branchId?.let { selectBranch(it) }
                } else {
                    _bookingState.value = _bookingState.value.copy(
                        isLoading = false,
                        error = "Provider not found"
                    )
                }
            } catch (e: Exception) {
                _bookingState.value = _bookingState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to initialize booking"
                )
            }
        }
    }

    private fun loadProviderServices(providerId: String) {
        viewModelScope.launch {
            try {
                val result = providerRepository.getProviderServices(providerId)
                result.fold(
                    onSuccess = { services ->
                        _selectionState.value = _selectionState.value.copy(
                            availableServices = services
                        )
                    },
                    onFailure = { exception ->
                        _bookingState.value = _bookingState.value.copy(
                            error = exception.message ?: "Failed to load services"
                        )
                    }
                )
            } catch (e: Exception) {
                _bookingState.value = _bookingState.value.copy(
                    error = e.message ?: "Failed to load services"
                )
            }
        }
    }

    private fun loadProviderBranches(providerId: String) {
        viewModelScope.launch {
            try {
                val result = providerRepository.getProviderBranches(providerId)
                result.fold(
                    onSuccess = { branches ->
                        _selectionState.value = _selectionState.value.copy(
                            availableBranches = branches,
                            hasMultipleBranches = branches.size > 1
                        )
                        
                        // Auto-select if only one branch
                        if (branches.size == 1) {
                            selectBranch(branches.first().id)
                        }
                    },
                    onFailure = { exception ->
                        _bookingState.value = _bookingState.value.copy(
                            error = exception.message ?: "Failed to load branches"
                        )
                    }
                )
            } catch (e: Exception) {
                _bookingState.value = _bookingState.value.copy(
                    error = e.message ?: "Failed to load branches"
                )
            }
        }
    }

    fun selectDate(date: LocalDate) {
        _selectionState.value = _selectionState.value.copy(selectedDate = date)
        
        // Load available time slots for the selected date
        loadAvailableTimeSlots(date)
    }

    fun selectTime(time: LocalTime) {
        _selectionState.value = _selectionState.value.copy(selectedTime = time)
        validateBookingData()
    }

    fun selectService(serviceId: String) {
        val service = _selectionState.value.availableServices.find { it.id == serviceId }
        _selectionState.value = _selectionState.value.copy(selectedService = service)
        validateBookingData()
    }

    fun selectBranch(branchId: String) {
        val branch = _selectionState.value.availableBranches.find { it.id == branchId }
        _selectionState.value = _selectionState.value.copy(selectedBranch = branch)
        validateBookingData()
    }

    fun selectConsultationType(type: ConsultationType) {
        _selectionState.value = _selectionState.value.copy(consultationType = type)
        validateBookingData()
    }

    fun updateNotes(notes: String) {
        _selectionState.value = _selectionState.value.copy(notes = notes)
    }

    private fun loadAvailableTimeSlots(date: LocalDate) {
        viewModelScope.launch {
            _availabilityState.value = _availabilityState.value.copy(isLoading = true)

            try {
                // Simulate loading available time slots
                // In a real implementation, this would call an API
                val timeSlots = generateTimeSlots()
                
                _availabilityState.value = _availabilityState.value.copy(
                    isLoading = false,
                    availableTimeSlots = timeSlots,
                    selectedDate = date
                )
            } catch (e: Exception) {
                _availabilityState.value = _availabilityState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load time slots"
                )
            }
        }
    }

    private fun generateTimeSlots(): List<LocalTime> {
        // Generate time slots from 9 AM to 5 PM with 30-minute intervals
        val slots = mutableListOf<LocalTime>()
        var currentTime = LocalTime.of(9, 0)
        val endTime = LocalTime.of(17, 0)
        
        while (currentTime.isBefore(endTime)) {
            slots.add(currentTime)
            currentTime = currentTime.plusMinutes(30)
        }
        
        return slots
    }

    fun bookAppointment() {
        viewModelScope.launch {
            val selection = _selectionState.value
            val provider = _bookingState.value.provider
            
            if (!isBookingDataValid()) {
                _bookingState.value = _bookingState.value.copy(
                    error = "Please fill in all required fields"
                )
                return@launch
            }

            _bookingState.value = _bookingState.value.copy(isBooking = true, error = null)

            try {
                val result = bookAppointmentUseCase(
                    providerId = provider!!.id,
                    serviceId = selection.selectedService?.id,
                    branchId = selection.selectedBranch?.id,
                    appointmentDate = selection.selectedDate!!.format(DateTimeFormatter.ISO_LOCAL_DATE),
                    appointmentTime = selection.selectedTime!!.format(DateTimeFormatter.ofPattern("HH:mm")),
                    consultationType = selection.consultationType!!.name.lowercase(),
                    notes = selection.notes.takeIf { it.isNotBlank() }
                )

                result.fold(
                    onSuccess = { appointment ->
                        _bookingState.value = _bookingState.value.copy(
                            isBooking = false,
                            isSuccess = true,
                            bookedAppointment = appointment,
                            shouldNavigateToPayment = true
                        )
                    },
                    onFailure = { exception ->
                        _bookingState.value = _bookingState.value.copy(
                            isBooking = false,
                            error = exception.message ?: "Booking failed"
                        )
                    }
                )
            } catch (e: Exception) {
                _bookingState.value = _bookingState.value.copy(
                    isBooking = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    private fun validateBookingData() {
        val selection = _selectionState.value
        val isValid = selection.selectedDate != null &&
                selection.selectedTime != null &&
                selection.consultationType != null &&
                (selection.selectedService != null || _selectionState.value.availableServices.isEmpty()) &&
                (selection.selectedBranch != null || !_selectionState.value.hasMultipleBranches)

        _bookingState.value = _bookingState.value.copy(isBookingDataValid = isValid)
    }

    private fun isBookingDataValid(): Boolean {
        val selection = _selectionState.value
        val provider = _bookingState.value.provider
        
        return provider != null &&
                selection.selectedDate != null &&
                selection.selectedTime != null &&
                selection.consultationType != null &&
                (selection.selectedService != null || _selectionState.value.availableServices.isEmpty()) &&
                (selection.selectedBranch != null || !_selectionState.value.hasMultipleBranches)
    }

    fun onNavigatedToPayment() {
        _bookingState.value = _bookingState.value.copy(shouldNavigateToPayment = false)
    }

    fun clearError() {
        _bookingState.value = _bookingState.value.copy(error = null)
        _availabilityState.value = _availabilityState.value.copy(error = null)
    }

    fun resetBooking() {
        _bookingState.value = BookingState()
        _availabilityState.value = AvailabilityState()
        _selectionState.value = SelectionState()
    }
}

// State data classes
data class BookingState(
    val isLoading: Boolean = false,
    val isBooking: Boolean = false,
    val isSuccess: Boolean = false,
    val provider: Provider? = null,
    val bookedAppointment: Appointment? = null,
    val error: String? = null,
    val isBookingDataValid: Boolean = false,
    val shouldNavigateToPayment: Boolean = false
)

data class AvailabilityState(
    val isLoading: Boolean = false,
    val selectedDate: LocalDate? = null,
    val availableTimeSlots: List<LocalTime> = emptyList(),
    val error: String? = null
)

data class SelectionState(
    val selectedDate: LocalDate? = null,
    val selectedTime: LocalTime? = null,
    val selectedService: Service? = null,
    val selectedBranch: Branch? = null,
    val consultationType: ConsultationType? = null,
    val notes: String = "",
    val availableServices: List<Service> = emptyList(),
    val availableBranches: List<Branch> = emptyList(),
    val hasMultipleBranches: Boolean = false
)

enum class ConsultationType {
    IN_PERSON,
    VIDEO
}