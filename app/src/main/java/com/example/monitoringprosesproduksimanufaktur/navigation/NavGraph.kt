package com.example.monitoringprosesproduksimanufaktur.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.monitoringprosesproduksimanufaktur.data.repo.FakeRepository
import com.example.monitoringprosesproduksimanufaktur.data.repository.AppRepository
import com.example.monitoringprosesproduksimanufaktur.domain.enums.MachineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.components.ApiConfigDialog
import com.example.monitoringprosesproduksimanufaktur.ui.components.ConfirmDialog
import com.example.monitoringprosesproduksimanufaktur.ui.screens.history.HistoryScreen
import com.example.monitoringprosesproduksimanufaktur.ui.screens.home.HomeScreen
import com.example.monitoringprosesproduksimanufaktur.ui.screens.machine.MachineDetailScreen
import com.example.monitoringprosesproduksimanufaktur.ui.screens.monitoring.LineDetailScreen
import com.example.monitoringprosesproduksimanufaktur.ui.screens.monitoring.MonitoringLineScreen
import com.example.monitoringprosesproduksimanufaktur.ui.screens.problem.ProblemDetailScreen
import com.example.monitoringprosesproduksimanufaktur.ui.screens.problem.ProblemListScreen
import com.example.monitoringprosesproduksimanufaktur.ui.screens.problem.ReportProblemScreen
import com.example.monitoringprosesproduksimanufaktur.ui.screens.production.InputProductionScreen
import com.example.monitoringprosesproduksimanufaktur.ui.screens.auth.LoginScreen
import com.example.monitoringprosesproduksimanufaktur.ui.screens.admin.UserManagementScreen
import com.example.monitoringprosesproduksimanufaktur.ui.screens.admin.AdminDashboardScreen
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient
import com.example.monitoringprosesproduksimanufaktur.data.remote.SessionManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val coroutineScope = rememberCoroutineScope()

    val currentRole by FakeRepository.currentRole.collectAsState()
    val currentUserName by FakeRepository.currentUserName.collectAsState()

    val summary by AppRepository.dashboardSummary.collectAsState()
    val lines by AppRepository.lines.collectAsState()
    val lineMachinesMap by AppRepository.lineMachines.collectAsState()
    val loadedMachineLines by AppRepository.loadedMachineLines.collectAsState()
    val problems by AppRepository.problems.collectAsState()
    val records by AppRepository.productionRecords.collectAsState()
    val isLoading by AppRepository.isLoading.collectAsState()
    val isOffline by AppRepository.isOffline.collectAsState()
    val errorMessage by AppRepository.errorMessage.collectAsState()

    var showSwitchRoleConfirm by remember { mutableStateOf(false) }
    var showApiConfigDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentRole) {
        if (currentRole != null) {
            AppRepository.refreshAll()
            AppRepository.startAutoRefresh(this, intervalMs = 20000L)
        } else if (navController.currentDestination?.route != Screen.RoleSelect.route) {
            navController.navigate(Screen.RoleSelect.route) { popUpTo(0) { inclusive = true } }
        }
    }

    val startDestination = if (currentRole != null) Screen.Home.route else Screen.RoleSelect.route

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // S01: Login
        composable(Screen.RoleSelect.route) {
            LoginScreen(
                onLoggedIn = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.RoleSelect.route) { inclusive = true }
                    }
                },
                onOpenApiConfig = { showApiConfigDialog = true }
            )
        }

        // S02: Home
        composable(Screen.Home.route) {
            val role = currentRole ?: Role.SUPERVISOR
            if (role == Role.ADMIN) {
                AdminDashboardScreen(
                    userName = currentUserName,
                    onOpenApiConfig = { showApiConfigDialog = true },
                    onSwitchRoleRequested = { showSwitchRoleConfirm = true },
                    onNavigate = { route -> if (route != Screen.Home.route) navController.navigate(route) }
                )
            } else {
                HomeScreen(
                    role = role,
                    userName = currentUserName,
                    summary = summary,
                    lines = lines,
                    problems = problems,
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    isOffline = isOffline,
                    onRetry = { coroutineScope.launch { AppRepository.refreshAll() } },
                    onOpenApiConfig = { showApiConfigDialog = true },
                    onNavigate = { route -> if (route != Screen.Home.route) navController.navigate(route) },
                    onSwitchRoleRequested = { showSwitchRoleConfirm = true }
                )
            }
        }

        // S03: Monitoring Line
        composable(Screen.MonitoringLine.route) {
            val role = currentRole ?: Role.SUPERVISOR
            MonitoringLineScreen(
                role = role,
                userName = currentUserName,
                lines = lines,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onRetry = {
                    coroutineScope.launch { AppRepository.refreshAll() }
                },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onLineClick = { lineId ->
                    navController.navigate(Screen.LineDetail.createRoute(lineId))
                },
                onSwitchRoleRequested = { showSwitchRoleConfirm = true }
            )
        }

        // S04: Detail Line
        composable(
            route = Screen.LineDetail.route,
            arguments = listOf(navArgument("lineId") { type = NavType.IntType })
        ) { backStackEntry ->
            val lineId = backStackEntry.arguments?.getInt("lineId") ?: 2
            val role = currentRole ?: Role.SUPERVISOR
            val currentLine = lines.find { it.id == lineId }
            val currentMachines = lineMachinesMap[lineId].orEmpty()
            var loadingLineMachines by remember(lineId) { mutableStateOf(lineId !in loadedMachineLines) }
            var lineMachinesError by remember(lineId) { mutableStateOf<String?>(null) }

            LaunchedEffect(lineId) {
                loadingLineMachines = true
                val result = AppRepository.refreshLineMachines(lineId)
                loadingLineMachines = false
                lineMachinesError = result.exceptionOrNull()?.message
            }

            LineDetailScreen(
                lineId = lineId,
                role = role,
                userName = currentUserName,
                line = currentLine,
                machines = currentMachines,
                isLoading = loadingLineMachines,
                errorMessage = lineMachinesError,
                onRetry = { coroutineScope.launch {
                    loadingLineMachines = true
                    val result = AppRepository.refreshLineMachines(lineId)
                    loadingLineMachines = false
                    lineMachinesError = result.exceptionOrNull()?.message
                } },
                onBack = { navController.popBackStack() },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onMachineClick = { machineId ->
                    navController.navigate(Screen.MachineDetail.createRoute(machineId))
                },
                onSwitchRoleRequested = { showSwitchRoleConfirm = true }
            )
        }

        // S05: Detail Mesin
        composable(
            route = Screen.MachineDetail.route,
            arguments = listOf(navArgument("machineId") { type = NavType.IntType })
        ) { backStackEntry ->
            val machineId = backStackEntry.arguments?.getInt("machineId") ?: 3
            val role = currentRole ?: Role.TECHNICIAN
            val allMachines = lineMachinesMap.values.flatten()
            val currentMachine = allMachines.find { it.id == machineId }
            val machineProblem = problems.find {
                it.machineId == machineId && it.status in setOf(
                    ProblemStatus.OPEN,
                    ProblemStatus.IN_PROGRESS,
                    ProblemStatus.PENDING_APPROVAL
                )
            }

            MachineDetailScreen(
                machineId = machineId,
                role = role,
                userName = currentUserName,
                machine = currentMachine,
                activeProblem = machineProblem,
                onSetMaintenance = {
                    val loadedMachine = currentMachine
                    if (loadedMachine == null) {
                        Result.failure(IllegalStateException("Data mesin tidak tersedia."))
                    } else {
                        val nextStatus = if (loadedMachine.status == MachineStatus.MAINTENANCE) MachineStatus.RUNNING else MachineStatus.MAINTENANCE
                        AppRepository.updateMachineStatus(machineId, nextStatus)
                    }
                },
                onBack = { navController.popBackStack() },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onLaporProblem = { lId, mId ->
                    navController.navigate(Screen.ReportProblem.createRoute(lId, mId))
                },
                onSwitchRoleRequested = { showSwitchRoleConfirm = true }
            )
        }

        // S06: Input Produksi
        composable(Screen.InputProduction.route) {
            val role = currentRole ?: Role.OPERATOR
            InputProductionScreen(
                role = role,
                userName = currentUserName,
                records = records,
                onSaveProduction = { lineId, machineId, shift, ok, reject, notes ->
                    val now = Date()
                    AppRepository.submitProductionRecord(
                        lineId = lineId,
                        machineId = machineId,
                        productionDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(now),
                        shift = shift,
                        productionTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
                        productionOk = ok,
                        rejectQty = reject,
                        operatorName = currentUserName,
                        notes = notes
                    )
                },
                onDeleteProduction = { recordId -> AppRepository.deleteProductionRecord(recordId) },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onSwitchRoleRequested = { showSwitchRoleConfirm = true }
            )
        }

        // S07: Lapor Problem
        composable(
            route = Screen.ReportProblem.route,
            arguments = listOf(
                navArgument("lineId") {
                    type = NavType.IntType
                    defaultValue = 2
                },
                navArgument("machineId") {
                    type = NavType.IntType
                    defaultValue = 3
                }
            )
        ) { backStackEntry ->
            val lineId = backStackEntry.arguments?.getInt("lineId") ?: 2
            val machineId = backStackEntry.arguments?.getInt("machineId") ?: 3
            val role = currentRole ?: Role.OPERATOR
            ReportProblemScreen(
                role = role,
                userName = currentUserName,
                initialLineId = lineId,
                initialMachineId = machineId,
                onBack = { navController.popBackStack() },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onSubmitSuccess = {
                    navController.navigate(Screen.ProblemList.route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onSwitchRoleRequested = { showSwitchRoleConfirm = true }
            )
        }

        // S08: Daftar Problem
        composable(Screen.ProblemList.route) {
            val role = currentRole ?: Role.SUPERVISOR
            ProblemListScreen(
                role = role,
                userName = currentUserName,
                problems = problems,
                lines = lines,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onProblemClick = { problemId ->
                    navController.navigate(Screen.ProblemDetail.createRoute(problemId))
                },
                onLaporClick = {
                    navController.navigate(Screen.ReportProblem.createRoute())
                },
                onSwitchRoleRequested = { showSwitchRoleConfirm = true }
            )
        }

        // S09: Detail Problem
        composable(
            route = Screen.ProblemDetail.route,
            arguments = listOf(navArgument("problemId") { type = NavType.StringType })
        ) { backStackEntry ->
            val problemId = backStackEntry.arguments?.getString("problemId") ?: "P001"
            val role = currentRole ?: Role.TECHNICIAN
            val currentProblem = problems.find { it.id == problemId }

            ProblemDetailScreen(
                problemId = problemId,
                role = role,
                userName = currentUserName,
                initialProblem = currentProblem,
                onStatusUpdated = { newStatus ->
                    AppRepository.updateProblemStatus(problemId, newStatus, currentUserName)
                },
                onResolveRequested = {
                    AppRepository.resolveProblem(problemId)
                },
                onApprovalRequested = { action, note ->
                    AppRepository.approveProblem(problemId, action, note)
                },
                onDeleted = {
                    AppRepository.deleteProblem(problemId)
                },
                onBack = { navController.popBackStack() },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onSwitchRoleRequested = { showSwitchRoleConfirm = true }
            )
        }

        // S10: Riwayat
        composable(Screen.History.route) {
            val role = currentRole ?: Role.SUPERVISOR
            HistoryScreen(
                role = role,
                userName = currentUserName,
                records = records,
                problems = problems,
                lines = lines,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onSwitchRoleRequested = { showSwitchRoleConfirm = true }
            )
        }

        composable(Screen.UserManagement.route) {
            if (currentRole == Role.ADMIN) UserManagementScreen(
                onBack = { navController.popBackStack() },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
            else navController.popBackStack()
        }
    }

    if (showSwitchRoleConfirm) {
        ConfirmDialog(
            title = "Keluar dari akun?",
            message = "Sesi login pada perangkat ini akan diakhiri.",
            confirmText = "Logout",
            cancelText = "Batal",
            onConfirm = {
                showSwitchRoleConfirm = false
                val sessionToken = SessionManager.token
                if (!sessionToken.isNullOrBlank()) {
                    coroutineScope.launch { runCatching { ApiClient.getService().logout("Bearer $sessionToken") } }
                }
                SessionManager.clear()
                FakeRepository.clearSession()
                navController.navigate(Screen.RoleSelect.route) {
                    popUpTo(0) { inclusive = true }
                }
            },
            onDismiss = { showSwitchRoleConfirm = false }
        )
    }

    if (showApiConfigDialog) {
        ApiConfigDialog(
            onDismissRequest = { showApiConfigDialog = false },
            onUrlApplied = {
                coroutineScope.launch {
                    AppRepository.refreshAll()
                }
            }
        )
    }
}
