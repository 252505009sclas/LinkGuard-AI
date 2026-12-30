package com.example.linkguard.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.presentation.screens.analysis.AiLinkAnalysisScreen
import com.example.linkguard.presentation.screens.analysis.LinkAnalysisViewModel
import com.example.linkguard.presentation.screens.applications.ProtectedApplicationsManagementScreen
import com.example.linkguard.presentation.screens.auth.AuthViewModel
import com.example.linkguard.presentation.screens.auth.CreateAccountScreen
import com.example.linkguard.presentation.screens.auth.LoginScreen
import com.example.linkguard.presentation.screens.dashboard.ProtectionDashboardScreen
import com.example.linkguard.presentation.screens.dashboard.SecurityDashboardViewModel
import com.example.linkguard.presentation.screens.detection.FacebookDetectionScreen
import com.example.linkguard.presentation.screens.detection.InstagramDetectionScreen
import com.example.linkguard.presentation.screens.detection.LinkedInDetectionScreen
import com.example.linkguard.presentation.screens.detection.SmsDetectionScreen
import com.example.linkguard.presentation.screens.detection.WhatsAppDetectionScreen
import com.example.linkguard.presentation.screens.detection.XDetectionScreen
import com.example.linkguard.presentation.screens.history.NotificationHistoryScreen
import com.example.linkguard.presentation.screens.howitworks.HowItWorksScreen
import com.example.linkguard.presentation.screens.insights.AiProtectionInsightsScreen
import com.example.linkguard.presentation.screens.live.LiveMonitorScreen
import com.example.linkguard.presentation.screens.onboarding.Frame03Screen
import com.example.linkguard.presentation.screens.onboarding.GetStartedScreen
import com.example.linkguard.presentation.screens.profile.ProfileAndSettingsScreen
import com.example.linkguard.presentation.screens.protection.NotificationAccessScreen
import com.example.linkguard.presentation.screens.protection.ProtectedAppsSelectionScreen
import com.example.linkguard.presentation.screens.protection.ProtectionSetupScreen
import com.example.linkguard.presentation.screens.protection.ProtectionSetupViewModel
import com.example.linkguard.presentation.screens.protection.SetupCompleteScreen
import com.example.linkguard.presentation.screens.recovery.PasswordRecoveryScreen
import com.example.linkguard.presentation.screens.reports.ThreatReportsScreen
import com.example.linkguard.presentation.screens.results.DangerousLinkResultScreen
import com.example.linkguard.presentation.screens.results.InstantWarningPopupScreen
import com.example.linkguard.presentation.screens.results.SafeLinkResultScreen
import com.example.linkguard.presentation.screens.results.SuspiciousLinkResultScreen
import com.example.linkguard.presentation.screens.splash.SplashScreen
import com.example.linkguard.presentation.screens.success.FinalProtectionSuccessScreen
import com.example.linkguard.utils.UrlUtils

