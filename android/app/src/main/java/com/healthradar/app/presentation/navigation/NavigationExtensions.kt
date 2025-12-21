package com.healthradar.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController

/**
 * Extension functions for type-safe navigation
 */

/**
 * Navigate to a screen with type safety
 */
fun NavController.navigateToScreen(screen: Screen) {
    navigate(screen.route)
}

/**
 * Navigate to a screen with single top behavior
 */
fun NavController.navigateToScreenSingleTop(screen: Screen) {
    navigate(screen.route) {
        launchSingleTop = true
    }
}

/**
 * Navigate to a screen and clear back stack
 */
fun NavController.navigateToScreenAndClearBackStack(screen: Screen) {
    navigate(screen.route) {
        popUpTo(0) { inclusive = true }
    }
}

/**
 * Navigate to a screen and pop up to a specific destination
 */
fun NavController.navigateToScreenAndPopUpTo(screen: Screen, popUpToScreen: Screen, inclusive: Boolean = false) {
    navigate(screen.route) {
        popUpTo(popUpToScreen.route) { this.inclusive = inclusive }
    }
}

/**
 * Navigate to bottom navigation item with proper back stack management
 */
fun NavController.navigateToBottomNavItem(item: BottomNavItem) {
    navigate(item.screen.route) {
        // Pop up to the start destination of the graph to
        // avoid building up a large stack of destinations
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        // Avoid multiple copies of the same destination when
        // reselecting the same item
        launchSingleTop = true
        // Restore state when reselecting a previously selected item
        restoreState = true
    }
}

/**
 * Check if current destination is a specific screen
 */
fun NavController.isCurrentDestination(screen: Screen): Boolean {
    return currentDestination?.route == screen.route
}

/**
 * Check if current destination is in bottom navigation
 */
fun NavController.isInBottomNavigation(): Boolean {
    val currentRoute = currentDestination?.route
    return BottomNavItem.values().any { it.screen.route == currentRoute }
}

/**
 * Get current screen from navigation controller
 */
fun NavController.getCurrentScreen(): Screen? {
    val currentRoute = currentDestination?.route ?: return null
    return when {
        currentRoute == Screen.Splash.route -> Screen.Splash
        currentRoute == Screen.Login.route -> Screen.Login
        currentRoute == Screen.Register.route -> Screen.Register
        currentRoute.startsWith("otp_verification") -> Screen.OTPVerification
        currentRoute == Screen.Home.route -> Screen.Home
        currentRoute == Screen.Search.route -> Screen.Search
        currentRoute == Screen.Appointments.route -> Screen.Appointments
        currentRoute == Screen.MedicalRecords.route -> Screen.MedicalRecords
        currentRoute == Screen.Profile.route -> Screen.Profile
        currentRoute.startsWith("provider_profile") -> Screen.ProviderProfile
        currentRoute.startsWith("booking") -> Screen.Booking
        currentRoute.startsWith("appointment_detail") -> Screen.AppointmentDetail
        currentRoute.startsWith("video_call") -> Screen.VideoCall
        currentRoute.startsWith("chat") -> Screen.Chat
        currentRoute.startsWith("payment") -> Screen.Payment
        currentRoute.startsWith("document_viewer") -> Screen.DocumentViewer
        currentRoute.startsWith("write_review") -> Screen.WriteReview
        currentRoute == Screen.Articles.route -> Screen.Articles
        currentRoute.startsWith("article_detail") -> Screen.ArticleDetail
        currentRoute == Screen.ComingSoon.route -> Screen.ComingSoon
        currentRoute == Screen.EditProfile.route -> Screen.EditProfile
        currentRoute == Screen.Notifications.route -> Screen.Notifications
        currentRoute.startsWith("refund_request") -> Screen.RefundRequest
        currentRoute == Screen.RefundHistory.route -> Screen.RefundHistory
        currentRoute == Screen.Settings.route -> Screen.Settings
        currentRoute == Screen.LanguageSettings.route -> Screen.LanguageSettings
        else -> null
    }
}

