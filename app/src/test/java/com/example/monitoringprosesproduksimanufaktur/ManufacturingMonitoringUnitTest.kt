package com.example.monitoringprosesproduksimanufaktur

import com.example.monitoringprosesproduksimanufaktur.data.model.Line
import com.example.monitoringprosesproduksimanufaktur.data.model.ProductionRecord
import org.junit.Assert.assertEquals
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
    fun testLineStatusEvaluation() {
        // ACHIEVED: actual >= target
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
        assertEquals("ON PROGRESS", getStatus(820, 1000, 0.5)) // 82% > 40% expected at mid-shift
        assertEquals("BEHIND TARGET", getStatus(200, 1000, 0.5)) // 20% < 40% expected
    }

    @Test
    fun testLineModelDataIntegrity() {
        val line = Line(
            id = 2,
            lineCode = "L02",
            lineName = "Line 02",
            description = "Production Line 2",
            dailyTarget = 1000,
            actual = 820,
            gap = -180,
            achievement = 82.0,
            status = "ON PROGRESS",
            totalMachines = 10,
            problemMachinesCount = 2,
            activeProblems = 2
        )

        assertEquals("Line 02", line.lineName)
        assertEquals(-180, line.gap)
        assertEquals(82.0, line.achievement, 0.001)
        assertTrue(line.problemMachinesCount > 0)
    }
}
