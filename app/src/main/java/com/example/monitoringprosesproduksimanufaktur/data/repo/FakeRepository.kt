package com.example.monitoringprosesproduksimanufaktur.data.repo

import com.example.monitoringprosesproduksimanufaktur.domain.enums.LineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.MachineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemCategory
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemImpact
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LineData(
    val id: Int,
    val lineCode: String,
    val lineName: String,
    val dailyTarget: Int = 1000,
    val actual: Int,
    val gap: Int,
    val achievement: Double,
    val status: LineStatus,
    val totalMachines: Int = 10,
    val problemCount: Int = 0
)

data class MachineData(
    val id: Int,
    val lineId: Int,
    val machineCode: String,
    val machineName: String,
    val status: MachineStatus,
    val production: Int = 0,
    val activeProblemDescription: String? = null
)

data class ProblemData(
    val id: String,
    val lineId: Int,
    val lineName: String,
    val machineId: Int,
    val machineName: String,
    val category: ProblemCategory,
    val description: String,
    val impact: ProblemImpact,
    val reportedBy: String,
    val reportedAt: String,
    val status: ProblemStatus,
    val photoUrl: String? = null,
    val resolvedAt: String? = null,
    val updatedBy: String? = null,
    val resolvedBy: String? = null,
    val approvedBy: String? = null,
    val approvalNote: String? = null,
    val approvedAt: String? = null,
    val reportedDate: String? = null
)

data class ProductionRecordData(
    val id: Int,
    val lineId: Int,
    val lineName: String,
    val machineId: Int?,
    val machineName: String?,
    val productionDate: String,
    val shift: Int,
    val productionTime: String,
    val productionOk: Int,
    val rejectQty: Int,
    val operatorName: String,
    val notes: String? = null
) {
    val totalOutput: Int get() = productionOk + rejectQty
    val rejectRate: Double get() = if (totalOutput > 0) (rejectQty.toDouble() / totalOutput.toDouble()) * 100.0 else 0.0
    val achievement: Double get() = (productionOk.toDouble() / 1000.0) * 100.0
}

data class DashboardSummary(
    val totalLines: Int = 10,
    val totalMachines: Int = 100,
    val productionToday: Int = 9140,
    val targetTotal: Int = 10000,
    val achievement: Double = 91.4,
    val normalLines: Int = 6,
    val problemLines: Int = 4,
    val activeProblems: Int = 5,
    val pendingApproval: Int = 0
)

object FakeRepository {
    private val _currentRole = MutableStateFlow<Role?>(null)
    val currentRole: StateFlow<Role?> = _currentRole.asStateFlow()

    private val _currentUserName = MutableStateFlow("")
    val currentUserName: StateFlow<String> = _currentUserName.asStateFlow()

    fun setSession(role: Role, name: String) {
        _currentRole.value = role
        _currentUserName.value = if (name.isNotBlank()) name else "${role.displayName} User"
    }

    fun clearSession() {
        _currentRole.value = null
        _currentUserName.value = ""
    }

    val sampleLines = listOf(
        LineData(1, "L01", "Line 01", 1000, 950, -50, 95.0, LineStatus.ON_PROGRESS, 10, 0),
        LineData(2, "L02", "Line 02", 1000, 820, -180, 82.0, LineStatus.ON_PROGRESS, 10, 2),
        LineData(3, "L03", "Line 03", 1000, 1020, 20, 102.0, LineStatus.ACHIEVED, 10, 0),
        LineData(4, "L04", "Line 04", 1000, 900, -100, 90.0, LineStatus.ON_PROGRESS, 10, 1),
        LineData(5, "L05", "Line 05", 1000, 750, -250, 75.0, LineStatus.BEHIND_TARGET, 10, 1),
        LineData(6, "L06", "Line 06", 1000, 980, -20, 98.0, LineStatus.ON_PROGRESS, 10, 0),
        LineData(7, "L07", "Line 07", 1000, 870, -130, 87.0, LineStatus.ON_PROGRESS, 10, 0),
        LineData(8, "L08", "Line 08", 1000, 1050, 50, 105.0, LineStatus.ACHIEVED, 10, 0),
        LineData(9, "L09", "Line 09", 1000, 920, -80, 92.0, LineStatus.ON_PROGRESS, 10, 1),
        LineData(10, "L10", "Line 10", 1000, 880, -120, 88.0, LineStatus.ON_PROGRESS, 10, 0)
    )

