package com.example.monitoringprosesproduksimanufaktur.ui.screens.problem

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.components.AppTopBar
import com.example.monitoringprosesproduksimanufaktur.ui.components.BottomNav
import com.example.monitoringprosesproduksimanufaktur.ui.components.EmptyState
import com.example.monitoringprosesproduksimanufaktur.ui.components.NavItem
import com.example.monitoringprosesproduksimanufaktur.ui.components.PrimaryButton
import com.example.monitoringprosesproduksimanufaktur.ui.components.StatusBadge
import com.example.monitoringprosesproduksimanufaktur.ui.screens.roleselect.RoleMenuBottomSheet
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Neutral
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.PrimaryContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProblemListScreen(
    role: Role,
    userName: String,
    onNavigate: (String) -> Unit,
    onProblemClick: (String) -> Unit,
    onLaporClick: () -> Unit,
    onSwitchRoleRequested: () -> Unit,
    modifier: Modifier = Modifier,
    problems: List<ProblemData> = FakeRepository.sampleProblems,
    lines: List<LineData> = FakeRepository.sampleLines
) {
    var showRoleMenu by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var selectedStatusFilter by remember { mutableStateOf<ProblemStatus?>(null) }
    val statusChoices: List<ProblemStatus?> = listOf(null) + ProblemStatus.values().toList()
    var selectedLineFilter by remember { mutableStateOf<Int?>(null) }
    val activeFilterCount = (if (selectedLineFilter != null) 1 else 0) + (if (selectedStatusFilter != null) 1 else 0)

    val filteredProblems = problems.filter { problem ->
        val matchStatus = selectedStatusFilter == null || problem.status == selectedStatusFilter
        val matchLine = selectedLineFilter == null || problem.lineId == selectedLineFilter
        matchStatus && matchLine
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = "Daftar Problem",
                onAvatarClick = { showRoleMenu = true }
            )
        },
        bottomBar = {
            BottomNav(
                currentRoute = NavItem.PROBLEM.route,
                role = role,
                onNavigate = { navItem -> onNavigate(navItem.route) }
            )
        },
        floatingActionButton = {
            if (role in setOf(Role.OPERATOR, Role.LEADER, Role.ADMIN)) FloatingActionButton(
                onClick = onLaporClick,
                containerColor = Primary,
                contentColor = Surface,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Lapor Problem"
                )
            }
        },
        containerColor = Background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Filter Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Surface,
                shadowElevation = 0.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Filter sheet trigger chip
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
                                    fontWeight = FontWeight.Medium
                                )
                                if (activeFilterCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(Primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = activeFilterCount.toString(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Surface
                                        )
                                    }
                                }
                            }
                        }

                        // Status filter chip
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Surface,
                            border = BorderStroke(1.dp, Outline),
                            modifier = Modifier
                                .height(32.dp)
                                .clickable {
                                    val index = statusChoices.indexOf(selectedStatusFilter)
                                    selectedStatusFilter = statusChoices[(index + 1) % statusChoices.size]
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = selectedStatusFilter?.name ?: "Semua Status",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                                Icon(
                                    imageVector = Icons.Outlined.ArrowDropDown,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Line filter chip
                        if (selectedLineFilter != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Surface,
                                border = BorderStroke(1.dp, Outline),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = lines.firstOrNull { it.id == selectedLineFilter }?.lineName ?: "Line $selectedLineFilter",
                                        fontSize = 11.sp,
                                        color = Primary,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Hapus filter line",
                                        tint = Primary,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { selectedLineFilter = null }
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = Outline)
                }
            }

            // List of Problem Cards
            if (filteredProblems.isEmpty()) {
                EmptyState(
                    title = "Tidak Ada Problem",
                    subtitle = "Tidak ada laporan problem yang sesuai dengan kriteria filter.",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }

                    items(filteredProblems, key = { it.id }) { problem ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onProblemClick(problem.id) },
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
                                        Text(
                                            text = "•",
                                            fontSize = 12.sp,
                                            color = Neutral
                                        )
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
                                Text(
                                    text = buildString {
                                        append("Pelapor: ${problem.reportedBy}")
                                        problem.resolvedBy?.let { append("  •  Teknisi: $it") }
                                        problem.approvedBy?.let { append("  •  Verifikator: $it") }
                                    },
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                                problem.approvalNote?.takeIf { it.isNotBlank() }?.let {
                                    Surface(color = PrimaryContainer, shape = RoundedCornerShape(8.dp)) {
                                        Text("Catatan: $it", Modifier.fillMaxWidth().padding(8.dp), fontSize = 11.sp, color = TextPrimary)
                                    }
                                }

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

                    item { Spacer(modifier = Modifier.height(80.dp)) }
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
                    text = "Filter Problem",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(text = "Status Problem", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProblemStatus.values().forEach { st ->
                        val isSelected = selectedStatusFilter == st
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) PrimaryContainer else Surface,
                            border = BorderStroke(1.dp, if (isSelected) Primary else Outline),
                            modifier = Modifier
                                .height(32.dp)
                                .clickable {
                                    selectedStatusFilter = if (isSelected) null else st
                                }
                        ) {
                            Text(
                                text = st.name,
                                fontSize = 11.sp,
                                color = if (isSelected) Primary else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Text(text = "Pilih Line", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    lines.forEach { line ->
                        val isSelected = selectedLineFilter == line.id
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) PrimaryContainer else Surface,
                            border = BorderStroke(1.dp, if (isSelected) Primary else Outline),
                            modifier = Modifier
                                .height(32.dp)
                                .clickable {
                                    selectedLineFilter = if (isSelected) null else line.id
                                }
                        ) {
                            Text(
                                text = line.lineName,
                                fontSize = 11.sp,
                                color = if (isSelected) Primary else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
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
fun PreviewProblemListScreen() {
    MonitoringTheme {
        ProblemListScreen(
            role = Role.SUPERVISOR,
            userName = "Supervisor Dewi",
            onNavigate = {},
            onProblemClick = {},
            onLaporClick = {},
            onSwitchRoleRequested = {}
        )
    }
}
