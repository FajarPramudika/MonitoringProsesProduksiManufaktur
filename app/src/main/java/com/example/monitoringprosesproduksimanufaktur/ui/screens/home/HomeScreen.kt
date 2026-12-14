package com.example.monitoringprosesproduksimanufaktur.ui.screens.home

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Factory
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.example.monitoringprosesproduksimanufaktur.data.repo.DashboardSummary
import com.example.monitoringprosesproduksimanufaktur.data.repo.FakeRepository
import com.example.monitoringprosesproduksimanufaktur.data.repo.LineData
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProblemData
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProductionRecordData
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.components.AppTopBar
import com.example.monitoringprosesproduksimanufaktur.ui.components.BottomNav
import com.example.monitoringprosesproduksimanufaktur.ui.components.ErrorState
import com.example.monitoringprosesproduksimanufaktur.ui.components.FilterChipRow
import com.example.monitoringprosesproduksimanufaktur.ui.components.KpiCard
import com.example.monitoringprosesproduksimanufaktur.ui.components.LineRow
import com.example.monitoringprosesproduksimanufaktur.ui.components.NavItem
import com.example.monitoringprosesproduksimanufaktur.ui.components.PrimaryButton
import com.example.monitoringprosesproduksimanufaktur.ui.components.RoleBadge
import com.example.monitoringprosesproduksimanufaktur.ui.components.SecondaryButton
import com.example.monitoringprosesproduksimanufaktur.ui.components.SkeletonDashboard
import com.example.monitoringprosesproduksimanufaktur.ui.components.StatusBadge
import com.example.monitoringprosesproduksimanufaktur.ui.screens.roleselect.RoleMenuBottomSheet
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Info
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.NeutralContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.PrimaryContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Warning
import com.example.monitoringprosesproduksimanufaktur.ui.theme.WarningContainer
import com.example.monitoringprosesproduksimanufaktur.util.Formatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    role: Role,
    userName: String,
    onNavigate: (String) -> Unit,
    onSwitchRoleRequested: () -> Unit,
    modifier: Modifier = Modifier,
    summary: DashboardSummary = DashboardSummary(),
    lines: List<LineData> = FakeRepository.sampleLines,
    problems: List<ProblemData> = FakeRepository.sampleProblems,
    records: List<ProductionRecordData> = FakeRepository.sampleProductionRecords,
    isLoading: Boolean = false,
    isOffline: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onOpenApiConfig: () -> Unit = {}
) {
    var showRoleSheet by remember { mutableStateOf(false) }
    var selectedFilterDate by remember { mutableStateOf("Hari ini") }
    var isRefreshing by remember { mutableStateOf(false) }

    if (showRoleSheet) {
        RoleMenuBottomSheet(
            role = role,
            userName = userName,
            onSwitchRoleClick = {
                showRoleSheet = false
                onSwitchRoleRequested()
            },
            onDismiss = { showRoleSheet = false },
            onOpenApiConfig = {
                showRoleSheet = false
                onOpenApiConfig()
            }
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Dashboard",
                subtitle = Formatter.formatDateHeader(),
                showAvatar = true,
                onAvatarClick = { showRoleSheet = true }
            )
        },
        bottomBar = {
            BottomNav(
                currentRoute = NavItem.BERANDA.route,
                onNavigate = { item -> onNavigate(item.route) },
                role = role
            )
        },
        containerColor = Background,
        modifier = modifier
    ) { paddingValues ->
        if (isLoading) {
            SkeletonDashboard(modifier = Modifier.padding(paddingValues))
        } else if (!errorMessage.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                ErrorState(
                    title = "Terjadi Kesalahan",
                    message = errorMessage,
                    onRetry = onRetry
                )
            }
        } else {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    isRefreshing = true
                    onRetry()
                    isRefreshing = false
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(userName.ifBlank { role.displayName }, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        RoleBadge(roleName = role.displayName)
                    }
                    if (role == Role.SUPERVISOR && summary.pendingApproval > 0) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable { onNavigate("problems") },
                            colors = CardDefaults.cardColors(containerColor = WarningContainer),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Warning, contentDescription = null, tint = Warning)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("${summary.pendingApproval} masalah menunggu verifikasi", fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text("Ketuk untuk membuka antrean approval", fontSize = 12.sp, color = TextSecondary)
                                }
                            }
                        }
                    }
                    if (role == Role.ADMIN) {
                        Button(onClick = { onNavigate("users") }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                            Text("Kelola Akun Pengguna")
                        }
                    }
                    // Offline banner
                    if (isOffline) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenApiConfig() }
                                .background(NeutralContainer)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudOff,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Data terakhir diperbarui pukul ${Formatter.formatTimeNow()} (Ketuk untuk atur API)",
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Content per Role
                    when (role) {
                        Role.OPERATOR -> OperatorHomeContent(
                            userName = userName,
                            summary = summary,
                            records = records,
                            onInputProduksiClick = { onNavigate("input_production") },
                            onLaporProblemClick = { onNavigate("report_problem") }
                        )

                        Role.TECHNICIAN -> TechnicianHomeContent(
                            summary = summary,
                            problems = problems,
                            lines = lines,
                            onLineClick = { lineId -> onNavigate("line_detail/$lineId") },
                            onProblemClick = { problemId -> onNavigate("problem_detail/$problemId") },
                            onSeeAllProblems = { onNavigate("problems") }
                        )

                        Role.LEADER, Role.SUPERVISOR, Role.ADMIN -> StandardHomeContent(
                            summary = summary,
                            lines = lines,
                            problems = problems,
                            selectedDate = selectedFilterDate,
                            onDateSelected = { selectedFilterDate = it },
                            onLineClick = { lineId -> onNavigate("line_detail/$lineId") },
                            onProblemClick = { problemId -> onNavigate("problem_detail/$problemId") },
                            onSeeAllProblems = { onNavigate("problems") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StandardHomeContent(
    summary: DashboardSummary,
    lines: List<LineData>,
    problems: List<ProblemData>,
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    onLineClick: (Int) -> Unit,
    onProblemClick: (String) -> Unit,
    onSeeAllProblems: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Filter Chip Row
        FilterChipRow(
            chips = listOf("Hari ini", "Kemarin", "Pekan ini"),
            selectedChip = selectedDate,
            onChipSelected = onDateSelected
        )

        // KPI Grid 2x2
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiCard(
                label = "Produksi Hari ini",
                value = Formatter.formatNumber(summary.productionToday),
                subtitle = "Target ${Formatter.formatNumber(summary.targetTotal)} unit",
                icon = Icons.Outlined.Factory,
                modifier = Modifier.weight(1f)
            )
            KpiCard(
                label = "Target Total",
                value = Formatter.formatNumber(summary.targetTotal),
                subtitle = "${summary.totalLines} Line Produksi",
                icon = Icons.Outlined.CheckCircle,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiCard(
                label = "Achievement",
                value = Formatter.formatPercent(summary.achievement),
                subtitle = "Target ${Formatter.formatNumber(summary.targetTotal)}",
                icon = Icons.Outlined.TrendingUp,
                valueColor = if (summary.achievement >= 100.0) Success else Warning,
                modifier = Modifier.weight(1f)
            )
            KpiCard(
                label = "Problem Aktif",
                value = summary.activeProblems.toString(),
                subtitle = "L02: 2, L04: 1, L05: 1, L09: 1",
                icon = Icons.Outlined.Warning,
                valueColor = Warning,
                modifier = Modifier.weight(1f)
            )
        }

        // Summary Bar 4 hitungan
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Surface),
            border = BorderStroke(1.dp, Outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "10", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                    Text(text = "Total Line", fontSize = 10.sp, color = TextSecondary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "100", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                    Text(text = "Total Mesin", fontSize = 10.sp, color = TextSecondary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = summary.normalLines.toString(), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Success)
                    Text(text = "Line Normal", fontSize = 10.sp, color = TextSecondary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = summary.problemLines.toString(), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Error)
                    Text(text = "Line Bermasalah", fontSize = 10.sp, color = TextSecondary)
                }
            }
        }

        // Section Per Line
        Text(
            text = "Per Line",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Surface),
            border = BorderStroke(1.dp, Outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                lines.forEach { line ->
                    LineRow(
                        lineName = line.lineName,
                        actual = line.actual,
                        target = line.dailyTarget,
                        achievement = line.achievement,
                        problemCount = line.problemCount,
                        onClick = { onLineClick(line.id) }
                    )
                }
            }
        }

        // Section Problem Aktif
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Problem Aktif",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            TextButton(onClick = onSeeAllProblems) {
                Text(text = "Lihat Semua", color = Primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            problems.take(3).forEach { prob ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    border = BorderStroke(1.dp, Outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onProblemClick(prob.id) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${prob.id} · ${prob.lineName} - ${prob.machineName}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            StatusBadge(status = prob.status)
                        }
                        Text(
                            text = prob.description,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatusBadge(impact = prob.impact)
                            Text(
                                text = "Lapor: ${prob.reportedAt} (${prob.reportedBy})",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TechnicianHomeContent(
    summary: DashboardSummary,
    problems: List<ProblemData>,
    lines: List<LineData>,
    onLineClick: (Int) -> Unit,
    onProblemClick: (String) -> Unit,
    onSeeAllProblems: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Priority Problems first
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Problem Mesin Membutuhkan Penanganan",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            TextButton(onClick = onSeeAllProblems) {
                Text(text = "Semua", color = Primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            problems.forEach { prob ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    border = BorderStroke(1.dp, Outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onProblemClick(prob.id) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${prob.id} · ${prob.lineName} - ${prob.machineName}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            StatusBadge(status = prob.status)
                        }
                        Text(
                            text = prob.description,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(impact = prob.impact)
                            Text(
                                text = "Lapor: ${prob.reportedAt}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Summary KPI
        Text(
            text = "Kondisi Produksi Keseluruhan",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiCard(
                label = "Produksi Hari ini",
                value = Formatter.formatNumber(summary.productionToday),
                subtitle = "Target 10.000 unit",
                modifier = Modifier.weight(1f)
            )
            KpiCard(
                label = "Problem Aktif",
                value = summary.activeProblems.toString(),
                subtitle = "Perlu penanganan",
                valueColor = Warning,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun OperatorHomeContent(
    userName: String,
    summary: DashboardSummary,
    records: List<ProductionRecordData>,
    onInputProduksiClick: () -> Unit,
    onLaporProblemClick: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Operator header
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PrimaryContainer),
            border = BorderStroke(1.dp, Outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Selamat bertugas, $userName",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Primary
                )
                Text(
                    text = "Shift 1 · Lini Produksi Aktif",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        // Quick action buttons
        Text(
            text = "Aksi Cepat",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, Outline),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onInputProduksiClick() }
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = "Input Produksi",
                            tint = Primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Input Produksi",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, Outline),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onLaporProblemClick() }
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NeutralContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ReportProblem,
                            contentDescription = "Lapor Problem",
                            tint = Error,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Lapor Problem",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        }

        // Section Kiriman Saya
        Text(
            text = "Kiriman Saya Hari Ini",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Surface),
            border = BorderStroke(1.dp, Outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                records.take(4).forEach { rec ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${rec.lineName} - ${rec.machineName ?: "Semua Mesin"}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "OK: ${rec.productionOk} · Reject: ${rec.rejectQty} (${Formatter.formatPercentTwoDecimals(rec.rejectRate)})",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = rec.productionTime,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = Outline)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun HomeScreenPreview() {
    MonitoringTheme {
        HomeScreen(
            role = Role.SUPERVISOR,
            userName = "Supervisor Dewi",
            onNavigate = {},
            onSwitchRoleRequested = {}
        )
    }
}