@Composable
fun LinkGuardNavGraph(
    pendingWarningScanId: Long? = null,
    onWarningScanHandled: () -> Unit = {},
    navController: NavHostController = rememberNavController()
) {
    // Share core ViewModels across the NavHost session for instant reactive updates
    val dashboardViewModel: SecurityDashboardViewModel = hiltViewModel()
    val setupViewModel: ProtectionSetupViewModel = hiltViewModel()
    val authViewModel: AuthViewModel = hiltViewModel()

    LaunchedEffect(pendingWarningScanId) {
        if (pendingWarningScanId != null && pendingWarningScanId > 0L) {
            navController.navigate(ScreenRoutes.warningPopupRoute(pendingWarningScanId)) {
                launchSingleTop = true
            }
            onWarningScanHandled()
        }
    }

    val navigateToResult: (ScanRecord) -> Unit = { scan ->
        val route = when (scan.riskLevel) {
            RiskLevel.SAFE -> ScreenRoutes.resultSafeRoute(scan.id)
            RiskLevel.SUSPICIOUS -> ScreenRoutes.resultSuspiciousRoute(scan.id)
            RiskLevel.DANGEROUS -> ScreenRoutes.resultDangerousRoute(scan.id)
        }
        navController.navigate(route) { launchSingleTop = true }
    }

    val navigateBottomTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(ScreenRoutes.DASHBOARD) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = ScreenRoutes.SPLASH,
        enterTransition = {
            fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 10 }
        },
        exitTransition = {
            fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 10 }
        },
        popEnterTransition = {
            fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 10 }
        },
        popExitTransition = {
            fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 10 }
        }
    ) {
        // 01. Splash Screen
        composable(ScreenRoutes.SPLASH) {
            SplashScreen(
                onLaunch = {
                    navController.navigate(ScreenRoutes.GET_STARTED) {
                        popUpTo(ScreenRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // 02. Get Started Screen
        composable(ScreenRoutes.GET_STARTED) {
            GetStartedScreen(
                onGetStarted = { navController.navigate(ScreenRoutes.FRAME_03) },
                onLogin = { navController.navigate(ScreenRoutes.LOGIN) }
            )
        }

        // 03. Original Figma Frame 03
        composable(ScreenRoutes.FRAME_03) {
            Frame03Screen(
                onContinue = { navController.navigate(ScreenRoutes.HOW_IT_WORKS) },
                onSkipToAuth = { navController.navigate(ScreenRoutes.REGISTER) },
                onBack = { navController.popBackStack() }
            )
        }

        // 04. How It Works Screen
        composable(ScreenRoutes.HOW_IT_WORKS) {
            HowItWorksScreen(
                onCreateAccount = { navController.navigate(ScreenRoutes.REGISTER) },
                onLogin = { navController.navigate(ScreenRoutes.LOGIN) },
                onBack = { navController.popBackStack() }
            )
        }

        // 05. Create Account Screen
        composable(ScreenRoutes.REGISTER) {
            CreateAccountScreen(
                viewModel = authViewModel,
                onAccountCreated = {
                    navController.navigate(ScreenRoutes.PROTECTION_SETUP) {
                        popUpTo(ScreenRoutes.GET_STARTED) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.navigate(ScreenRoutes.LOGIN) },
                onBack = { navController.popBackStack() }
            )
        }

        // 06. Login Screen
        composable(ScreenRoutes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(ScreenRoutes.DASHBOARD) {
                        popUpTo(ScreenRoutes.GET_STARTED) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(ScreenRoutes.REGISTER) },
                onForgotPassword = { navController.navigate(ScreenRoutes.PASSWORD_RECOVERY) },
                onBack = { navController.popBackStack() }
            )
        }

        // 07. Password Recovery Screen
        composable(ScreenRoutes.PASSWORD_RECOVERY) {
            PasswordRecoveryScreen(
                viewModel = authViewModel,
                onReturnToLogin = { navController.popBackStack(ScreenRoutes.LOGIN, false) },
                onBack = { navController.popBackStack() }
            )
        }

        // 08. Protection Setup Screen
        composable(ScreenRoutes.PROTECTION_SETUP) {
            ProtectionSetupScreen(
                viewModel = setupViewModel,
                onContinue = { navController.navigate(ScreenRoutes.PROTECTED_APPS_SELECTION) },
                onBack = { navController.popBackStack() }
            )
        }

        // 09. Protected Apps Selection Screen
        composable(ScreenRoutes.PROTECTED_APPS_SELECTION) {
            ProtectedAppsSelectionScreen(
                viewModel = setupViewModel,
                onContinue = { navController.navigate(ScreenRoutes.NOTIFICATION_ACCESS) },
                onBack = { navController.popBackStack() }
            )
        }

        // 10. Notification Access Screen
        composable(ScreenRoutes.NOTIFICATION_ACCESS) {
            NotificationAccessScreen(
                viewModel = setupViewModel,
                onContinue = { navController.navigate(ScreenRoutes.SETUP_COMPLETE) },
                onBack = { navController.popBackStack() }
            )
        }

        // 11. Setup Complete Screen
        composable(ScreenRoutes.SETUP_COMPLETE) {
            SetupCompleteScreen(
                viewModel = setupViewModel,
                onOpenDashboard = {
                    navController.navigate(ScreenRoutes.DASHBOARD) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onOpenNotificationAccess = { navController.navigate(ScreenRoutes.NOTIFICATION_ACCESS) }
            )
        }

        // 12. Protection Dashboard
        composable(ScreenRoutes.DASHBOARD) {
            ProtectionDashboardScreen(
                viewModel = dashboardViewModel,
                onNavigateBottom = navigateBottomTab,
                onOpenLiveMonitor = { navigateBottomTab(ScreenRoutes.LIVE_MONITOR) },
                onAnalyzeUrl = { url ->
                    navController.navigate(ScreenRoutes.aiAnalysisRoute(url = url))
                },
                onOpenScan = navigateToResult,
                onOpenAppDetection = { appType ->
                    navController.navigate(ScreenRoutes.detectionRouteForApp(appType.id))
                },
                onOpenInsights = { navController.navigate(ScreenRoutes.AI_INSIGHTS) },
                onOpenAppsManagement = { navController.navigate(ScreenRoutes.APPLICATIONS_MANAGEMENT) },
                onOpenNotificationAccess = { navController.navigate(ScreenRoutes.NOTIFICATION_ACCESS) },
                onOpenFinalSuccess = { navController.navigate(ScreenRoutes.FINAL_SUCCESS) }
            )
        }

        // 13. Live Monitor Screen
        composable(ScreenRoutes.LIVE_MONITOR) {
            LiveMonitorScreen(
                viewModel = dashboardViewModel,
                onNavigateBottom = navigateBottomTab,
                onOpenScan = navigateToResult,
                onOpenNotificationAccess = { navController.navigate(ScreenRoutes.NOTIFICATION_ACCESS) },
                onBack = { navController.popBackStack() }
            )
        }

        // 14. WhatsApp Detection Screen
        composable(ScreenRoutes.DETECTION_WHATSAPP) {
            WhatsAppDetectionScreen(
                viewModel = dashboardViewModel,
                onAnalyzeUrl = { url, appId ->
                    navController.navigate(ScreenRoutes.aiAnalysisRoute(url = url, appId = appId))
                },
                onOpenScan = navigateToResult,
                onBack = { navController.popBackStack() }
            )
        }

        // 15. Instagram Detection Screen
        composable(ScreenRoutes.DETECTION_INSTAGRAM) {
            InstagramDetectionScreen(
                viewModel = dashboardViewModel,
                onAnalyzeUrl = { url, appId ->
                    navController.navigate(ScreenRoutes.aiAnalysisRoute(url = url, appId = appId))
                },
                onOpenScan = navigateToResult,
                onBack = { navController.popBackStack() }
            )
        }

        // 16. Facebook Detection Screen
        composable(ScreenRoutes.DETECTION_FACEBOOK) {
            FacebookDetectionScreen(
                viewModel = dashboardViewModel,
                onAnalyzeUrl = { url, appId ->
                    navController.navigate(ScreenRoutes.aiAnalysisRoute(url = url, appId = appId))
                },
                onOpenScan = navigateToResult,
                onBack = { navController.popBackStack() }
            )
        }

        // 17. X (Twitter) Detection Screen
        composable(ScreenRoutes.DETECTION_X) {
            XDetectionScreen(
                viewModel = dashboardViewModel,
                onAnalyzeUrl = { url, appId ->
                    navController.navigate(ScreenRoutes.aiAnalysisRoute(url = url, appId = appId))
                },
                onOpenScan = navigateToResult,
                onBack = { navController.popBackStack() }
            )
        }

        // 18. LinkedIn Detection Screen
        composable(ScreenRoutes.DETECTION_LINKEDIN) {
            LinkedInDetectionScreen(
                viewModel = dashboardViewModel,
                onAnalyzeUrl = { url, appId ->
                    navController.navigate(ScreenRoutes.aiAnalysisRoute(url = url, appId = appId))
                },
                onOpenScan = navigateToResult,
                onBack = { navController.popBackStack() }
            )
        }

        // 19. SMS Detection Screen
        composable(ScreenRoutes.DETECTION_SMS) {
            SmsDetectionScreen(
                viewModel = dashboardViewModel,
                onAnalyzeUrl = { url, appId ->
                    navController.navigate(ScreenRoutes.aiAnalysisRoute(url = url, appId = appId))
                },
                onOpenScan = navigateToResult,
                onBack = { navController.popBackStack() }
            )
        }

        // 20. AI Link Analysis Screen
        composable(
            route = ScreenRoutes.AI_ANALYSIS,
            arguments = listOf(
                navArgument("url") { type = NavType.StringType; defaultValue = "" },
                navArgument("appId") { type = NavType.StringType; defaultValue = "whatsapp" },
                navArgument("scanId") { type = NavType.LongType; defaultValue = -1L }
            )
        ) { backStackEntry ->
            val analysisViewModel: LinkAnalysisViewModel = hiltViewModel()
            val url = UrlUtils.decodeFromRoute(backStackEntry.arguments?.getString("url").orEmpty())
            val appId = backStackEntry.arguments?.getString("appId") ?: "whatsapp"
            val scanId = backStackEntry.arguments?.getLong("scanId") ?: -1L
            AiLinkAnalysisScreen(
                viewModel = analysisViewModel,
                initialUrl = url,
                initialAppId = appId,
                initialScanId = scanId,
                onOpenResult = navigateToResult,
                onBack = { navController.popBackStack() }
            )
        }

        // 21. Safe Link Result Screen
        composable(
            route = ScreenRoutes.RESULT_SAFE,
            arguments = listOf(navArgument("scanId") { type = NavType.LongType })
        ) { backStackEntry ->
            val analysisViewModel: LinkAnalysisViewModel = hiltViewModel()
            val scanId = backStackEntry.arguments?.getLong("scanId") ?: -1L
            SafeLinkResultScreen(
                scanId = scanId,
                viewModel = analysisViewModel,
                onBackToDashboard = { navigateBottomTab(ScreenRoutes.DASHBOARD) },
                onOpenFinalSuccess = { navController.navigate(ScreenRoutes.FINAL_SUCCESS) },
                onBack = { navController.popBackStack() }
            )
        }

        // 22. Suspicious Link Result Screen
        composable(
            route = ScreenRoutes.RESULT_SUSPICIOUS,
            arguments = listOf(navArgument("scanId") { type = NavType.LongType })
        ) { backStackEntry ->
            val analysisViewModel: LinkAnalysisViewModel = hiltViewModel()
            val scanId = backStackEntry.arguments?.getLong("scanId") ?: -1L
            SuspiciousLinkResultScreen(
                scanId = scanId,
                viewModel = analysisViewModel,
                onOpenWarningPopup = { id ->
                    navController.navigate(ScreenRoutes.warningPopupRoute(id))
                },
                onBackToDashboard = { navigateBottomTab(ScreenRoutes.DASHBOARD) },
                onBack = { navController.popBackStack() }
            )
        }

        // 23. Dangerous Link Result Screen
        composable(
            route = ScreenRoutes.RESULT_DANGEROUS,
            arguments = listOf(navArgument("scanId") { type = NavType.LongType })
        ) { backStackEntry ->
            val analysisViewModel: LinkAnalysisViewModel = hiltViewModel()
            val scanId = backStackEntry.arguments?.getLong("scanId") ?: -1L
            DangerousLinkResultScreen(
                scanId = scanId,
                viewModel = analysisViewModel,
                onOpenWarningPopup = { id ->
                    navController.navigate(ScreenRoutes.warningPopupRoute(id))
                },
                onDeleted = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        // 24. Instant Warning Popup
        composable(
            route = ScreenRoutes.WARNING_POPUP,
            arguments = listOf(navArgument("scanId") { type = NavType.LongType })
        ) { backStackEntry ->
            val analysisViewModel: LinkAnalysisViewModel = hiltViewModel()
            val scanId = backStackEntry.arguments?.getLong("scanId") ?: -1L
            InstantWarningPopupScreen(
                scanId = scanId,
                viewModel = analysisViewModel,
                onInspectAnalysis = { id ->
                    navController.navigate(ScreenRoutes.aiAnalysisRoute(scanId = id))
                },
                onDismissed = { navController.popBackStack() }
            )
        }

        // 25. Notification History Screen
        composable(ScreenRoutes.HISTORY) {
            NotificationHistoryScreen(
                viewModel = dashboardViewModel,
                onNavigateBottom = navigateBottomTab,
                onOpenScan = navigateToResult,
                onBack = { navController.popBackStack() }
            )
        }

        // 26. Threat Reports Screen
        composable(ScreenRoutes.THREAT_REPORTS) {
            ThreatReportsScreen(
                viewModel = dashboardViewModel,
                onNavigateBottom = navigateBottomTab,
                onOpenScan = navigateToResult,
                onBack = { navController.popBackStack() }
            )
        }

        // 27. AI Protection Insights Screen
        composable(ScreenRoutes.AI_INSIGHTS) {
            AiProtectionInsightsScreen(
                viewModel = dashboardViewModel,
                onOpenNotificationAccess = { navController.navigate(ScreenRoutes.NOTIFICATION_ACCESS) },
                onOpenAppsManagement = { navController.navigate(ScreenRoutes.APPLICATIONS_MANAGEMENT) },
                onOpenHistory = { navigateBottomTab(ScreenRoutes.HISTORY) },
                onOpenAppDetection = { appId ->
                    navController.navigate(ScreenRoutes.detectionRouteForApp(appId))
                },
                onOpenProfile = { navigateBottomTab(ScreenRoutes.PROFILE_SETTINGS) },
                onBack = { navController.popBackStack() }
            )
        }

        // 28. Protected Applications Management Screen
        composable(ScreenRoutes.APPLICATIONS_MANAGEMENT) {
            ProtectedApplicationsManagementScreen(
                viewModel = dashboardViewModel,
                onOpenAppDetection = { appType ->
                    navController.navigate(ScreenRoutes.detectionRouteForApp(appType.id))
                },
                onOpenNotificationAccess = { navController.navigate(ScreenRoutes.NOTIFICATION_ACCESS) },
                onBack = { navController.popBackStack() }
            )
        }

        // 29. Profile and Settings Screen
        composable(ScreenRoutes.PROFILE_SETTINGS) {
            ProfileAndSettingsScreen(
                viewModel = dashboardViewModel,
                onNavigateBottom = navigateBottomTab,
                onOpenAppsManagement = { navController.navigate(ScreenRoutes.APPLICATIONS_MANAGEMENT) },
                onOpenNotificationAccess = { navController.navigate(ScreenRoutes.NOTIFICATION_ACCESS) },
                onOpenInsights = { navController.navigate(ScreenRoutes.AI_INSIGHTS) },
                onOpenFinalSuccess = { navController.navigate(ScreenRoutes.FINAL_SUCCESS) },
                onSignedOut = {
                    navController.navigate(ScreenRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 30. Final Protection Success Screen
        composable(ScreenRoutes.FINAL_SUCCESS) {
            FinalProtectionSuccessScreen(
                viewModel = dashboardViewModel,
                onReturnToDashboard = { navigateBottomTab(ScreenRoutes.DASHBOARD) },
                onOpenReports = { navigateBottomTab(ScreenRoutes.THREAT_REPORTS) },
                onOpenNotificationAccess = { navController.navigate(ScreenRoutes.NOTIFICATION_ACCESS) }
            )
        }
    }
}
