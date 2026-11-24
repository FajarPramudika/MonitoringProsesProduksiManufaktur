package com.example.monitoringprosesproduksimanufaktur.data.model

import com.google.gson.annotations.SerializedName

data class Line(
    @SerializedName("id") val id: Int,
    @SerializedName("line_code") val lineCode: String,
    @SerializedName("line_name") val lineName: String,
    @SerializedName("description") val description: String?,
    @SerializedName("daily_target") val dailyTarget: Int = 1000,
    @SerializedName("actual") val actual: Int = 0,
    @SerializedName("gap") val gap: Int = 0,
    @SerializedName("achievement") val achievement: Double = 0.0,
    @SerializedName("status") val status: String = "ON PROGRESS",
    @SerializedName("total_machines") val totalMachines: Int = 10,
    @SerializedName("problem_machines_count") val problemMachinesCount: Int = 0,
    @SerializedName("active_problems") val activeProblems: Int = 0,
    @SerializedName("problem_count") val problemCount: Int = 0,
    @SerializedName("total_problems_today") val totalProblemsToday: Int = 0
)
