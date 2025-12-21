package com.healthradar.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Sealed class representing all screens in the app with their routes and arguments
 */
sealed class Screen(val route: String) {
    // Authentication Screens
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object OTPVerification : Screen("otp_verification/{phone}") {
        fun createRoute(phone: String) = "otp_verification/$phone"
    }

    // Main Screens (Bottom Navigation)
    object Home : Screen("home")
    object Search : Screen("search")
    object Appointments : Screen("appointments")
    object MedicalRecords : Screen("medical_records")
    object Profile : Screen("profile")

    // Provider Screens
    object ProviderProfile : Screen("provider_profile/{providerId}") {
        fun createRoute(providerId: String) = "provider_profile/$providerId"
    }
    object Booking : Screen("booking/{providerId}") {
        fun createRoute(providerId: String) = "booking/$providerId"
    }

    // Appointment Screens
    object AppointmentDetail : Screen("appointment_detail/{appointmentId}") {
        fun createRoute(appointmentId: String) = "appointment_detail/$appointmentId"
    }
    object VideoCall : Screen("video_call/{appointmentId}") {
        fun createRoute(appointmentId: String) = "video_call/$appointmentId"
    }
    object Chat : Screen("chat/{appointmentId}") {
        fun createRoute(appointmentId: String) = "chat/$appointmentId"
    }

    // Payment Screens
    object Payment : Screen("payment/{appointmentId}") {
        fun createRoute(appointmentId: String) = "payment/$appointmentId"
    }

    // Medical Records Screens
    object DocumentViewer : Screen("document_viewer/{documentId}") {
        fun createRoute(documentId: String) = "document_viewer/$documentId"
    }

    // Review Screens
    object WriteReview : Screen("write_review/{appointmentId}") {
        fun createRoute(appointmentId: String) = "write_review/$appointmentId"
    }

    // Articles Screens
    object Articles : Screen("articles")
    object ArticleDetail : Screen("article_detail/{articleId}") {
        fun createRoute(articleId: String) = "article_detail/$articleId"
    }

    // Coming Soon Screens
    object ComingSoon : Screen("coming_soon")

    // Profile Management Screens
    object EditProfile : Screen("edit_profile")

    // Notifications Screen
    object Notifications : Screen("notifications")

    // Refund Screens
    object RefundRequest : Screen("refund_request/{appointmentId}") {
        fun createRoute(appointmentId: String) = "refund_request/$appointmentId"
    }
    object RefundHistory : Screen("refund_history")

    // Settings Screens
    object Settings : Screen("settings")
    object LanguageSettings : Screen("language_settings")
}

/**
 * Bottom navigation items
 */
enum class BottomNavItem(
    val screen: Screen,
    val title: String,
    val icon: ImageVector
) {
    HOME(Screen.Home, "Home", Icons.Default.Home),
    SEARCH(Screen.Search, "Search", Icons.Default.Search),
    APPOINTMENTS(Screen.Appointments, "Appointments", Icons.Default.DateRange),
    RECORDS(Screen.MedicalRecords, "Records", Icons.Default.Folder),
    PROFILE(Screen.Profile, "Profile", Icons.Default.Person)
}