package com.example.monitoringprosesproduksimanufaktur.data.model

import com.google.gson.annotations.SerializedName

data class DashboardSummary(
    @SerializedName("total_lines") val totalLines: Int = 10,
    @SerializedName("total_machines") val totalMachines: Int = 100,
    @SerializedName("today_production_ok") val todayProductionOk: Int = 0,
    @SerializedName("today_reject_qty") val todayRejectQty: Int = 0,
    @SerializedName("total_target") val totalTarget: Int = 10000,
    @SerializedName("total_achievement") val totalAchievement: Double = 0.0,
    @SerializedName("normal_lines_count") val normalLinesCount: Int = 0,
    @SerializedName("problem_lines_count") val problemLinesCount: Int = 0,
    @SerializedName("active_problems_count") val activeProblemsCount: Int = 0,
    @SerializedName("problem_total") val problemTotal: Int = 0,
    @SerializedName("problem_active") val problemActive: Int = 0,
    @SerializedName("pending_approval") val pendingApproval: Int = 0
)

data class DashboardData(
    @SerializedName("summary") val summary: DashboardSummary,
    @SerializedName("lines") val lines: List<Line>,
    @SerializedName("recent_problems") val recentProblems: List<MachineProblem>
)
