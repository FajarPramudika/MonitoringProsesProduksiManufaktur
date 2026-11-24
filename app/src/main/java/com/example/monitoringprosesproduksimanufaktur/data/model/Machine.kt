package com.example.monitoringprosesproduksimanufaktur.data.model

import com.google.gson.annotations.SerializedName

data class Machine(
    @SerializedName("id") val id: Int,
    @SerializedName("line_id") val lineId: Int,
    @SerializedName("machine_code") val machineCode: String,
    @SerializedName("machine_name") val machineName: String,
    @SerializedName("status") val status: String, // RUNNING, STOP, PROBLEM, MAINTENANCE
    @SerializedName("today_production") val todayProduction: Int = 0,
    @SerializedName("today_reject") val todayReject: Int = 0,
    @SerializedName("active_problem") val activeProblem: MachineProblem? = null
)

data class MachineStatusSummary(
    @SerializedName("running") val running: Int = 0,
    @SerializedName("stop") val stop: Int = 0,
    @SerializedName("problem") val problem: Int = 0,
    @SerializedName("maintenance") val maintenance: Int = 0
)

data class LineMachinesResponse(
    @SerializedName("line") val line: Line,
    @SerializedName("summary") val summary: MachineStatusSummary,
    @SerializedName("machines") val machines: List<Machine>
)
