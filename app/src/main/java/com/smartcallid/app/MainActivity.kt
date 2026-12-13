package com.smartcallid.app

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smartcallid.app.ui.MainViewModel
import com.smartcallid.app.ui.screens.ActivityScreen
import com.smartcallid.app.ui.screens.CompaniesScreen
import com.smartcallid.app.ui.screens.CompanyDetailScreen
import com.smartcallid.app.ui.screens.DashboardScreen
import com.smartcallid.app.ui.screens.SettingsScreen
import com.smartcallid.app.ui.theme.SmartCallTheme

private enum class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    DASHBOARD("dashboard", "Home", Icons.Rounded.Dashboard),
    COMPANIES("companies", "Companies", Icons.Rounded.Business),
    ACTIVITY("activity", "Activity", Icons.Rounded.History),
    SETTINGS("settings", "Privacy", Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            SmartCallTheme(themeMode = preferences.themeMode) {
                SmartCallRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun SmartCallRoot(viewModel: MainViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val lifecycleOwner = LocalLifecycleOwner.current

    val companies by viewModel.companies.collectAsStateWithLifecycle()
    val recentCalls by viewModel.recentCalls.collectAsStateWithLifecycle()
    val totalCalls by viewModel.totalCallCount.collectAsStateWithLifecycle()
    val verifiedCalls by viewModel.verifiedCallCount.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val simulationResult by viewModel.simulationResult.collectAsStateWithLifecycle()

    var isCallScreeningActive by remember { mutableStateOf(checkCallScreeningRole(context)) }
    var isPhoneStateGranted by remember { mutableStateOf(checkPhoneStatePermission(context)) }
    var isNotificationGranted by remember { mutableStateOf(checkNotificationPermission(context)) }
    var pendingRingtoneCompanyId by remember { mutableStateOf<Long?>(null) }

    fun refreshPermissionState() {
        isCallScreeningActive = checkCallScreeningRole(context)
        isPhoneStateGranted = checkPhoneStatePermission(context)
        isNotificationGranted = checkNotificationPermission(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshPermissionState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        refreshPermissionState()
    }

    val phoneStateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        refreshPermissionState()
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        refreshPermissionState()
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val targetCompanyId = pendingRingtoneCompanyId ?: return@rememberLauncherForActivityResult
        pendingRingtoneCompanyId = null
        if (result.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (uri == null) {
                viewModel.updateCompanyRingtone(targetCompanyId, null, "System Default")
            } else {
                val title = runCatching {
                    RingtoneManager.getRingtone(context, uri)?.getTitle(context)
                }.getOrNull() ?: "Custom Ringtone"
                viewModel.updateCompanyRingtone(targetCompanyId, uri.toString(), title)
            }
        }
    }

    fun requestCallScreeningRole() {
        val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager ?: return
        if (roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
            !roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        ) {
            roleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING))
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = BottomTab.entries.any { it.route == currentRoute }

    fun navigateToTab(route: String) {
        if (currentRoute == route) return
        if (route == BottomTab.DASHBOARD.route) {
            navController.popBackStack(BottomTab.DASHBOARD.route, inclusive = false)
        } else {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BottomTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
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
                startDestination = BottomTab.DASHBOARD.route
            ) {
                composable(BottomTab.DASHBOARD.route) {
                    DashboardScreen(
                        isCallScreeningEnabled = isCallScreeningActive,
                        companyCount = companies.size,
                        totalCalls = totalCalls,
                        verifiedCalls = verifiedCalls,
                        recentCalls = recentCalls,
                        simulationResult = simulationResult,
                        onRequestCallScreeningRole = ::requestCallScreeningRole,
                        onSimulateNumber = viewModel::simulateIncomingLookup,
                        onPreviewRingtone = viewModel::previewRingtone,
                        onViewAllActivity = { navigateToTab(BottomTab.ACTIVITY.route) },
                        onOpenSettings = { navigateToTab(BottomTab.SETTINGS.route) }
                    )
                }

                composable(BottomTab.COMPANIES.route) {
                    CompaniesScreen(
                        companies = companies,
                        onCompanyClick = { companyId ->
                            navController.navigate("company_detail/$companyId")
                        },
                        onToggleCompanyAlert = viewModel::updateCompanyAlertEnabled,
                        onAddCompany = viewModel::addCompany
                    )
                }

                composable(
                    route = "company_detail/{companyId}",
                    arguments = listOf(navArgument("companyId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val companyId = backStackEntry.arguments?.getLong("companyId") ?: return@composable
                    val company by viewModel.observeCompany(companyId).collectAsStateWithLifecycle(initialValue = null)
                    val numbers by viewModel.observeNumbersForCompany(companyId).collectAsStateWithLifecycle(initialValue = emptyList())

                    CompanyDetailScreen(
                        company = company,
                        numbers = numbers,
                        onBack = { navController.popBackStack() },
                        onPickRingtone = { target ->
                            pendingRingtoneCompanyId = target.id
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_RINGTONE)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select ${target.name} Ringtone")
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                target.ringtoneUri?.let {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(it))
                                }
                            }
                            ringtonePickerLauncher.launch(intent)
                        },
                        onClearRingtone = { id ->
                            viewModel.updateCompanyRingtone(id, null, "System Default")
                        },
                        onPreviewRingtone = viewModel::previewRingtone,
                        onStopPreview = viewModel::stopRingtonePreview,
                        onToggleAlert = viewModel::updateCompanyAlertEnabled,
                        onAddNumber = viewModel::addCompanyNumber,
                        onDeleteNumber = viewModel::deleteCompanyNumber,
                        onDeleteCompany = viewModel::deleteCompany
                    )
                }

                composable(BottomTab.ACTIVITY.route) {
                    ActivityScreen(
                        recentCalls = recentCalls,
                        companies = companies,
                        onTagCallToCompany = viewModel::tagCallToCompany,
                        onClearHistory = viewModel::clearCallHistory,
                        onTestNumberClick = { navigateToTab(BottomTab.DASHBOARD.route) }
                    )
                }

                composable(BottomTab.SETTINGS.route) {
                    SettingsScreen(
                        preferences = preferences,
                        isCallScreeningEnabled = isCallScreeningActive,
                        isPhoneStateGranted = isPhoneStateGranted,
                        isNotificationGranted = isNotificationGranted,
                        onRequestCallScreeningRole = ::requestCallScreeningRole,
                        onRequestPhoneStatePermission = {
                            phoneStateLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                        },
                        onRequestNotificationPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onThemeChange = viewModel::setThemeMode,
                        onToggleCustomRingtone = viewModel::setCustomRingtoneEnabled,
                        onToggleRespectRingerMode = viewModel::setRespectSystemRingerMode,
                        onToggleCustomVibration = viewModel::setCustomVibrationEnabled,
                        onToggleCallerNotification = viewModel::setCallerNotificationEnabled
                    )
                }
            }
        }
    }
}

private fun checkCallScreeningRole(context: Context): Boolean {
    val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager ?: return false
    return roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
        roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
}

private fun checkPhoneStatePermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) ==
        PackageManager.PERMISSION_GRANTED

private fun checkNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}
