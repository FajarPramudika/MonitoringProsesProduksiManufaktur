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
import com.example.monitoringprosesproduksimanufaktur.ui.screens.roleselect.RoleSelectScreen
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
    val problems by AppRepository.problems.collectAsState()
    val records by AppRepository.productionRecords.collectAsState()
    val isLoading by AppRepository.isLoading.collectAsState()
    val isOffline by AppRepository.isOffline.collectAsState()
    val errorMessage by AppRepository.errorMessage.collectAsState()

    var showSwitchRoleConfirm by remember { mutableStateOf(false) }
    var showApiConfigDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        AppRepository.refreshAll()
        AppRepository.startAutoRefresh(this, intervalMs = 20000L)
    }

    val startDestination = if (currentRole != null) Screen.Home.route else Screen.RoleSelect.route

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // S01: Role Select
        composable(Screen.RoleSelect.route) {
            RoleSelectScreen(
                onRoleSelected = { role, name ->
                    FakeRepository.setSession(role, name)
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
            HomeScreen(
                role = role,
                userName = currentUserName,
                summary = summary,
                lines = lines,
                problems = problems,
                isLoading = isLoading,
                errorMessage = errorMessage,
                isOffline = isOffline,
                onRetry = {
                    coroutineScope.launch { AppRepository.refreshAll() }
                },
                onOpenApiConfig = { showApiConfigDialog = true },
                onNavigate = { route ->
                    if (route != Screen.Home.route) {
                        navController.navigate(route)
                    }
                },
                onSwitchRoleRequested = { showSwitchRoleConfirm = true }
            )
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
            val currentLine = lines.find { it.id == lineId } ?: FakeRepository.sampleLines.getOrElse(lineId - 1) { FakeRepository.sampleLines[1] }
            val currentMachines = lineMachinesMap[lineId] ?: FakeRepository.sampleLine02Machines

            LaunchedEffect(lineId) {
                AppRepository.refreshLineMachines(lineId)
            }

            LineDetailScreen(
                lineId = lineId,
                role = role,
                userName = currentUserName,
                line = currentLine,
                machines = currentMachines,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onRetry = {
                    coroutineScope.launch { AppRepository.refreshLineMachines(lineId) }
                },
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
            val allMachines = lineMachinesMap.values.flatten().ifEmpty { FakeRepository.sampleLine02Machines }
            val currentMachine = allMachines.find { it.id == machineId } ?: FakeRepository.sampleLine02Machines.first()
            val machineProblem = problems.find { it.machineId == machineId }

            MachineDetailScreen(
                machineId = machineId,
                role = role,
                userName = currentUserName,
                machine = currentMachine,
                activeProblem = machineProblem,
                onSetMaintenance = {
                    coroutineScope.launch {
                        val nextStatus = if (currentMachine.status == MachineStatus.MAINTENANCE) MachineStatus.RUNNING else MachineStatus.MAINTENANCE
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
                    coroutineScope.launch {
                        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                        AppRepository.submitProductionRecord(
                            lineId = lineId,
                            machineId = machineId,
                            productionDate = todayStr,
                            shift = shift,
                            productionTime = timeStr,
                            productionOk = ok,
                            rejectQty = reject,
                            operatorName = currentUserName,
                            notes = notes
                        )
                    }
                },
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
                onSubmitProblem = { lId, mId, cat, desc, imp ->
                    coroutineScope.launch {
                        AppRepository.submitProblem(
                            lineId = lId,
                            machineId = mId,
                            category = cat,
                            description = desc,
                            impact = imp,
                            reportedBy = currentUserName
                        )
                    }
                },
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
            val currentProblem = problems.find { it.id == problemId } ?: FakeRepository.sampleProblems.first()

            ProblemDetailScreen(
                problemId = problemId,
                role = role,
                userName = currentUserName,
                initialProblem = currentProblem,
                onStatusUpdated = { newStatus ->
                    coroutineScope.launch {
                        AppRepository.updateProblemStatus(problemId, newStatus, currentUserName)
                    }
                },
                onDeleted = {
                    coroutineScope.launch {
                        AppRepository.deleteProblem(problemId)
                        navController.popBackStack()
                    }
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
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onSwitchRoleRequested = { showSwitchRoleConfirm = true }
            )
        }
    }

    if (showSwitchRoleConfirm) {
        ConfirmDialog(
            title = "Ganti Peran Pengguna?",
            message = "Anda akan kembali ke layar pemilihan peran. Sesi aktif akan diakhiri.",
            confirmText = "Ganti Peran",
            cancelText = "Batal",
            onConfirm = {
                showSwitchRoleConfirm = false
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
