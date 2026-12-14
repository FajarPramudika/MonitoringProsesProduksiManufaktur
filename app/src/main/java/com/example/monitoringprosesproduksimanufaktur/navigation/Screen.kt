package com.example.monitoringprosesproduksimanufaktur.navigation

sealed class Screen(val route: String) {
    data object RoleSelect : Screen("role_select")
    data object Home : Screen("home")
    data object MonitoringLine : Screen("monitoring_line")
    data object LineDetail : Screen("line_detail/{lineId}") {
        fun createRoute(lineId: Int) = "line_detail/$lineId"
    }
    data object MachineDetail : Screen("machine_detail/{machineId}") {
        fun createRoute(machineId: Int) = "machine_detail/$machineId"
    }
    data object InputProduction : Screen("input_production")
    data object ReportProblem : Screen("report_problem?lineId={lineId}&machineId={machineId}") {
        fun createRoute(lineId: Int? = null, machineId: Int? = null): String {
            return if (lineId != null && machineId != null) {
                "report_problem?lineId=$lineId&machineId=$machineId"
            } else {
                "report_problem"
            }
        }
    }
    data object ProblemList : Screen("problems")
    data object ProblemDetail : Screen("problem_detail/{problemId}") {
        fun createRoute(problemId: String) = "problem_detail/$problemId"
    }
    data object History : Screen("history")
    data object UserManagement : Screen("users")
}
