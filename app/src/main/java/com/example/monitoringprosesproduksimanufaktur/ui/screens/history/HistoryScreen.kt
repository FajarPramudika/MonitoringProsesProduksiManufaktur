package com.example.monitoringprosesproduksimanufaktur.ui.screens.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.data.repo.FakeRepository
import com.example.monitoringprosesproduksimanufaktur.data.repo.LineData
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProblemData
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProductionRecordData
import com.example.monitoringprosesproduksimanufaktur.domain.enums.LineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.components.AppTopBar
import com.example.monitoringprosesproduksimanufaktur.ui.components.BottomNav
import com.example.monitoringprosesproduksimanufaktur.ui.components.EmptyState
import com.example.monitoringprosesproduksimanufaktur.ui.components.NavItem
import com.example.monitoringprosesproduksimanufaktur.ui.components.PrimaryButton
import com.example.monitoringprosesproduksimanufaktur.ui.components.StatusBadge
import com.example.monitoringprosesproduksimanufaktur.ui.screens.roleselect.RoleMenuBottomSheet
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Neutral
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.PrimaryContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Warning
import com.example.monitoringprosesproduksimanufaktur.util.Formatter
import kotlinx.coroutines.launch
import java.time.LocalDate

private fun isWithinHistoryPeriod(dateValue: String?, period: String?): Boolean {
    if (period == null) return true
    val date = runCatching { LocalDate.parse(dateValue?.take(10)) }.getOrNull() ?: return false
    val today = LocalDate.now()
    return when (period) {
        "Hari Ini" -> date == today
        "7 Hari Terakhir" -> !date.isBefore(today.minusDays(6)) && !date.isAfter(today)
        "30 Hari Terakhir" -> !date.isBefore(today.minusDays(29)) && !date.isAfter(today)
        else -> true
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    role: Role,
    userName: String,
    onNavigate: (String) -> Unit,
    onSwitchRoleRequested: () -> Unit,
    modifier: Modifier = Modifier,
    initialTab: Int = if (role == Role.TECHNICIAN) 1 else 0, // 0: Produksi, 1: Problem
    records: List<ProductionRecordData> = FakeRepository.sampleProductionRecords,
    problems: List<ProblemData> = FakeRepository.sampleProblems,
    lines: List<LineData> = FakeRepository.sampleLines
) {
    var showRoleMenu by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var selectedPeriod by remember { mutableStateOf<String?>(null) }
    var selectedLineId by remember { mutableStateOf<Int?>(null) }

    var currentPage by remember { mutableIntStateOf(1) }
    val pageSize = 10
    val filteredRecords = records.filter { record ->
        (selectedLineId == null || record.lineId == selectedLineId) && isWithinHistoryPeriod(record.productionDate, selectedPeriod)
    }
    val filteredProblems = problems.filter { problem ->
        (selectedLineId == null || problem.lineId == selectedLineId) && isWithinHistoryPeriod(problem.reportedDate, selectedPeriod)
    }
    val totalPages = ((filteredRecords.size + pageSize - 1) / pageSize).coerceAtLeast(1)
    val pageRecords = filteredRecords.drop((currentPage - 1) * pageSize).take(pageSize)

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = "Riwayat",
                onAvatarClick = { showRoleMenu = true }
            )
        },
        bottomBar = {
            BottomNav(
                currentRoute = NavItem.RIWAYAT.route,
                role = role,
                onNavigate = { navItem -> onNavigate(navItem.route) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // TabsBar (Produksi vs Problem)
            // (If role is Teknisi, PRD states primary focus on Problem)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Surface,
                shadowElevation = 0.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        // Tab Produksi
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = 0; currentPage = 1 }
                                .padding(top = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Produksi",
                                fontSize = 14.sp,
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == 0) Primary else TextSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(if (selectedTab == 0) Primary else Surface)
                            )
                        }

                        // Tab Problem
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = 1; currentPage = 1 }
                                .padding(top = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Problem",
                                fontSize = 14.sp,
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == 1) Primary else TextSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(if (selectedTab == 1) Primary else Surface)
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = Outline)
                }
            }

            // ActiveFilters Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Surface,
                shadowElevation = 0.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PrimaryContainer,
                            modifier = Modifier
                                .height(32.dp)
                                .clickable { showFilterSheet = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Filter",
                                    fontSize = 11.sp,
                                    color = Primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selectedPeriod != null) PrimaryContainer else Surface,
                            border = BorderStroke(1.dp, Outline),
                            modifier = Modifier.height(32.dp).clickable {
                                selectedPeriod = null
                                currentPage = 1
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = selectedPeriod ?: "Semua Waktu",
                                    fontSize = 11.sp,
                                    color = if (selectedPeriod != null) Primary else TextPrimary
                                )
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = null,
                                    tint = if (selectedPeriod != null) Primary else TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selectedLineId != null) PrimaryContainer else Surface,
                            border = BorderStroke(1.dp, Outline),
                            modifier = Modifier.height(32.dp).clickable {
                                selectedLineId = null
                                currentPage = 1
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = lines.firstOrNull { it.id == selectedLineId }?.lineName ?: "Semua Line",
                                    fontSize = 11.sp,
                                    color = if (selectedLineId != null) Primary else TextSecondary
                                )
                                Icon(
                                    imageVector = Icons.Outlined.ArrowDropDown,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = Outline)
                }
            }

            // List Content
            if (selectedTab == 0) {
                // PRODUKSI HISTORY
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }

                    if (pageRecords.isEmpty()) {
                        item {
                            EmptyState(
                                title = "Belum Ada Riwayat Produksi",
                                subtitle = "Data akan muncul sesuai filter yang dipilih.",
                                modifier = Modifier.fillMaxWidth().height(220.dp)
                            )
                        }
                    }

                    items(pageRecords, key = { it.id }) { record ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Surface),
                            border = BorderStroke(1.dp, Outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = record.productionDate,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(text = "•", fontSize = 12.sp, color = Neutral)
                                        Text(
                                            text = "Shift ${record.shift}",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    StatusBadge(status = LineStatus.ON_PROGRESS)
                                }

                                Text(
                                    text = "${record.lineName} • ${record.machineName ?: "Semua Mesin"}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Primary
                                )

                                // Metrics Box
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Background,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(text = "OK", fontSize = 10.sp, color = TextSecondary)
                                            Text(
                                                text = "${record.productionOk}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Success
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(text = "Reject", fontSize = 10.sp, color = TextSecondary)
                                            Text(
                                                text = "${record.rejectQty}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Warning
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(text = "Total", fontSize = 10.sp, color = TextSecondary)
                                            Text(
                                                text = "${record.totalOutput}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(text = "Reject Rate", fontSize = 10.sp, color = TextSecondary)
                                            Text(
                                                text = Formatter.formatPercent(record.rejectRate),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (record.rejectRate > 5.0) Error else TextSecondary
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Operator: ${record.operatorName}",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "${record.productionTime} WIB",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Pagination row
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { if (currentPage > 1) currentPage-- },
                                enabled = currentPage > 1,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowLeft,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("Sebelumnya", fontSize = 12.sp)
                            }
                            Text(
                                text = "Halaman $currentPage dari $totalPages",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                            OutlinedButton(
                                onClick = { if (currentPage < totalPages) currentPage++ },
                                enabled = currentPage < totalPages,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Berikutnya", fontSize = 12.sp)
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            } else {
                // PROBLEM HISTORY
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }

                    if (filteredProblems.isEmpty()) {
                        item {
                            EmptyState(
                                title = "Belum Ada Riwayat Problem",
                                subtitle = "Tidak ada laporan pada rentang waktu dan line yang dipilih.",
                                modifier = Modifier.fillMaxWidth().height(220.dp)
                            )
                        }
                    }

                    items(filteredProblems, key = { it.id }) { problem ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Surface),
                            border = BorderStroke(1.dp, Outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = problem.id,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Primary
                                        )
                                        Text(text = "•", fontSize = 12.sp, color = Neutral)
                                        Text(
                                            text = "${problem.lineName} / ${problem.machineName}",
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    StatusBadge(status = problem.status)
                                }

                                Text(
                                    text = problem.description,
                                    fontSize = 13.sp,
                                    color = TextPrimary
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(impact = problem.impact)
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Schedule,
                                            contentDescription = null,
                                            tint = TextSecondary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "${problem.reportedAt} WIB",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Filter Riwayat",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(text = "Rentang Waktu", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                val periodOptions = listOf<String?>(null, "Hari Ini", "7 Hari Terakhir", "30 Hari Terakhir")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    periodOptions.chunked(2).forEach { periodRow ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            periodRow.forEach { period ->
                                val selected = selectedPeriod == period
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) PrimaryContainer else Surface,
                                    border = BorderStroke(1.dp, if (selected) Primary else Outline),
                                    modifier = Modifier.weight(1f).height(38.dp).clickable {
                                        selectedPeriod = period
                                        currentPage = 1
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = period ?: "Semua Waktu",
                                            fontSize = 11.sp,
                                            color = if (selected) Primary else TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text(text = "Line Produksi", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                val lineOptions = listOf<Pair<Int?, String>>(null to "Semua Line") + lines.map { it.id to it.lineName }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    lineOptions.chunked(3).forEach { lineRow ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            lineRow.forEach { (lineId, label) ->
                                val selected = selectedLineId == lineId
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) PrimaryContainer else Surface,
                                    border = BorderStroke(1.dp, if (selected) Primary else Outline),
                                    modifier = Modifier.weight(1f).height(38.dp).clickable {
                                        selectedLineId = lineId
                                        currentPage = 1
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            color = if (selected) Primary else TextSecondary
                                        )
                                    }
                                }
                            }
                            repeat(3 - lineRow.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }

                PrimaryButton(
                    text = "Terapkan Filter",
                    onClick = { showFilterSheet = false },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showRoleMenu) {
        RoleMenuBottomSheet(
            role = role,
            userName = userName,
            onDismiss = { showRoleMenu = false },
            onSwitchRoleClick = {
                showRoleMenu = false
                onSwitchRoleRequested()
            }
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
fun PreviewHistoryScreen() {
    MonitoringTheme {
        HistoryScreen(
            role = Role.SUPERVISOR,
            userName = "Supervisor Dewi",
            onNavigate = {},
            onSwitchRoleRequested = {}
        )
    }
}
