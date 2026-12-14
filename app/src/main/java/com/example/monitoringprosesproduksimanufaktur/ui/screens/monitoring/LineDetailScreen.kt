package com.example.monitoringprosesproduksimanufaktur.ui.screens.monitoring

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import com.example.monitoringprosesproduksimanufaktur.data.repo.MachineData
import com.example.monitoringprosesproduksimanufaktur.domain.enums.LineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.MachineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.components.AppTopBar
import com.example.monitoringprosesproduksimanufaktur.ui.components.BottomNav
import com.example.monitoringprosesproduksimanufaktur.ui.components.ErrorState
import com.example.monitoringprosesproduksimanufaktur.ui.components.MachineRow
import com.example.monitoringprosesproduksimanufaktur.ui.components.MachineStatusSummary
import com.example.monitoringprosesproduksimanufaktur.ui.components.NavItem
import com.example.monitoringprosesproduksimanufaktur.ui.components.StatusBadge
import com.example.monitoringprosesproduksimanufaktur.ui.screens.roleselect.RoleMenuBottomSheet
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Warning
import com.example.monitoringprosesproduksimanufaktur.util.Formatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LineDetailScreen(
    lineId: Int,
    role: Role,
    userName: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    onMachineClick: (Int) -> Unit,
    onSwitchRoleRequested: () -> Unit,
    modifier: Modifier = Modifier,
    line: LineData? = FakeRepository.sampleLines.find { it.id == lineId } ?: FakeRepository.sampleLines[1],
    machines: List<MachineData> = FakeRepository.sampleLine02Machines,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {}
) {
    var showRoleMenu by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    if (line == null) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = { AppTopBar(title = "Line $lineId", showBackButton = true, onBackClick = onBack) },
            bottomBar = {
                BottomNav(
                    currentRoute = NavItem.MONITORING.route,
                    role = role,
                    onNavigate = { navItem -> onNavigate(navItem.route) }
                )
            },
            containerColor = Background
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Line tidak ditemukan", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Data line ini tidak tersedia dari server.", color = TextSecondary)
            }
        }
        return
    }

    val runningCount = machines.count { it.status == MachineStatus.RUNNING }
    val stopCount = machines.count { it.status == MachineStatus.STOP }
    val problemCount = machines.count { it.status == MachineStatus.PROBLEM }
    val maintenanceCount = machines.count { it.status == MachineStatus.MAINTENANCE }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = line?.lineName ?: "Line 02",
                subtitle = line?.lineCode ?: "Line $lineId",
                showBackButton = true,
                onBackClick = onBack,
                showAvatar = true,
                onAvatarClick = { showRoleMenu = true }
            )
        },
        bottomBar = {
            BottomNav(
                currentRoute = NavItem.MONITORING.route,
                role = role,
                onNavigate = { navItem -> onNavigate(navItem.route) }
            )
        },
        containerColor = Background
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                isRefreshing = true
                onRetry()
                isRefreshing = false
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (errorMessage != null) {
                ErrorState(
                    title = "Gagal Memuat Data",
                    message = errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(0.dp)) }

                    // Ringkasan Produksi Line Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Surface),
                            border = BorderStroke(1.dp, Outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ringkasan Produksi ${line?.lineName ?: "Line 02"}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary
                                    )
                                    line?.let {
                                        StatusBadge(status = it.status)
                                    }
                                }

                                val progressFraction = ((line?.achievement ?: 82.0) / 100.0).toFloat().coerceIn(0f, 1f)
                                val progressColor = when (line?.status) {
                                    LineStatus.ACHIEVED -> Success
                                    LineStatus.BEHIND_TARGET -> Error
                                    else -> Warning
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LinearProgressIndicator(
                                        progress = { progressFraction },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = progressColor,
                                        trackColor = Outline
                                    )
                                    Text(
                                        text = Formatter.formatPercent(line?.achievement ?: 82.0),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = progressColor
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(text = "Target", fontSize = 11.sp, color = TextSecondary)
                                        Text(
                                            text = "${Formatter.formatNumber(line?.dailyTarget ?: 1000)} unit",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TextPrimary
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(text = "Aktual", fontSize = 11.sp, color = TextSecondary)
                                        Text(
                                            text = "${Formatter.formatNumber(line?.actual ?: 820)} unit",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TextPrimary
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(text = "Gap", fontSize = 11.sp, color = TextSecondary)
                                        val gapVal = line?.gap ?: -180
                                        Text(
                                            text = "${if (gapVal > 0) "+" else ""}${Formatter.formatNumber(gapVal)} unit",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (gapVal >= 0) Success else Error
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // MachineStatusSummary (4 mini cards)
                    item {
                        MachineStatusSummary(
                            runningCount = runningCount,
                            stopCount = stopCount,
                            problemCount = problemCount,
                            maintenanceCount = maintenanceCount
                        )
                    }

                    // Section Title: Daftar Mesin
                    item {
                        Text(
                            text = "Daftar Mesin (${machines.size} Mesin)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    if (machines.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Surface),
                                border = BorderStroke(1.dp, Outline)
                            ) {
                                Text(
                                    "Tidak ada mesin yang tersedia pada ${line?.lineName ?: "line ini"}.",
                                    modifier = Modifier.padding(16.dp),
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    } else {
                        items(machines, key = { it.id }) { machine ->
                            MachineRow(
                                machineName = machine.machineName,
                                status = machine.status,
                                production = machine.production,
                                problemDescription = machine.activeProblemDescription,
                                onClick = { onMachineClick(machine.id) }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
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
fun PreviewLineDetailScreen() {
    MonitoringTheme {
        LineDetailScreen(
            lineId = 2,
            role = Role.SUPERVISOR,
            userName = "Supervisor Dewi",
            onBack = {},
            onNavigate = {},
            onMachineClick = {},
            onSwitchRoleRequested = {}
        )
    }
}
