package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.PncRoutes
import com.example.data.model.ReportStatus
import com.example.security.configureAppCheck
import com.example.ui.PncViewModel
import com.example.ui.components.PncBottomNavBar
import com.example.ui.components.PncSideRail
import com.example.ui.components.QuickGuideModal
import com.example.ui.screens.AccountProfileScreen
import com.example.ui.screens.CitizenCardGoldScreen
import com.example.ui.screens.ComplaintsHistoryScreen
import com.example.ui.screens.CompleteProfileScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DigitalVaultScreen
import com.example.ui.screens.DispatchChatScreen
import com.example.ui.screens.DocVerificationScreen
import com.example.ui.screens.EmergencyDirectoryScreen
import com.example.ui.screens.FileComplaintScreen
import com.example.ui.screens.IncidentMapScreen
import com.example.ui.screens.LiveTrackingScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MyAlertsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OfflineModeScreen
import com.example.ui.screens.OfficialAlertsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PoliceStationsScreen
import com.example.ui.screens.PreventionCenterScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.ReportStep1Screen
import com.example.ui.screens.ReportStep2Screen
import com.example.ui.screens.ReportStep3Screen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SilentAlertScreen
import com.example.ui.screens.SosAlertScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.PncAlerteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure Firebase App Check first before any Firebase/AI/ViewModel access
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val viewModel: PncViewModel = viewModel()
            val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()

            PncAlerteTheme(darkTheme = darkMode) {
                PncAlerteApp(viewModel = viewModel)
            }
        }
    }
}

private val BOTTOM_NAV_ROUTES = setOf(
    PncRoutes.DASHBOARD,
    PncRoutes.MY_ALERTS,
    PncRoutes.PROFILE,
    PncRoutes.REPORT_STEP1
)

