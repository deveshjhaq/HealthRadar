package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.domain.model.Appointment
import com.healthradar.app.domain.repository.AppointmentRepository
import com.healthradar.app.domain.usecase.SubmitReviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository,
    private val submitReviewUseCase: SubmitReviewUseCase
) : ViewModel() {

    private val _reviewState = MutableStateFlow(ReviewState())
    val reviewState: StateFlow<ReviewState> = _reviewState.asStateFlow()

    fun loadAppointmentForReview(appointmentId: String) {
        viewModelScope.launch {
            _reviewState.value = _reviewState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                appointmentRepository.getAppointmentById(appointmentId).collect { appointment ->
                    if (appointment != null) {
                        // Validate that appointment can be reviewed
                        if (appointment.status.equals("completed", ignoreCase = true)) {
                            _reviewState.value = _reviewState.value.copy(
                                isLoading = false,
                                appointment = appointment,
                                canSubmitReview = true
                            )
                        } else {
                            _reviewState.value = _reviewState.value.copy(
                                isLoading = false,
                                error = "Only completed appointments can be reviewed",
                                canSubmitReview = false
                            )
                        }
                    } else {
                        _reviewState.value = _reviewState.value.copy(
                            isLoading = false,
                            error = "Appointment not found"
                        )
                    }
                }
            } catch (e: Exception) {
                _reviewState.value = _reviewState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load appointment"
                )
            }
        }
    }

    fun updateRating(rating: Int) {
        _reviewState.value = _reviewState.value.copy(
            rating = rating,
            isRatingValid = rating in 1..5
        )
    }

    fun updateComment(comment: String) {
        val trimmedComment = comment.trim()
        _reviewState.value = _reviewState.value.copy(
            comment = comment,
            isCommentValid = trimmedComment.length <= MAX_COMMENT_LENGTH,
            commentError = if (trimmedComment.length > MAX_COMMENT_LENGTH) {
                "Comment cannot exceed $MAX_COMMENT_LENGTH characters"
            } else null
        )
    }

    fun submitReview() {
        val state = _reviewState.value
        val appointment = state.appointment

        if (appointment == null) {
            _reviewState.value = state.copy(error = "No appointment data available")
            return
        }

        if (!state.isRatingValid) {
            _reviewState.value = state.copy(error = "Please select a rating between 1 and 5")
            return
        }

        if (!state.isCommentValid) {
            _reviewState.value = state.copy(error = state.commentError ?: "Invalid comment")
            return
        }

        viewModelScope.launch {
            _reviewState.value = state.copy(
                isSubmitting = true,
                error = null
            )

            try {
                val result = submitReviewUseCase(
                    appointmentId = appointment.id,
                    providerId = appointment.providerId,
                    rating = state.rating,
                    comment = state.comment.trim().takeIf { it.isNotEmpty() }
                )

                result.fold(
                    onSuccess = {
                        _reviewState.value = _reviewState.value.copy(
                            isSubmitting = false,
                            isSubmitted = true,
                            shouldNavigateBack = true
                        )
                    },
                    onFailure = { exception ->
                        _reviewState.value = _reviewState.value.copy(
                            isSubmitting = false,
                            error = exception.message ?: "Failed to submit review"
                        )
                    }
                )
            } catch (e: Exception) {
                _reviewState.value = _reviewState.value.copy(
                    isSubmitting = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun onNavigatedBack() {
        _reviewState.value = _reviewState.value.copy(shouldNavigateBack = false)
    }

    fun clearError() {
        _reviewState.value = _reviewState.value.copy(error = null)
    }

    companion object {
        private const val MAX_COMMENT_LENGTH = 1000
    }
}

data class ReviewState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false,
    val appointment: Appointment? = null,
    val rating: Int = 0,
    val comment: String = "",
    val isRatingValid: Boolean = false,
    val isCommentValid: Boolean = true,
    val commentError: String? = null,
    val canSubmitReview: Boolean = false,
    val shouldNavigateBack: Boolean = false,
    val error: String? = null
)