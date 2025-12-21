package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.domain.model.Appointment
import com.healthradar.app.domain.model.ChatMessage
import com.healthradar.app.domain.repository.AppointmentRepository
import com.healthradar.app.domain.repository.ChatRepository
import com.healthradar.app.domain.usecase.CancelAppointmentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppointmentViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository,
    private val chatRepository: ChatRepository,
    private val cancelAppointmentUseCase: CancelAppointmentUseCase
) : ViewModel() {

    private val _appointmentsState = MutableStateFlow(AppointmentsState())
    val appointmentsState: StateFlow<AppointmentsState> = _appointmentsState.asStateFlow()

    private val _appointmentDetailState = MutableStateFlow(AppointmentDetailState())
    val appointmentDetailState: StateFlow<AppointmentDetailState> = _appointmentDetailState.asStateFlow()

    private val _chatState = MutableStateFlow(AppointmentChatState())
    val chatState: StateFlow<AppointmentChatState> = _chatState.asStateFlow()

    private val _filterState = MutableStateFlow(AppointmentFilterState())
    val filterState: StateFlow<AppointmentFilterState> = _filterState.asStateFlow()

    init {
        loadAppointments()
    }

    fun loadAppointments() {
        viewModelScope.launch {
            _appointmentsState.value = _appointmentsState.value.copy(isLoading = true, error = null)

            try {
                // Get appointments from repository using Flow
                appointmentRepository.getAppointments("current_user_id").collectLatest { appointments ->
                    val filteredAppointments = applyFilters(appointments)
                    val sortedAppointments = sortAppointments(filteredAppointments)
                    
                    _appointmentsState.value = _appointmentsState.value.copy(
                        isLoading = false,
                        appointments = sortedAppointments,
                        isEmpty = sortedAppointments.isEmpty()
                    )
                }
            } catch (e: Exception) {
                _appointmentsState.value = _appointmentsState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load appointments"
                )
            }
        }
    }

    fun loadAppointmentDetails(appointmentId: String) {
        viewModelScope.launch {
            _appointmentDetailState.value = _appointmentDetailState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                appointmentRepository.getAppointmentById(appointmentId).collectLatest { appointment ->
                    if (appointment != null) {
                        _appointmentDetailState.value = _appointmentDetailState.value.copy(
                            isLoading = false,
                            appointment = appointment,
                            canJoinVideoCall = canJoinVideoCall(appointment),
                            canWriteReview = canWriteReview(appointment),
                            canCancel = canCancelAppointment(appointment)
                        )
                        
                        // Load chat messages for this appointment
                        loadChatMessages(appointmentId)
                    } else {
                        _appointmentDetailState.value = _appointmentDetailState.value.copy(
                            isLoading = false,
                            error = "Appointment not found"
                        )
                    }
                }
            } catch (e: Exception) {
                _appointmentDetailState.value = _appointmentDetailState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load appointment details"
                )
            }
        }
    }

    private fun loadChatMessages(appointmentId: String) {
        viewModelScope.launch {
            _chatState.value = _chatState.value.copy(isLoading = true, error = null)

            try {
                val result = chatRepository.getAppointmentMessages(appointmentId)
                result.fold(
                    onSuccess = { messages ->
                        _chatState.value = _chatState.value.copy(
                            isLoading = false,
                            messages = messages.sortedBy { it.createdAt }
                        )
                    },
                    onFailure = { error ->
                        _chatState.value = _chatState.value.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load chat messages"
                        )
                    }
                )
            } catch (e: Exception) {
                _chatState.value = _chatState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load chat messages"
                )
            }
        }
    }

    fun cancelAppointment(appointmentId: String, reason: String? = null) {
        viewModelScope.launch {
            _appointmentDetailState.value = _appointmentDetailState.value.copy(
                isCancelling = true,
                error = null
            )

            try {
                val result = cancelAppointmentUseCase(appointmentId)
                result.fold(
                    onSuccess = {
                        _appointmentDetailState.value = _appointmentDetailState.value.copy(
                            isCancelling = false,
                            appointment = null,
                            canCancel = false
                        )
                    },
                    onFailure = { exception ->
                        _appointmentDetailState.value = _appointmentDetailState.value.copy(
                            isCancelling = false,
                            error = exception.message ?: "Failed to cancel appointment"
                        )
                    }
                )
            } catch (e: Exception) {
                _appointmentDetailState.value = _appointmentDetailState.value.copy(
                    isCancelling = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun joinVideoCall(appointmentId: String) {
        val appointment = _appointmentDetailState.value.appointment
        if (appointment != null && canJoinVideoCall(appointment)) {
            _appointmentDetailState.value = _appointmentDetailState.value.copy(
                shouldNavigateToVideoCall = true,
                videoCallData = VideoCallData(
                    appointmentId = appointmentId,
                    roomId = "room_$appointmentId",
                    providerName = appointment.provider?.name ?: "Provider"
                )
            )
        }
    }

    fun navigateToReview(appointmentId: String) {
        val appointment = _appointmentDetailState.value.appointment
        if (appointment != null && canWriteReview(appointment)) {
            _appointmentDetailState.value = _appointmentDetailState.value.copy(
                shouldNavigateToReview = true,
                reviewData = ReviewNavigationData(
                    appointmentId = appointmentId,
                    providerId = appointment.providerId,
                    providerName = appointment.provider?.name ?: "Provider"
                )
            )
        }
    }

    fun onNavigatedToVideoCall() {
        _appointmentDetailState.value = _appointmentDetailState.value.copy(
            shouldNavigateToVideoCall = false,
            videoCallData = null
        )
    }

    fun onNavigatedToReview() {
        _appointmentDetailState.value = _appointmentDetailState.value.copy(
            shouldNavigateToReview = false,
            reviewData = null
        )
    }

    // Filter functions
    fun setStatusFilter(status: AppointmentStatus?) {
        _filterState.value = _filterState.value.copy(statusFilter = status)
        refreshAppointments()
    }

    fun setDateRangeFilter(startDate: String?, endDate: String?) {
        _filterState.value = _filterState.value.copy(
            startDate = startDate,
            endDate = endDate
        )
        refreshAppointments()
    }

    fun setSortOrder(sortOrder: AppointmentSortOrder) {
        _filterState.value = _filterState.value.copy(sortOrder = sortOrder)
        refreshAppointments()
    }

    fun clearFilters() {
        _filterState.value = AppointmentFilterState()
        refreshAppointments()
    }

    private fun refreshAppointments() {
        val currentAppointments = _appointmentsState.value.appointments
        val filteredAppointments = applyFilters(currentAppointments)
        val sortedAppointments = sortAppointments(filteredAppointments)
        
        _appointmentsState.value = _appointmentsState.value.copy(
            appointments = sortedAppointments,
            isEmpty = sortedAppointments.isEmpty()
        )
    }

    private fun applyFilters(appointments: List<Appointment>): List<Appointment> {
        val filter = _filterState.value
        var filtered = appointments

        // Apply status filter
        filter.statusFilter?.let { status ->
            filtered = filtered.filter { it.status.equals(status.name, ignoreCase = true) }
        }

        // Apply date range filter
        if (filter.startDate != null && filter.endDate != null) {
            filtered = filtered.filter { appointment ->
                appointment.appointmentDate >= filter.startDate && 
                appointment.appointmentDate <= filter.endDate
            }
        }

        return filtered
    }

    private fun sortAppointments(appointments: List<Appointment>): List<Appointment> {
        return when (_filterState.value.sortOrder) {
            AppointmentSortOrder.DATE_DESC -> appointments.sortedByDescending { it.appointmentDate }
            AppointmentSortOrder.DATE_ASC -> appointments.sortedBy { it.appointmentDate }
            AppointmentSortOrder.STATUS -> appointments.sortedBy { it.status }
            AppointmentSortOrder.PROVIDER -> appointments.sortedBy { it.provider?.name }
        }
    }

    private fun canJoinVideoCall(appointment: Appointment): Boolean {
        return appointment.status.equals("confirmed", ignoreCase = true) &&
                appointment.consultationType.equals("video", ignoreCase = true)
    }

    private fun canWriteReview(appointment: Appointment): Boolean {
        return appointment.status.equals("completed", ignoreCase = true)
    }

    private fun canCancelAppointment(appointment: Appointment): Boolean {
        return appointment.status.equals("confirmed", ignoreCase = true) ||
                appointment.status.equals("pending", ignoreCase = true)
    }

    fun clearError() {
        _appointmentsState.value = _appointmentsState.value.copy(error = null)
        _appointmentDetailState.value = _appointmentDetailState.value.copy(error = null)
        _chatState.value = _chatState.value.copy(error = null)
    }
}

// State data classes
data class AppointmentsState(
    val isLoading: Boolean = false,
    val appointments: List<Appointment> = emptyList(),
    val error: String? = null,
    val isEmpty: Boolean = false
)

data class AppointmentDetailState(
    val isLoading: Boolean = false,
    val isCancelling: Boolean = false,
    val appointment: Appointment? = null,
    val error: String? = null,
    val canJoinVideoCall: Boolean = false,
    val canWriteReview: Boolean = false,
    val canCancel: Boolean = false,
    val shouldNavigateToVideoCall: Boolean = false,
    val shouldNavigateToReview: Boolean = false,
    val videoCallData: VideoCallData? = null,
    val reviewData: ReviewNavigationData? = null
)



data class AppointmentChatState(
    val isLoading: Boolean = false,
    val messages: List<ChatMessage> = emptyList(),
    val error: String? = null
)

data class AppointmentFilterState(
    val statusFilter: AppointmentStatus? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val sortOrder: AppointmentSortOrder = AppointmentSortOrder.DATE_DESC
)

data class VideoCallData(
    val appointmentId: String,
    val roomId: String,
    val providerName: String
)

data class ReviewNavigationData(
    val appointmentId: String,
    val providerId: String,
    val providerName: String
)

enum class AppointmentStatus {
    PENDING,
    CONFIRMED,
    COMPLETED,
    CANCELLED
}

enum class AppointmentSortOrder {
    DATE_DESC,
    DATE_ASC,
    STATUS,
    PROVIDER
}