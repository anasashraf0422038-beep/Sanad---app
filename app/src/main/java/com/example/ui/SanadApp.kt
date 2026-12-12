package com.example.ui

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.audio.LocalSanadSound
import com.example.ui.audio.SanadSoundPlayer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.SanadRoutes
import com.example.ui.components.PaymentCredentialsDialog
import com.example.ui.components.QuickUserFlowSheet
import com.example.ui.components.SanadBottomNavBar
import com.example.ui.components.SanadFeedbackDialog
import com.example.ui.components.SanadLogoMark
import com.example.ui.screens.DiscountCheckDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsuranceScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.PolicyDetailsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.SanadDeepTeal
import com.example.ui.theme.SanadTheme
import com.example.ui.theme.SanadTurquoiseLight

@Composable
fun SanadApp(
    viewModel: SanadViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: SanadRoutes.SPLASH

    var showFlowSheet by remember { mutableStateOf(false) }
    var lastActionWasInsuranceRedeem by remember { mutableStateOf(false) }
    var pendingPaymentAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    val context = LocalContext.current
    val soundPlayer = remember(context) { SanadSoundPlayer(context) }

    LaunchedEffect(uiState.soundEnabled) {
        soundPlayer.enabled = uiState.soundEnabled
    }

    DisposableEffect(soundPlayer) {
        onDispose { soundPlayer.release() }
    }

    val mainTabRoutes = remember {
        setOf(SanadRoutes.HOME, SanadRoutes.PAYMENT, SanadRoutes.SAVINGS, SanadRoutes.PROFILE)
    }
    val showNavigationChrome = currentRoute in mainTabRoutes

    fun navigateToRoute(route: String, popUpToStart: Boolean = false) {
        navController.navigate(route) {
            if (popUpToStart) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalSanadSound provides soundPlayer) {
        SanadTheme(darkTheme = uiState.darkThemeEnabled) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 840.dp && showNavigationChrome

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    SanadNavigationRail(
                        currentRoute = currentRoute,
                        onNavigate = { route -> navigateToRoute(route, popUpToStart = true) }
                    )
                }

                Scaffold(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (showNavigationChrome && !useRail) {
                            SanadBottomNavBar(
                                currentRoute = currentRoute,
                                onNavigate = { route -> navigateToRoute(route, popUpToStart = true) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = SanadRoutes.SPLASH
                        ) {
                            composable(SanadRoutes.SPLASH) {
                                SplashScreen(
                                    onFinished = {
                                        navController.navigate(SanadRoutes.ONBOARDING) {
                                            popUpTo(SanadRoutes.SPLASH) { inclusive = true }
                                        }
                                    },
                                    onOpenFlowNavigator = { showFlowSheet = true }
                                )
                            }

                            composable(SanadRoutes.ONBOARDING) {
                                OnboardingScreen(
                                    onGetStarted = {
                                        navController.navigate(SanadRoutes.LOGIN) {
                                            popUpTo(SanadRoutes.ONBOARDING) { inclusive = true }
                                        }
                                    },
                                    onOpenFlowNavigator = { showFlowSheet = true }
                                )
                            }

                            composable(SanadRoutes.LOGIN) {
                                LoginScreen(
                                    initialPhone = uiState.userPhone,
                                    onLoginClick = { phone, password ->
                                        if (viewModel.login(phone, password)) {
                                            navController.navigate(SanadRoutes.HOME) {
                                                popUpTo(SanadRoutes.LOGIN) { inclusive = true }
                                            }
                                        }
                                    },
                                    onForgotPasswordClick = {
                                        lastActionWasInsuranceRedeem = false
                                        viewModel.showInfoFeedback(
                                            title = "استعادة كلمة المرور",
                                            description = "تم إرسال رمز التحقق إلى الرقم ${uiState.userPhone}."
                                        )
                                    },
                                    onOpenFlowNavigator = { showFlowSheet = true }
                                )
                            }

                            composable(SanadRoutes.HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    onNavigate = { route -> navigateToRoute(route) },
                                    onNotificationsClick = {
                                        lastActionWasInsuranceRedeem = false
                                        viewModel.showInfoFeedback(
                                            title = "إشعارات سند",
                                            description = "رصيدك المتاح ${formatNumber(uiState.walletBalance)} ج.م، ولديك ${formatNumber(uiState.safetyPoints)} نقطة أمان، ووثيقة التأمين ${uiState.policy.policyNumber} نشطة."
                                        )
                                    },
                                    onOpenFlowNavigator = { showFlowSheet = true }
                                )
                            }

                            composable(SanadRoutes.PAYMENT) {
                                PaymentScreen(
                                    uiState = uiState,
                                    onSelectCategory = viewModel::selectPaymentCategory,
                                    onAmountChange = viewModel::updatePaymentAmount,
                                    onRecipientChange = viewModel::updatePaymentRecipient,
                                    onConfirmPayment = {
                                        lastActionWasInsuranceRedeem = false
                                        val amount = uiState.paymentAmountText.toIntOrNull() ?: 0
                                        if (amount <= 0 || amount > uiState.walletBalance) {
                                            viewModel.confirmPayment()
                                        } else {
                                            val isTopUp = uiState.selectedPaymentCategory == com.example.model.PaymentCategory.TOP_UP
                                            val recipient = uiState.paymentRecipientText.ifBlank { "المستفيد" }
                                            pendingPaymentAction = (
                                                if (isTopUp) "شحن رصيد بمبلغ ${formatNumber(amount)} ج.م للرقم $recipient"
                                                else "تحويل مبلغ ${formatNumber(amount)} ج.م إلى $recipient"
                                                ) to {
                                                val result = viewModel.confirmPayment()
                                                if (result != null) {
                                                    soundPlayer.playSuccess(
                                                        if (isTopUp) "تم شحن الرصيد بنجاح" else "تم تحويل مبلغ مالي بنجاح"
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    onBackClick = {
                                        if (!navController.popBackStack()) {
                                            navigateToRoute(SanadRoutes.HOME, popUpToStart = true)
                                        }
                                    },
                                    onOpenFlowNavigator = { showFlowSheet = true }
                                )
                            }

                            composable(SanadRoutes.SAVINGS) {
                                SavingsScreen(
                                    uiState = uiState,
                                    onDeposit = { amount ->
                                        lastActionWasInsuranceRedeem = false
                                        if (amount > uiState.walletBalance) {
                                            viewModel.depositToSavings(amount)
                                        } else {
                                            pendingPaymentAction = (
                                                "إيداع مبلغ ${formatNumber(amount)} ج.م في حصالة الادخار"
                                                ) to {
                                                val result = viewModel.depositToSavings(amount)
                                                if (result != null) {
                                                    soundPlayer.playSuccess("تم الإيداع بنجاح")
                                                }
                                            }
                                        }
                                    },
                                    onUpdateGoal = { goal ->
                                        lastActionWasInsuranceRedeem = false
                                        viewModel.updateSavingsGoal(goal)
                                    },
                                    onBackClick = {
                                        if (!navController.popBackStack()) {
                                            navigateToRoute(SanadRoutes.HOME, popUpToStart = true)
                                        }
                                    },
                                    onOpenFlowNavigator = { showFlowSheet = true }
                                )
                            }

                            composable(SanadRoutes.INSURANCE) {
                                InsuranceScreen(
                                    uiState = uiState,
                                    onRedeemPackage = { pkg ->
                                        val ok = viewModel.redeemInsurancePackage(pkg)
                                        lastActionWasInsuranceRedeem = ok
                                        if (ok) soundPlayer.playSuccess("تم الاستخدام بنجاح")
                                    },
                                    onOpenCheck = { check ->
                                        viewModel.openCheck(check)
                                    },
                                    onViewPolicyDetails = {
                                        navigateToRoute(SanadRoutes.POLICY_DETAILS)
                                    },
                                    onBackClick = {
                                        if (!navController.popBackStack()) {
                                            navigateToRoute(SanadRoutes.HOME, popUpToStart = true)
                                        }
                                    },
                                    onOpenFlowNavigator = { showFlowSheet = true }
                                )
                            }

                            composable(SanadRoutes.POLICY_DETAILS) {
                                PolicyDetailsScreen(
                                    uiState = uiState,
                                    onSharePolicy = {
                                        lastActionWasInsuranceRedeem = false
                                        val policy = uiState.policy
                                        val shareText = buildString {
                                            appendLine("وثيقة تأمين سند (SANAD)")
                                            appendLine("رقم الوثيقة: ${policy.policyNumber}")
                                            appendLine("حامل الوثيقة: ${policy.holderName}")
                                            appendLine("التغطية: ${policy.coverageTitle}")
                                            appendLine("الحد السنوي: ${policy.coverageLimit}")
                                            appendLine("المدة: ${policy.startDate} إلى ${policy.endDate}")
                                            append("الحالة: ${if (policy.isActive) "نشطة" else "غير مفعّلة"}")
                                        }
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "وثيقة تأمين سند ${policy.policyNumber}")
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(
                                            Intent.createChooser(sendIntent, "مشاركة بطاقة التأمين")
                                        )
                                    },
                                    onBackClick = {
                                        if (!navController.popBackStack()) {
                                            navigateToRoute(SanadRoutes.HOME, popUpToStart = true)
                                        }
                                    },
                                    onOpenFlowNavigator = { showFlowSheet = true }
                                )
                            }

                            composable(SanadRoutes.PROFILE) {
                                ProfileScreen(
                                    uiState = uiState,
                                    onNavigate = { route -> navigateToRoute(route) },
                                    onUpdateProfile = viewModel::updateProfileDetails,
                                    onTogglePreferences = viewModel::togglePreferences,
                                    onResetDemo = {
                                        lastActionWasInsuranceRedeem = false
                                        viewModel.resetDemo()
                                    },
                                    onLogout = {
                                        viewModel.logout()
                                        navController.navigate(SanadRoutes.LOGIN) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    },
                                    onOpenFlowNavigator = { showFlowSheet = true }
                                )
                            }
                        }
                    }
                }
            }
        }

        SanadFeedbackDialog(
            feedback = uiState.feedbackBanner,
            primaryActionLabel = if (lastActionWasInsuranceRedeem && uiState.feedbackBanner?.isSuccess == true) {
                "عرض شيك الخصم بالكود"
            } else "حسناً",
            secondaryActionLabel = if (lastActionWasInsuranceRedeem &&
                uiState.feedbackBanner?.isSuccess == true &&
                uiState.pendingCheckForPreview?.isInsurancePolicy == true
            ) {
                "عرض تفاصيل الوثيقة"
            } else null,
            onSecondaryAction = {
                lastActionWasInsuranceRedeem = false
                viewModel.dismissCheckPreview()
                navigateToRoute(SanadRoutes.POLICY_DETAILS)
            },
            onDismiss = {
                val shouldOpenCheck = lastActionWasInsuranceRedeem && uiState.feedbackBanner?.isSuccess == true
                lastActionWasInsuranceRedeem = false
                viewModel.clearFeedback()
                if (shouldOpenCheck) {
                    viewModel.openPendingCheck()
                }
            }
        )

        pendingPaymentAction?.let { (summary, action) ->
            PaymentCredentialsDialog(
                summaryText = summary,
                onVerify = viewModel::verifyPaymentCredentials,
                onVerifiedSuccess = action,
                onDismiss = { pendingPaymentAction = null }
            )
        }

        uiState.activeCheckPreview?.let { check ->
            DiscountCheckDialog(
                check = check,
                onDismiss = { viewModel.dismissCheckPreview() }
            )
        }

        if (showFlowSheet) {
            QuickUserFlowSheet(
                currentRoute = currentRoute,
                onSelectRoute = { target ->
                    navController.navigate(target) {
                        launchSingleTop = true
                    }
                },
                onDismiss = { showFlowSheet = false }
            )
        }
        }
    }
}

@Composable
private fun SanadNavigationRail(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        Triple(SanadRoutes.HOME, "الرئيسية", Icons.Filled.Home to Icons.Outlined.Home),
        Triple(SanadRoutes.PAYMENT, "الدفع", Icons.Filled.Payment to Icons.Outlined.Payment),
        Triple(SanadRoutes.SAVINGS, "الادخار", Icons.Filled.Savings to Icons.Outlined.Savings),
        Triple(SanadRoutes.PROFILE, "حسابي", Icons.Filled.Person to Icons.Outlined.Person)
    )

    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        header = {
            SanadLogoMark(size = 44.dp, showHalo = false, modifier = Modifier.padding(top = 12.dp))
        }
    ) {
        items.forEach { (route, label, icons) ->
            val selected = currentRoute == route
            val sound = LocalSanadSound.current
            NavigationRailItem(
                selected = selected,
                onClick = {
                    sound?.speak(label)
                    onNavigate(route)
                },
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label
                    )
                },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = SanadDeepTeal,
                    selectedTextColor = SanadDeepTeal,
                    indicatorColor = SanadTurquoiseLight
                )
            )
        }
    }
}