    val sampleLine02Machines = listOf(
        MachineData(1, 2, "M01", "Machine 01", MachineStatus.RUNNING, 100),
        MachineData(2, 2, "M02", "Machine 02", MachineStatus.RUNNING, 95),
        MachineData(3, 2, "M03", "Machine 03", MachineStatus.STOP, 0, "P001: Sensor tidak mendeteksi produk"),
        MachineData(4, 2, "M04", "Machine 04", MachineStatus.RUNNING, 100),
        MachineData(5, 2, "M05", "Machine 05", MachineStatus.PROBLEM, 0, "P002: Motor conveyor panas"),
        MachineData(6, 2, "M06", "Machine 06", MachineStatus.RUNNING, 90),
        MachineData(7, 2, "M07", "Machine 07", MachineStatus.RUNNING, 85),
        MachineData(8, 2, "M08", "Machine 08", MachineStatus.RUNNING, 100),
        MachineData(9, 2, "M09", "Machine 09", MachineStatus.RUNNING, 100),
        MachineData(10, 2, "M10", "Machine 10", MachineStatus.MAINTENANCE, 50)
    )

    val sampleProblems = listOf(
        ProblemData(
            id = "P001",
            lineId = 2,
            lineName = "Line 02",
            machineId = 3,
            machineName = "Machine 03",
            category = ProblemCategory.SENSOR,
            description = "Sensor tidak mendeteksi produk pada conveyor utama",
            impact = ProblemImpact.STOP_PRODUCTION,
            reportedBy = "Operator Budi",
            reportedAt = "08:15",
            status = ProblemStatus.OPEN
        ),
        ProblemData(
            id = "P002",
            lineId = 2,
            lineName = "Line 02",
            machineId = 5,
            machineName = "Machine 05",
            category = ProblemCategory.MECHANICAL,
            description = "Motor conveyor mengalami kenaikan suhu abnormal",
            impact = ProblemImpact.STOP_PRODUCTION,
            reportedBy = "Operator Budi",
            reportedAt = "08:45",
            status = ProblemStatus.IN_PROGRESS
        ),
        ProblemData(
            id = "P003",
            lineId = 4,
            lineName = "Line 04",
            machineId = 7,
            machineName = "Machine 07",
            category = ProblemCategory.MECHANICAL,
            description = "Tekanan pneumatik di bawah standar operasional",
            impact = ProblemImpact.REDUCED_SPEED,
            reportedBy = "Operator Anton",
            reportedAt = "09:10",
            status = ProblemStatus.OPEN
        ),
        ProblemData(
            id = "P004",
            lineId = 5,
            lineName = "Line 05",
            machineId = 2,
            machineName = "Machine 02",
            category = ProblemCategory.QUALITY,
            description = "Dimensi hasil stamping tidak presisi",
            impact = ProblemImpact.MINOR,
            reportedBy = "Operator Citra",
            reportedAt = "09:30",
            status = ProblemStatus.OPEN
        ),
        ProblemData(
            id = "P005",
            lineId = 9,
            lineName = "Line 09",
            machineId = 4,
            machineName = "Machine 04",
            category = ProblemCategory.MECHANICAL,
            description = "Vibrasi tinggi pada poros penggerak",
            impact = ProblemImpact.STOP_PRODUCTION,
            reportedBy = "Operator Doni",
            reportedAt = "07:30",
            status = ProblemStatus.RESOLVED,
            resolvedAt = "08:30",
            updatedBy = "Teknisi Andi"
        )
    )

    val sampleProductionRecords = listOf(
        ProductionRecordData(1, 2, "Line 02", 1, "Machine 01", "2026-11-24", 1, "08:00", 100, 2, "Operator Budi"),
        ProductionRecordData(2, 2, "Line 02", 2, "Machine 02", "2026-11-24", 1, "08:00", 95, 1, "Operator Budi"),
        ProductionRecordData(3, 2, "Line 02", 4, "Machine 04", "2026-11-24", 1, "08:00", 100, 3, "Operator Budi"),
        ProductionRecordData(4, 2, "Line 02", 6, "Machine 06", "2026-11-24", 1, "08:00", 90, 4, "Operator Budi"),
        ProductionRecordData(5, 2, "Line 02", 7, "Machine 07", "2026-11-24", 1, "08:00", 85, 2, "Operator Budi"),
        ProductionRecordData(6, 2, "Line 02", 8, "Machine 08", "2026-11-24", 1, "08:00", 100, 1, "Operator Budi"),
        ProductionRecordData(7, 2, "Line 02", 9, "Machine 09", "2026-11-24", 1, "08:00", 100, 0, "Operator Budi"),
        ProductionRecordData(8, 2, "Line 02", 10, "Machine 10", "2026-11-24", 1, "08:00", 50, 2, "Operator Budi")
    )
}
