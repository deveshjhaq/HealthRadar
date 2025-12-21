package com.healthradar.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.healthradar.app.presentation.screens.*

/**
 * Main navigation component for the HealthRadar app
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthRadarNavigation(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Splash.route
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Determine if we should show bottom navigation
    val showBottomNav = when (currentDestination?.route) {
        Screen.Home.route,
        Screen.Search.route,
        Screen.Appointments.route,
        Screen.MedicalRecords.route,
        Screen.Profile.route -> true
        else -> false
    }

    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                NavigationBar {
                    BottomNavItem.values().forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    // Pop up to the start destination of the graph to
                                    // avoid building up a large stack of destinations
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    // Avoid multiple copies of the same destination when
                                    // reselecting the same item
                                    launchSingleTop = true
                                    // Restore state when reselecting a previously selected item
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Authentication Flow
            composable(Screen.Splash.route) {
                SplashScreen(
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    },
                    onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    },
                    viewModel = hiltViewModel()
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    },
                    onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    viewModel = hiltViewModel()
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    onNavigateToOTP = { phone ->
                        navController.navigate(Screen.OTPVerification.createRoute(phone))
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    viewModel = hiltViewModel()
                )
            }

            composable(
                route = Screen.OTPVerification.route,
                arguments = listOf(
                    androidx.navigation.navArgument("phone") {
                        type = androidx.navigation.NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val phone = backStackEntry.arguments?.getString("phone") ?: ""
                OTPVerificationScreen(
                    phone = phone,
                    onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    viewModel = hiltViewModel()
                )
            }

            // Main Screens
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToSearch = {
                        navController.navigate(Screen.Search.route)
                    },
                    onNavigateToAppointments = {
                        navController.navigate(Screen.Appointments.route)
                    },
                    onNavigateToArticles = {
                        navController.navigate(Screen.Articles.route)
                    },
                    onNavigateToNotifications = {
                        navController.navigate(Screen.Notifications.route)
                    },
                    onNavigateToAppointmentDetail = { appointmentId ->
                        navController.navigate(Screen.AppointmentDetail.createRoute(appointmentId))
                    },
                    onNavigateToArticleDetail = { articleId ->
                        navController.navigate(Screen.ArticleDetail.createRoute(articleId))
                    }
                )
            }

            composable(Screen.Search.route) {
                SearchScreen(
                    onNavigateToProviderProfile = { providerId ->
                        navController.navigate(Screen.ProviderProfile.createRoute(providerId))
                    },
                    viewModel = hiltViewModel()
                )
            }

            composable(Screen.Appointments.route) {
                AppointmentsScreen(
                    onNavigateToAppointmentDetail = { appointmentId ->
                        navController.navigate(Screen.AppointmentDetail.createRoute(appointmentId))
                    },
                    viewModel = hiltViewModel()
                )
            }

            composable(Screen.MedicalRecords.route) {
                MedicalRecordsScreen(
                    onNavigateToDocumentViewer = { documentId ->
                        navController.navigate(Screen.DocumentViewer.createRoute(documentId))
                    },
                    viewModel = hiltViewModel()
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    onNavigateToEditProfile = {
                        navController.navigate(Screen.EditProfile.route)
                    },
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    viewModel = hiltViewModel()
                )
            }

            // Provider Screens
            composable(
                route = Screen.ProviderProfile.route,
                arguments = listOf(
                    androidx.navigation.navArgument("providerId") {
                        type = androidx.navigation.NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val providerId = backStackEntry.arguments?.getString("providerId") ?: ""
                ProviderProfileScreen(
                    providerId = providerId,
                    onNavigateToBooking = { pId ->
                        navController.navigate(Screen.Booking.createRoute(pId))
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    viewModel = hiltViewModel()
                )
            }

            composable(
                route = Screen.Booking.route,
                arguments = listOf(
                    androidx.navigation.navArgument("providerId") {
                        type = androidx.navigation.NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val providerId = backStackEntry.arguments?.getString("providerId") ?: ""
                BookingScreen(
                    providerId = providerId,
                    onNavigateToPayment = { appointmentId ->
                        navController.navigate(Screen.Payment.createRoute(appointmentId))
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    viewModel = hiltViewModel()
                )
            }

            // Appointment Screens
            composable(
                route = Screen.AppointmentDetail.route,
                arguments = listOf(
                    androidx.navigation.navArgument("appointmentId") {
                        type = androidx.navigation.NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val appointmentId = backStackEntry.arguments?.getString("appointmentId") ?: ""
                AppointmentDetailScreen(
                    appointmentId = appointmentId,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToVideoCall = { aId ->
                        navController.navigate(Screen.VideoCall.createRoute(aId))
                    },
                    onNavigateToReview = { aId ->
                        navController.navigate(Screen.WriteReview.createRoute(aId))
                    },
                    onNavigateToChat = { aId ->
                        navController.navigate(Screen.Chat.createRoute(aId))
                    },
                    viewModel = hiltViewModel()
                )
            }

            composable(
                route = Screen.VideoCall.route,
                arguments = listOf(
                    androidx.navigation.navArgument("appointmentId") {
                        type = androidx.navigation.NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val appointmentId = backStackEntry.arguments?.getString("appointmentId") ?: ""
                VideoCallScreen(
                    appointmentId = appointmentId,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.Chat.route,
                arguments = listOf(
                    androidx.navigation.navArgument("appointmentId") {
                        type = androidx.navigation.NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val appointmentId = backStackEntry.arguments?.getString("appointmentId") ?: ""
                ChatScreen(
                    appointmentId = appointmentId,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    viewModel = hiltViewModel()
                )
            }

            // Payment Screen
            composable(
                route = Screen.Payment.route,
                arguments = listOf(
                    androidx.navigation.navArgument("appointmentId") {
                        type = androidx.navigation.NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val appointmentId = backStackEntry.arguments?.getString("appointmentId") ?: ""
                PaymentScreen(
                    appointmentId = appointmentId,
                    onPaymentSuccess = {
                        navController.navigate(Screen.Appointments.route) {
                            popUpTo(Screen.Home.route)
                        }
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    viewModel = hiltViewModel()
                )
            }

            // Medical Records Screens
            composable(
                route = Screen.DocumentViewer.route,
                arguments = listOf(
                    androidx.navigation.navArgument("documentId") {
                        type = androidx.navigation.NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val documentId = backStackEntry.arguments?.getString("documentId") ?: ""
                DocumentViewerScreen(
                    documentId = documentId,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // Review Screen
            composable(
                route = Screen.WriteReview.route,
                arguments = listOf(
                    androidx.navigation.navArgument("appointmentId") {
                        type = androidx.navigation.NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val appointmentId = backStackEntry.arguments?.getString("appointmentId") ?: ""
                WriteReviewScreen(
                    appointmentId = appointmentId,
                    onReviewSubmitted = {
                        navController.popBackStack()
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // Articles Screens
            composable(Screen.Articles.route) {
                ArticlesScreen(
                    onNavigateToArticleDetail = { articleId ->
                        navController.navigate(Screen.ArticleDetail.createRoute(articleId))
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    viewModel = hiltViewModel()
                )
            }

            composable(
                route = Screen.ArticleDetail.route,
                arguments = listOf(
                    androidx.navigation.navArgument("articleId") {
                        type = androidx.navigation.NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val articleId = backStackEntry.arguments?.getString("articleId") ?: ""
                ArticleDetailScreen(
                    articleId = articleId,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // Coming Soon Screen
            composable(Screen.ComingSoon.route) {
                ComingSoonScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // Profile Management Screens
            composable(Screen.EditProfile.route) {
                EditProfileScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    viewModel = hiltViewModel()
                )
            }

            // Notifications Screen
            composable(Screen.Notifications.route) {
                NotificationsScreen(
                    onNotificationClick = { notificationType, referenceId ->
                        when (notificationType) {
                            "appointment" -> navController.navigate(Screen.AppointmentDetail.createRoute(referenceId))
                            "chat" -> navController.navigate(Screen.Chat.createRoute(referenceId))
                            "article" -> navController.navigate(Screen.ArticleDetail.createRoute(referenceId))
                        }
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    viewModel = hiltViewModel()
                )
            }

            // Refund Screens
            composable(
                route = Screen.RefundRequest.route,
                arguments = listOf(
                    androidx.navigation.navArgument("appointmentId") {
                        type = androidx.navigation.NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val appointmentId = backStackEntry.arguments?.getString("appointmentId") ?: ""
                RefundRequestScreen(
                    appointmentId = appointmentId,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    viewModel = hiltViewModel()
                )
            }

            composable(Screen.RefundHistory.route) {
                RefundHistoryScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    viewModel = hiltViewModel()
                )
            }

            // Settings Screens
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateToLanguageSettings = {
                        navController.navigate(Screen.LanguageSettings.route)
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.LanguageSettings.route) {
                LanguageSettingsScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}