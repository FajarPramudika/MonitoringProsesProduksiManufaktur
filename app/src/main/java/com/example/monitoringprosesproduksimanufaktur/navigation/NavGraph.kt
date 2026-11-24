package com.example.monitoringprosesproduksimanufaktur.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.monitoringprosesproduksimanufaktur.data.repo.FakeRepository
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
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

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val currentRole by FakeRepository.currentRole.collectAsState()
    val currentUserName by FakeRepository.currentUserName.collectAsState()

    var showSwitchRoleConfirm by remember { mutableStateOf(false) }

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
                }
            )
        }

        // S02: Home
        composable(Screen.Home.route) {
            val role = currentRole ?: Role.SUPERVISOR
            HomeScreen(
                role = role,
                userName = currentUserName,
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
            LineDetailScreen(
                lineId = lineId,
                role = role,
                userName = currentUserName,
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
            MachineDetailScreen(
                machineId = machineId,
                role = role,
                userName = currentUserName,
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
            ProblemDetailScreen(
                problemId = problemId,
                role = role,
                userName = currentUserName,
                onBack = { navController.popBackStack() },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onDeleted = {
                    navController.popBackStack()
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
}