/**
 * Navigate back with result
 */
fun NavController.navigateBackWithResult(key: String, result: Any) {
    previousBackStackEntry?.savedStateHandle?.set(key, result)
    popBackStack()
}

/**
 * Get result from previous screen
 */
@Composable
fun NavController.getNavigationResult(key: String): Any? {
    return currentBackStackEntry?.savedStateHandle?.get<Any>(key)
}

/**
 * Clear navigation result
 */
fun NavController.clearNavigationResult(key: String) {
    currentBackStackEntry?.savedStateHandle?.remove<Any>(key)
}

/**
 * Navigate to login and clear all back stack
 */
fun NavController.navigateToLoginAndClearAll() {
    navigate(Screen.Login.route) {
        popUpTo(0) { inclusive = true }
    }
}

/**
 * Navigate to home and clear authentication stack
 */
fun NavController.navigateToHomeFromAuth() {
    navigate(Screen.Home.route) {
        popUpTo(Screen.Login.route) { inclusive = true }
    }
}

/**
 * Handle back press for specific screens
 */
fun NavController.handleBackPress(): Boolean {
    return when (getCurrentScreen()) {
        Screen.Home -> {
            // Don't handle back press on home, let system handle it (exit app)
            false
        }
        Screen.Login -> {
            // Don't handle back press on login, let system handle it (exit app)
            false
        }
        else -> {
            // Handle back press normally
            popBackStack()
            true
        }
    }
}

/**
 * Check if we can navigate back
 */
fun NavController.canNavigateBack(): Boolean {
    return previousBackStackEntry != null
}

/**
 * Navigate to provider profile with animation
 */
fun NavController.navigateToProviderProfile(providerId: String) {
    navigate(Screen.ProviderProfile.createRoute(providerId)) {
        launchSingleTop = true
    }
}

/**
 * Navigate to appointment detail with animation
 */
fun NavController.navigateToAppointmentDetail(appointmentId: String) {
    navigate(Screen.AppointmentDetail.createRoute(appointmentId)) {
        launchSingleTop = true
    }
}

/**
 * Navigate to chat with animation
 */
fun NavController.navigateToChat(appointmentId: String) {
    navigate(Screen.Chat.createRoute(appointmentId)) {
        launchSingleTop = true
    }
}

/**
 * Navigate to video call
 */
fun NavController.navigateToVideoCall(appointmentId: String) {
    navigate(Screen.VideoCall.createRoute(appointmentId)) {
        launchSingleTop = true
    }
}

/**
 * Navigate to payment screen
 */
fun NavController.navigateToPayment(appointmentId: String) {
    navigate(Screen.Payment.createRoute(appointmentId)) {
        launchSingleTop = true
    }
}

/**
 * Navigate to booking screen
 */
fun NavController.navigateToBooking(providerId: String) {
    navigate(Screen.Booking.createRoute(providerId)) {
        launchSingleTop = true
    }
}

/**
 * Navigate to article detail
 */
fun NavController.navigateToArticleDetail(articleId: String) {
    navigate(Screen.ArticleDetail.createRoute(articleId)) {
        launchSingleTop = true
    }
}

/**
 * Navigate to document viewer
 */
fun NavController.navigateToDocumentViewer(documentId: String) {
    navigate(Screen.DocumentViewer.createRoute(documentId)) {
        launchSingleTop = true
    }
}

/**
 * Navigate to write review
 */
fun NavController.navigateToWriteReview(appointmentId: String) {
    navigate(Screen.WriteReview.createRoute(appointmentId)) {
        launchSingleTop = true
    }
}

/**
 * Navigate to refund request
 */
fun NavController.navigateToRefundRequest(appointmentId: String) {
    navigate(Screen.RefundRequest.createRoute(appointmentId)) {
        launchSingleTop = true
    }
}

/**
 * Navigate to OTP verification
 */
fun NavController.navigateToOTPVerification(phone: String) {
    navigate(Screen.OTPVerification.createRoute(phone)) {
        launchSingleTop = true
    }
}