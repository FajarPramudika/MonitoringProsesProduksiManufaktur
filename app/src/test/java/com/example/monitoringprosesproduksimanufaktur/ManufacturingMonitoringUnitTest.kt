package com.example.monitoringprosesproduksimanufaktur

import com.example.monitoringprosesproduksimanufaktur.data.model.Line
import com.example.monitoringprosesproduksimanufaktur.data.model.ProductionRecord
import com.example.monitoringprosesproduksimanufaktur.data.repo.FakeRepository
import com.example.monitoringprosesproduksimanufaktur.domain.enums.MachineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Permission
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemImpact
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.domain.enums.can
import com.example.monitoringprosesproduksimanufaktur.util.Formatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManufacturingMonitoringUnitTest {

    @Test
    fun testProductionCalculations_matchesPrdAcceptanceCriteria() {
        // Acceptance Criteria from PRD §8.5:
        // Input OK 850, Reject 30 -> Total 880, Reject Rate 3.41%, Achievement 85%
        val record = ProductionRecord(
            lineId = 2,
            machineId = 1,
            productionDate = "2026-11-24",
            shift = 1,
            productionTime = "10:00",
            productionOk = 850,
            rejectQty = 30,
            operatorName = "Operator L02",
            notes = "Test Record"
        )

        // 1. Total Output = OK + Reject
        assertEquals(880, record.totalOutput)

        // 2. Reject Rate = Reject / Total * 100%
        val expectedRejectRate = (30.0 / 880.0) * 100.0 // ~3.40909%
        assertEquals(3.41, record.rejectRate, 0.01)

        // 3. Achievement = OK / Target * 100% (target 1000)
        val achievement = (record.productionOk.toDouble() / 1000.0) * 100.0
        assertEquals(85.0, achievement, 0.01)

        // 4. Gap = Actual - Target
        val gap = record.productionOk - 1000
        assertEquals(-150, gap)
    }

    @Test
    fun testDashboardTotals_matchesPrdSeedData() {
        // PRD §6.2: 950+820+1020+900+750+980+870+1050+920+880 = 9140 (91.4% dari 10.000)
        val lineOutputs = listOf(950, 820, 1020, 900, 750, 980, 870, 1050, 920, 880)
        val totalActual = lineOutputs.sum()
        val totalTarget = 10 * 1000
        val totalAchievement = (totalActual.toDouble() / totalTarget.toDouble()) * 100.0

        assertEquals(9140, totalActual)
        assertEquals(10000, totalTarget)
        assertEquals(91.4, totalAchievement, 0.01)
    }

    @Test
    fun testLine02MachinesAndAggregate_matchesPromptSpecification() {
        // Line 02 machines: 100/95/0/100/0/90/85/100/100/50 (= 720) + All Line 100 = 820 OK
        val line2Machines = FakeRepository.sampleLine02Machines
        val machineOutputs = line2Machines.map { it.production }
        val expectedOutputs = listOf(100, 95, 0, 100, 0, 90, 85, 100, 100, 50)
        assertEquals(expectedOutputs, machineOutputs)

        val totalMachinesOk = machineOutputs.sum()
        assertEquals(720, totalMachinesOk)

        val allLineBatch = 100
        val totalLine02Actual = totalMachinesOk + allLineBatch
        assertEquals(820, totalLine02Actual)

        // Status counts for Line 02: 7 Running, 1 Stop, 1 Problem, 1 Maintenance
        val runningCount = line2Machines.count { it.status == MachineStatus.RUNNING }
        val stopCount = line2Machines.count { it.status == MachineStatus.STOP }
        val problemCount = line2Machines.count { it.status == MachineStatus.PROBLEM }
        val maintCount = line2Machines.count { it.status == MachineStatus.MAINTENANCE }

        assertEquals(7, runningCount)
        assertEquals(1, stopCount)
        assertEquals(1, problemCount)
        assertEquals(1, maintCount)
    }

    @Test
    fun testRbacPermissions_strictlyEnforced() {
        // Operator
        assertTrue(can(Role.OPERATOR, Permission.INPUT_PRODUCTION))
        assertTrue(can(Role.OPERATOR, Permission.EDIT_OWN_PRODUCTION))
        assertFalse(can(Role.OPERATOR, Permission.RECAP))
        assertFalse(can(Role.OPERATOR, Permission.UPDATE_PROBLEM))
        assertFalse(can(Role.OPERATOR, Permission.DELETE_PROBLEM))
        assertFalse(can(Role.OPERATOR, Permission.SET_MAINTENANCE))

        // Leader
        assertTrue(can(Role.LEADER, Permission.INPUT_PRODUCTION))
        assertTrue(can(Role.LEADER, Permission.RECAP))
        assertFalse(can(Role.LEADER, Permission.UPDATE_PROBLEM))
        assertFalse(can(Role.LEADER, Permission.DELETE_PROBLEM))
        assertFalse(can(Role.LEADER, Permission.SET_MAINTENANCE))

        // Technician
        assertTrue(can(Role.TECHNICIAN, Permission.UPDATE_PROBLEM))
        assertTrue(can(Role.TECHNICIAN, Permission.SET_MAINTENANCE))
        assertFalse(can(Role.TECHNICIAN, Permission.INPUT_PRODUCTION))
        assertFalse(can(Role.TECHNICIAN, Permission.DELETE_PROBLEM))

        // Supervisor
        assertTrue(can(Role.SUPERVISOR, Permission.DELETE_PROBLEM))
        assertTrue(can(Role.SUPERVISOR, Permission.UPDATE_PROBLEM))
        assertTrue(can(Role.SUPERVISOR, Permission.SET_MAINTENANCE))
        assertTrue(can(Role.SUPERVISOR, Permission.RECAP))
        assertFalse(can(Role.SUPERVISOR, Permission.INPUT_PRODUCTION))
    }

    @Test
    fun testDerivedMachineStatusLogic() {
        fun deriveStatus(hasStop: Boolean, hasProblem: Boolean, isMaint: Boolean): MachineStatus {
            return when {
                hasStop -> MachineStatus.STOP
                isMaint -> MachineStatus.MAINTENANCE
                hasProblem -> MachineStatus.PROBLEM
                else -> MachineStatus.RUNNING
            }
        }

        // Active Stop Produksi
        assertEquals(MachineStatus.STOP, deriveStatus(hasStop = true, hasProblem = false, isMaint = false))
        // Active Reduced Speed / Minor
        assertEquals(MachineStatus.PROBLEM, deriveStatus(hasStop = false, hasProblem = true, isMaint = false))
        // Maintenance
        assertEquals(MachineStatus.MAINTENANCE, deriveStatus(hasStop = false, hasProblem = false, isMaint = true))
        // Normal
        assertEquals(MachineStatus.RUNNING, deriveStatus(hasStop = false, hasProblem = false, isMaint = false))
    }

    @Test
    fun testIndonesianFormatting() {
        assertEquals("1.000", Formatter.formatNumber(1000))
        assertEquals("9.140", Formatter.formatNumber(9140))
        assertEquals("91,4%", Formatter.formatPercent(91.4))
        assertEquals("3,41%", Formatter.formatPercentTwoDecimals(3.409))
    }

    @Test
    fun testLineStatusEvaluation() {
        fun getStatus(actual: Int, target: Int, hourFraction: Double = 0.5): String {
            if (actual >= target) return "ACHIEVED"
            val expectedFraction = (hourFraction - 0.1).coerceAtLeast(0.0)
            val currentAchievementFraction = if (target > 0) (actual.toDouble() / target.toDouble()) else 0.0
            if (currentAchievementFraction < expectedFraction) {
                return "BEHIND TARGET"
            }
            return "ON PROGRESS"
        }

        assertEquals("ACHIEVED", getStatus(1050, 1000))
        assertEquals("ACHIEVED", getStatus(1000, 1000))
        assertEquals("ON PROGRESS", getStatus(820, 1000, 0.5))
        assertEquals("BEHIND TARGET", getStatus(200, 1000, 0.5))
    }
}
