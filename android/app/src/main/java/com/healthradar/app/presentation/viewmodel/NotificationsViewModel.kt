package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.domain.model.Notification
import com.healthradar.app.domain.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _notificationsState = MutableStateFlow(NotificationsState())
    val notificationsState: StateFlow<NotificationsState> = _notificationsState.asStateFlow()

    private val _filterState = MutableStateFlow(NotificationFilterState())
    val filterState: StateFlow<NotificationFilterState> = _filterState.asStateFlow()

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        viewModelScope.launch {
            _notificationsState.value = _notificationsState.value.copy(isLoading = true, error = null)

            try {
                val result = notificationRepository.getUserNotifications("current_user_id")
                result.fold(
                    onSuccess = { notifications ->
                        val filteredNotifications = applyFilter(notifications)
                        val unreadCount = notifications.count { !it.isRead }
                        
                        _notificationsState.value = _notificationsState.value.copy(
                            isLoading = false,
                            allNotifications = notifications,
                            filteredNotifications = filteredNotifications,
                            unreadCount = unreadCount,
                            isEmpty = notifications.isEmpty()
                        )
                    },
                    onFailure = { error ->
                        _notificationsState.value = _notificationsState.value.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load notifications"
                        )
                    }
                )
            } catch (e: Exception) {
                _notificationsState.value = _notificationsState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load notifications"
                )
            }
        }
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            try {
                val result = notificationRepository.markAsRead(notificationId)
                result.fold(
                    onSuccess = {
                        // Update local state immediately for better UX
                        val currentNotifications = _notificationsState.value.allNotifications.toMutableList()
                        val index = currentNotifications.indexOfFirst { it.id == notificationId }
                        if (index != -1) {
                            currentNotifications[index] = currentNotifications[index].copy(isRead = true)
                            val filteredNotifications = applyFilter(currentNotifications)
                            val unreadCount = currentNotifications.count { !it.isRead }
                            
                            _notificationsState.value = _notificationsState.value.copy(
                                allNotifications = currentNotifications,
                                filteredNotifications = filteredNotifications,
                                unreadCount = unreadCount
                            )
                        }
                    },
                    onFailure = { exception ->
                        _notificationsState.value = _notificationsState.value.copy(
                            error = exception.message ?: "Failed to mark notification as read"
                        )
                    }
                )
            } catch (e: Exception) {
                _notificationsState.value = _notificationsState.value.copy(
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            _notificationsState.value = _notificationsState.value.copy(isMarkingAllRead = true)

            try {
                val result = notificationRepository.markAllAsRead("current_user_id")
                result.fold(
                    onSuccess = {
                        // Update local state
                        val currentNotifications = _notificationsState.value.allNotifications.map { 
                            it.copy(isRead = true) 
                        }
                        val filteredNotifications = applyFilter(currentNotifications)
                        
                        _notificationsState.value = _notificationsState.value.copy(
                            isMarkingAllRead = false,
                            allNotifications = currentNotifications,
                            filteredNotifications = filteredNotifications,
                            unreadCount = 0
                        )
                    },
                    onFailure = { exception ->
                        _notificationsState.value = _notificationsState.value.copy(
                            isMarkingAllRead = false,
                            error = exception.message ?: "Failed to mark all notifications as read"
                        )
                    }
                )
            } catch (e: Exception) {
                _notificationsState.value = _notificationsState.value.copy(
                    isMarkingAllRead = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            try {
                val result = notificationRepository.deleteNotification(notificationId)
                result.fold(
                    onSuccess = {
                        // Remove from local state
                        val currentNotifications = _notificationsState.value.allNotifications.toMutableList()
                        currentNotifications.removeAll { it.id == notificationId }
                        val filteredNotifications = applyFilter(currentNotifications)
                        val unreadCount = currentNotifications.count { !it.isRead }
                        
                        _notificationsState.value = _notificationsState.value.copy(
                            allNotifications = currentNotifications,
                            filteredNotifications = filteredNotifications,
                            unreadCount = unreadCount,
                            isEmpty = currentNotifications.isEmpty()
                        )
                    },
                    onFailure = { exception ->
                        _notificationsState.value = _notificationsState.value.copy(
                            error = exception.message ?: "Failed to delete notification"
                        )
                    }
                )
            } catch (e: Exception) {
                _notificationsState.value = _notificationsState.value.copy(
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun onNotificationClicked(notification: Notification) {
        // Mark as read if not already read
        if (!notification.isRead) {
            markAsRead(notification.id)
        }

        // Handle navigation based on notification type
        when (notification.type) {
            "appointment_confirmed" -> {
                _notificationsState.value = _notificationsState.value.copy(
                    shouldNavigateToAppointments = true
                )
            }
            "appointment_reminder" -> {
                notification.appointmentId?.let { appointmentId ->
                    _notificationsState.value = _notificationsState.value.copy(
                        shouldNavigateToAppointmentDetail = true,
                        navigationAppointmentId = appointmentId
                    )
                }
            }
            "chat_message" -> {
                notification.appointmentId?.let { appointmentId ->
                    _notificationsState.value = _notificationsState.value.copy(
                        shouldNavigateToChat = true,
                        navigationAppointmentId = appointmentId
                    )
                }
            }
            "payment_success" -> {
                _notificationsState.value = _notificationsState.value.copy(
                    shouldNavigateToPaymentHistory = true
                )
            }
        }
    }

    fun onNavigationHandled() {
        _notificationsState.value = _notificationsState.value.copy(
            shouldNavigateToAppointments = false,
            shouldNavigateToAppointmentDetail = false,
            shouldNavigateToChat = false,
            shouldNavigateToPaymentHistory = false,
            navigationAppointmentId = null
        )
    }

    // Filter functions
    fun setReadStatusFilter(showOnlyUnread: Boolean) {
        _filterState.value = _filterState.value.copy(showOnlyUnread = showOnlyUnread)
        applyCurrentFilter()
    }

    fun setTypeFilter(type: String?) {
        _filterState.value = _filterState.value.copy(typeFilter = type)
        applyCurrentFilter()
    }

    fun clearFilters() {
        _filterState.value = NotificationFilterState()
        applyCurrentFilter()
    }

    private fun applyCurrentFilter() {
        val allNotifications = _notificationsState.value.allNotifications
        val filteredNotifications = applyFilter(allNotifications)
        
        _notificationsState.value = _notificationsState.value.copy(
            filteredNotifications = filteredNotifications
        )
    }

    private fun applyFilter(notifications: List<Notification>): List<Notification> {
        val filter = _filterState.value
        var filtered = notifications

        // Apply read status filter
        if (filter.showOnlyUnread) {
            filtered = filtered.filter { !it.isRead }
        }

        // Apply type filter
        filter.typeFilter?.let { type ->
            filtered = filtered.filter { it.type == type }
        }

        return filtered.sortedByDescending { it.createdAt }
    }

    fun refreshNotifications() {
        loadNotifications()
    }

    fun clearError() {
        _notificationsState.value = _notificationsState.value.copy(error = null)
    }
}

// State data classes
data class NotificationsState(
    val isLoading: Boolean = false,
    val isMarkingAllRead: Boolean = false,
    val allNotifications: List<Notification> = emptyList(),
    val filteredNotifications: List<Notification> = emptyList(),
    val unreadCount: Int = 0,
    val error: String? = null,
    val isEmpty: Boolean = false,
    val shouldNavigateToAppointments: Boolean = false,
    val shouldNavigateToAppointmentDetail: Boolean = false,
    val shouldNavigateToChat: Boolean = false,
    val shouldNavigateToPaymentHistory: Boolean = false,
    val navigationAppointmentId: String? = null
)

data class NotificationFilterState(
    val showOnlyUnread: Boolean = false,
    val typeFilter: String? = null
)