@Composable
private fun PncAlerteApp(viewModel: PncViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: PncRoutes.SPLASH

    val authUserId by viewModel.authUserId.collectAsStateWithLifecycle()
    val onboardingDone by viewModel.onboardingDone.collectAsStateWithLifecycle()
    val quickGuideSeen by viewModel.quickGuideSeen.collectAsStateWithLifecycle()
    val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()
    val offlineSaved by viewModel.offlineSaved.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val officialAlerts by viewModel.officialAlerts.collectAsStateWithLifecycle()
    val stations by viewModel.stations.collectAsStateWithLifecycle()
    val publicMapIncidents by viewModel.publicMapIncidents.collectAsStateWithLifecycle()
    val userReports by viewModel.userReports.collectAsStateWithLifecycle()
    val userComplaints by viewModel.userComplaints.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadCount.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val selectedReport by viewModel.selectedReport.collectAsStateWithLifecycle()
    val reportDraft by viewModel.reportDraft.collectAsStateWithLifecycle()
    val mapFocusDistrict by viewModel.mapFocusDistrict.collectAsStateWithLifecycle()
    val assistantConversation by viewModel.assistantConversation.collectAsStateWithLifecycle()
    val assistantUiState by viewModel.assistantUiState.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val authLoading by viewModel.authLoading.collectAsStateWithLifecycle()

    var showQuickGuide by remember { mutableStateOf(false) }

    LaunchedEffect(currentRoute, authUserId, quickGuideSeen) {
        if (currentRoute == PncRoutes.DASHBOARD && authUserId != null && !quickGuideSeen) {
            showQuickGuide = true
        }
    }

    fun navigateTop(route: String) {
        if (currentRoute == route) return
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    val showShellBar = currentRoute in BOTTOM_NAV_ROUTES && authUserId != null

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (showShellBar && isWideScreen) {
                PncSideRail(
                    currentRoute = currentRoute,
                    onNavigate = { route -> navigateTop(route) }
                )
            }

            Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = PncRoutes.SPLASH
                    ) {
                        composable(PncRoutes.SPLASH) {
                            SplashScreen(
                                onFinished = {
                                    val next = when {
                                        authUserId != null -> PncRoutes.DASHBOARD
                                        onboardingDone -> PncRoutes.LOGIN
                                        else -> PncRoutes.ONBOARDING
                                    }
                                    navController.navigate(next) {
                                        popUpTo(PncRoutes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(PncRoutes.ONBOARDING) {
                            OnboardingScreen(
                                onFinish = {
                                    viewModel.setOnboardingDone()
                                    val next = if (authUserId != null) PncRoutes.DASHBOARD else PncRoutes.LOGIN
                                    navController.navigate(next) {
                                        popUpTo(PncRoutes.ONBOARDING) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(PncRoutes.LOGIN) {
                            LoginScreen(
                                isLoading = authLoading,
                                errorMessage = authError,
                                onClearError = viewModel::clearAuthError,
                                onLogin = { phone, email, pin ->
                                    viewModel.login(phone, email, pin) {
                                        navController.navigate(PncRoutes.DASHBOARD) {
                                            popUpTo(PncRoutes.LOGIN) { inclusive = true }
                                        }
                                    }
                                },
                                onGoRegister = {
                                    viewModel.clearAuthError()
                                    navController.navigate(PncRoutes.REGISTER)
                                }
                            )
                        }

                        composable(PncRoutes.REGISTER) {
                            RegisterScreen(
                                isLoading = authLoading,
                                errorMessage = authError,
                                onClearError = viewModel::clearAuthError,
                                onRegister = { fullName, phone, email, pin ->
                                    viewModel.register(fullName, phone, email, pin) {
                                        navController.navigate(PncRoutes.DASHBOARD) {
                                            popUpTo(PncRoutes.LOGIN) { inclusive = true }
                                        }
                                    }
                                },
                                onBackToLogin = {
                                    viewModel.clearAuthError()
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(PncRoutes.DASHBOARD) {
                            val activeCount = userReports.count {
                                it.status != ReportStatus.RESOLUE && it.status != ReportStatus.CLOTUREE
                            }
                            DashboardScreen(
                                user = currentUser,
                                officialAlerts = officialAlerts,
                                unreadCount = unreadCount,
                                activeReportsCount = activeCount,
                                onNavigate = { route -> navigateTop(route) },
                                onOpenQuickGuide = { showQuickGuide = true }
                            )
                        }

                        composable(PncRoutes.SOS_ALERT) {
                            SosAlertScreen(
                                user = currentUser,
                                onFetchLocation = { ctx -> viewModel.fetchCurrentLocation(ctx) },
                                onTriggerSos = { loc, lat, lng, silentMode ->
                                    viewModel.triggerSosReport(loc, lat, lng, silentMode) {
                                        navController.navigate(PncRoutes.LIVE_TRACKING) {
                                            popUpTo(PncRoutes.SOS_ALERT) { inclusive = true }
                                        }
                                    }
                                },
                                onCancel = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.SILENT_ALERT) {
                            SilentAlertScreen(
                                user = currentUser,
                                onFetchLocation = { ctx -> viewModel.fetchCurrentLocation(ctx) },
                                onSendSilentAlert = { loc, lat, lng, atts ->
                                    viewModel.triggerSilentAlert(loc, lat, lng, atts) {
                                        navController.navigate(PncRoutes.LIVE_TRACKING) {
                                            popUpTo(PncRoutes.SILENT_ALERT) { inclusive = true }
                                        }
                                    }
                                },
                                onCall112 = { viewModel.dialNumber(context, "112") },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.REPORT_STEP1) {
                            ReportStep1Screen(
                                draft = reportDraft,
                                onUpdateDraft = viewModel::updateReportDraft,
                                onFetchLocation = { ctx -> viewModel.fetchCurrentLocation(ctx) },
                                onNext = { navController.navigate(PncRoutes.REPORT_STEP2) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.REPORT_STEP2) {
                            ReportStep2Screen(
                                draft = reportDraft,
                                onUpdateDraft = viewModel::updateReportDraft,
                                onNext = { navController.navigate(PncRoutes.REPORT_STEP3) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.REPORT_STEP3) {
                            ReportStep3Screen(
                                user = currentUser,
                                draft = reportDraft,
                                onUpdateDraft = viewModel::updateReportDraft,
                                onSubmit = {
                                    viewModel.submitReportDraft {
                                        navController.navigate(PncRoutes.LIVE_TRACKING) {
                                            popUpTo(PncRoutes.REPORT_STEP1) { inclusive = true }
                                        }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.MY_ALERTS) {
                            MyAlertsScreen(
                                reports = userReports,
                                onSelectReport = { reportId ->
                                    viewModel.selectReport(reportId)
                                    navController.navigate(PncRoutes.LIVE_TRACKING)
                                },
                                onNewReport = { navigateTop(PncRoutes.REPORT_STEP1) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.LIVE_TRACKING) {
                            LiveTrackingScreen(
                                report = selectedReport,
                                onOpenChat = { navController.navigate(PncRoutes.DISPATCH_CHAT) },
                                onCall112 = { viewModel.dialNumber(context, "112") },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.OFFICIAL_ALERTS) {
                            OfficialAlertsScreen(
                                alerts = officialAlerts,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.INCIDENT_MAP) {
                            IncidentMapScreen(
                                incidents = publicMapIncidents,
                                stations = stations,
                                focusDistrict = mapFocusDistrict,
                                onFetchLocation = { ctx -> viewModel.fetchCurrentLocation(ctx) },
                                onOpenDirections = { lat, lng, label ->
                                    viewModel.openMapDirections(context, lat, lng, label)
                                },
                                onReportAtLocation = { loc ->
                                    viewModel.updateReportDraft { it.copy(location = loc) }
                                    navController.navigate(PncRoutes.REPORT_STEP1)
                                },
                                onBack = {
                                    viewModel.setMapFocusDistrict(null)
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(PncRoutes.POLICE_STATIONS) {
                            PoliceStationsScreen(
                                stations = stations,
                                onToggleFavorite = viewModel::toggleFavoriteStation,
                                onCallStation = { phone -> viewModel.dialNumber(context, phone) },
                                onLocateOnMap = { commune ->
                                    viewModel.setMapFocusDistrict(commune)
                                    navController.navigate(PncRoutes.INCIDENT_MAP)
                                },
                                onFetchLocation = { ctx -> viewModel.fetchCurrentLocation(ctx) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.FILE_COMPLAINT) {
                            FileComplaintScreen(
                                onSubmitComplaint = { type, loc, desc, atts ->
                                    viewModel.submitComplaint(type, loc, desc, atts) {
                                        navController.navigate(PncRoutes.COMPLAINTS_HISTORY) {
                                            popUpTo(PncRoutes.FILE_COMPLAINT) { inclusive = true }
                                        }
                                    }
                                },
                                onOpenHistory = { navController.navigate(PncRoutes.COMPLAINTS_HISTORY) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.COMPLAINTS_HISTORY) {
                            ComplaintsHistoryScreen(
                                complaints = userComplaints,
                                onNewComplaint = { navController.navigate(PncRoutes.FILE_COMPLAINT) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.DOC_VERIFICATION) {
                            DocVerificationScreen(
                                onVerifyNumber = { query -> viewModel.verifyDocument(query) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.PREVENTION_CENTER) {
                            PreventionCenterScreen(
                                conversation = assistantConversation,
                                uiState = assistantUiState,
                                onAskQuestion = viewModel::askSecurityAssistant,
                                onClearError = viewModel::clearAssistantError,
                                onOpenQuickGuide = { showQuickGuide = true },
                                onOpenDirectory = { navController.navigate(PncRoutes.EMERGENCY_DIRECTORY) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.EMERGENCY_DIRECTORY) {
                            EmergencyDirectoryScreen(
                                onCallNumber = { number -> viewModel.dialNumber(context, number) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.DISPATCH_CHAT) {
                            DispatchChatScreen(
                                messages = chatMessages,
                                onSendMessage = viewModel::sendDispatchChat,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notifications = notifications,
                                onMarkRead = viewModel::markNotificationRead,
                                onMarkAllRead = viewModel::markAllNotificationsRead,
                                onOpenTarget = { route -> navigateTop(route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.PROFILE) {
                            AccountProfileScreen(
                                user = currentUser,
                                reportsCount = userReports.size,
                                complaintsCount = userComplaints.size,
                                onNavigate = { route -> navigateTop(route) },
                                onLogout = {
                                    viewModel.logout {
                                        navController.navigate(PncRoutes.LOGIN) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        composable(PncRoutes.COMPLETE_PROFILE) {
                            CompleteProfileScreen(
                                user = currentUser,
                                onSave = { updated ->
                                    viewModel.updateProfile(updated) {
                                        navController.navigate(PncRoutes.CITIZEN_CARD) {
                                            popUpTo(PncRoutes.COMPLETE_PROFILE) { inclusive = true }
                                        }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.CITIZEN_CARD) {
                            CitizenCardGoldScreen(
                                user = currentUser,
                                onCompleteProfile = { navController.navigate(PncRoutes.COMPLETE_PROFILE) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.SETTINGS) {
                            SettingsScreen(
                                user = currentUser,
                                darkMode = darkMode,
                                onToggleDarkMode = viewModel::toggleDarkMode,
                                onToggleBiometric = viewModel::updateBiometric,
                                onToggleDefaultAnonymous = viewModel::updateDefaultAnonymous,
                                onSelectLanguage = viewModel::updateLanguage,
                                onOpenQuickGuide = { showQuickGuide = true },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.DIGITAL_VAULT) {
                            DigitalVaultScreen(
                                user = currentUser,
                                complaints = userComplaints,
                                onOpenCitizenCard = { navController.navigate(PncRoutes.CITIZEN_CARD) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(PncRoutes.OFFLINE_MODE) {
                            OfflineModeScreen(
                                offlineSaved = offlineSaved,
                                onToggleOfflineSaved = viewModel::setOfflineSaved,
                                onCall112 = { viewModel.dialNumber(context, "112") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }

                if (showShellBar && !isWideScreen) {
                    PncBottomNavBar(
                        currentRoute = currentRoute,
                        onNavigate = { route -> navigateTop(route) }
                    )
                }
            }
        }
    }

    if (showQuickGuide) {
        QuickGuideModal(
            onClose = {
                showQuickGuide = false
                viewModel.markQuickGuideSeen()
            }
        )
    }
}
