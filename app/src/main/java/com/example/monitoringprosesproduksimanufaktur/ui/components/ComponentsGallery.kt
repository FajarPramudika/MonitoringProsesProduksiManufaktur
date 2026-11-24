package com.example.monitoringprosesproduksimanufaktur.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Factory
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.domain.enums.LineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.MachineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemImpact
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Warning

@Composable
fun ComponentsGallery(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Components Design System Gallery",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Primary
        )
        HorizontalDivider(color = Outline)

        // 1. AppTopBar
        Text(text = "1. AppTopBar", fontWeight = FontWeight.Bold, color = TextPrimary)
        AppTopBar(title = "Dashboard", subtitle = "Selasa, 24 Nov 2026", showAvatar = true, onAvatarClick = {})

        // 2. StatusBadges
        Text(text = "2. StatusBadges", fontWeight = FontWeight.Bold, color = TextPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusBadge(status = MachineStatus.RUNNING)
            StatusBadge(status = MachineStatus.STOP)
            StatusBadge(status = MachineStatus.PROBLEM)
            StatusBadge(status = MachineStatus.MAINTENANCE)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusBadge(status = LineStatus.ACHIEVED)
            StatusBadge(status = LineStatus.ON_PROGRESS)
            StatusBadge(status = LineStatus.BEHIND_TARGET)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusBadge(status = ProblemStatus.OPEN)
            StatusBadge(status = ProblemStatus.IN_PROGRESS)
            StatusBadge(status = ProblemStatus.RESOLVED)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusBadge(impact = ProblemImpact.STOP_PRODUCTION)
            StatusBadge(impact = ProblemImpact.REDUCED_SPEED)
            StatusBadge(impact = ProblemImpact.MINOR)
        }

        // 3. RoleBadge
        Text(text = "3. RoleBadge", fontWeight = FontWeight.Bold, color = TextPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoleBadge(roleName = "Operator")
            RoleBadge(roleName = "Leader")
            RoleBadge(roleName = "Teknisi")
            RoleBadge(roleName = "Supervisor")
        }

        // 4. RoleCard
        Text(text = "4. RoleCard", fontWeight = FontWeight.Bold, color = TextPrimary)
        RoleCard(role = Role.OPERATOR, onClick = {}, isSelected = true)
        RoleCard(role = Role.TECHNICIAN, onClick = {})

        // 5. KpiCard
        Text(text = "5. KpiCard", fontWeight = FontWeight.Bold, color = TextPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KpiCard(
                label = "Produksi Hari ini",
                value = "9.140",
                subtitle = "Target 10.000 unit",
                icon = Icons.Outlined.Factory,
                modifier = Modifier.weight(1f)
            )
            KpiCard(
                label = "Achievement",
                value = "91,4%",
                subtitle = "Target 10.000",
                icon = Icons.Outlined.TrendingUp,
                valueColor = Warning,
                modifier = Modifier.weight(1f)
            )
        }

        // 6. LineCard
        Text(text = "6. LineCard", fontWeight = FontWeight.Bold, color = TextPrimary)
        LineCard(
            lineName = "Line 01",
            target = 1000,
            actual = 1020,
            gap = 20,
            achievement = 102.0,
            status = LineStatus.ACHIEVED,
            problemCount = 0,
            onClick = {}
        )
        LineCard(
            lineName = "Line 02",
            target = 1000,
            actual = 820,
            gap = -180,
            achievement = 82.0,
            status = LineStatus.ON_PROGRESS,
            problemCount = 2,
            onClick = {}
        )

        // 7. LineRow
        Text(text = "7. LineRow", fontWeight = FontWeight.Bold, color = TextPrimary)
        LineRow(lineName = "Line 01", actual = 1020, target = 1000, achievement = 102.0, problemCount = 0, onClick = {})
        LineRow(lineName = "Line 02", actual = 820, target = 1000, achievement = 82.0, problemCount = 2, onClick = {})

        // 8. MachineStatusSummary
        Text(text = "8. MachineStatusSummary", fontWeight = FontWeight.Bold, color = TextPrimary)
        MachineStatusSummary(runningCount = 8, stopCount = 1, problemCount = 1, maintenanceCount = 0)

        // 9. MachineRow
        Text(text = "9. MachineRow", fontWeight = FontWeight.Bold, color = TextPrimary)
        MachineRow(machineName = "Machine 01", status = MachineStatus.RUNNING, production = 100, onClick = {})
        MachineRow(machineName = "Machine 03", status = MachineStatus.STOP, production = 0, problemDescription = "P001: Sensor tidak mendeteksi produk", onClick = {})

        // 10. CalcCard
        Text(text = "10. CalcCard", fontWeight = FontWeight.Bold, color = TextPrimary)
        CalcCard(totalOutput = 880, rejectRate = 3.41, achievement = 85.0)

        // 11. FilterChipRow
        Text(text = "11. FilterChipRow", fontWeight = FontWeight.Bold, color = TextPrimary)
        FilterChipRow(
            chips = listOf("Semua Status", "OPEN", "IN PROGRESS", "RESOLVED"),
            selectedChip = "Semua Status",
            onChipSelected = {},
            onFilterSheetClick = {}
        )

        // 12. FormDropdown, FormDateTime, NumberField
        Text(text = "12. Form Fields", fontWeight = FontWeight.Bold, color = TextPrimary)
        FormDropdown(label = "Line Produksi", items = listOf("Line 01", "Line 02"), selectedItem = "Line 02", onItemSelected = {}, itemLabel = { it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormDateField(label = "Tanggal", value = "2026-11-24", onDateSelected = {}, modifier = Modifier.weight(1f))
            FormTimeField(label = "Jam", value = "10:30", onTimeSelected = {}, modifier = Modifier.weight(1f))
        }
        NumberField(label = "Produksi OK", value = "850", onValueChange = {}, suffix = "unit")

        // 13. Buttons
        Text(text = "13. Buttons", fontWeight = FontWeight.Bold, color = TextPrimary)
        PrimaryButton(text = "Simpan Data Produksi", onClick = {})
        SecondaryButton(text = "Batal", onClick = {})

        // 14. Snackbar
        Text(text = "14. Snackbar", fontWeight = FontWeight.Bold, color = TextPrimary)
        AppSnackbar(message = "Data produksi berhasil disimpan")

        // 15. EmptyState & ErrorState
        Text(text = "15. Empty & Error States", fontWeight = FontWeight.Bold, color = TextPrimary)
        EmptyState(title = "Belum Ada Data", subtitle = "Data produksi belum tersedia untuk shift ini.")
        ErrorState(title = "Tidak Dapat Terhubung", message = "Periksa koneksi jaringan server.", onRetry = {})

        // 16. SkeletonLoader
        Text(text = "16. SkeletonLoader", fontWeight = FontWeight.Bold, color = TextPrimary)
        SkeletonBox(height = 56.dp, radius = 8.dp)

        // 17. BottomNav
        Text(text = "17. BottomNav", fontWeight = FontWeight.Bold, color = TextPrimary)
        BottomNav(currentRoute = "home", onNavigate = {}, role = Role.SUPERVISOR)

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun ComponentsGalleryPreview() {
    MonitoringTheme {
        ComponentsGallery()
    }
}
