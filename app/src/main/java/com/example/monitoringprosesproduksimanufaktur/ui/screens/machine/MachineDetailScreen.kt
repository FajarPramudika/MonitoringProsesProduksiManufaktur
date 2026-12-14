package com.example.monitoringprosesproduksimanufaktur.ui.screens.machine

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.data.repo.FakeRepository
import com.example.monitoringprosesproduksimanufaktur.data.repo.MachineData
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProblemData
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient
import com.example.monitoringprosesproduksimanufaktur.domain.enums.MachineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Permission
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.domain.enums.can
import com.example.monitoringprosesproduksimanufaktur.ui.components.AppTopBar
import com.example.monitoringprosesproduksimanufaktur.ui.components.BottomNav
import com.example.monitoringprosesproduksimanufaktur.ui.components.ConfirmDialog
import com.example.monitoringprosesproduksimanufaktur.ui.components.NavItem
import com.example.monitoringprosesproduksimanufaktur.ui.components.PrimaryButton
import com.example.monitoringprosesproduksimanufaktur.ui.components.StatusBadge
import com.example.monitoringprosesproduksimanufaktur.ui.screens.roleselect.RoleMenuBottomSheet
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.ErrorContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Neutral
import com.example.monitoringprosesproduksimanufaktur.ui.theme.NeutralContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.SuccessContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Warning
import com.example.monitoringprosesproduksimanufaktur.ui.theme.WarningContainer
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MachineDetailScreen(
    machineId: Int,
    role: Role,
    userName: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    onLaporProblem: (lineId: Int, machineId: Int) -> Unit,
    onSwitchRoleRequested: () -> Unit,
    modifier: Modifier = Modifier,
    machine: MachineData? = FakeRepository.sampleLine02Machines.find { it.id == machineId } ?: FakeRepository.sampleLine02Machines[2],
    activeProblem: ProblemData? = FakeRepository.sampleProblems.find { it.machineId == machineId },
    onSetMaintenance: suspend () -> Result<String> = { Result.failure(IllegalStateException("Perubahan status mesin belum tersedia.")) }
) {
    var showRoleMenu by remember { mutableStateOf(false) }
    var showMaintenanceDialog by remember { mutableStateOf(false) }
    var evidenceLoadFailed by remember(activeProblem?.photoUrl) { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    if (machine == null) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = { AppTopBar(title = "Detail Mesin", showBackButton = true, onBackClick = onBack) },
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
                Text("Mesin tidak ditemukan", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Data mesin ini tidak tersedia dari server.", color = TextSecondary)
            }
        }
        return
    }

    val currentMachine = checkNotNull(machine)
    val mStatus = currentMachine.status

    val statusColor = when (mStatus) {
        MachineStatus.RUNNING -> Success
        MachineStatus.STOP -> Error
        MachineStatus.PROBLEM -> Warning
        MachineStatus.MAINTENANCE -> Neutral
    }
    val statusContainer = when (mStatus) {
        MachineStatus.RUNNING -> SuccessContainer
        MachineStatus.STOP -> ErrorContainer
        MachineStatus.PROBLEM -> WarningContainer
        MachineStatus.MAINTENANCE -> NeutralContainer
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = "Detail Mesin",
                subtitle = "${currentMachine.machineName} - Line ${String.format("%02d", currentMachine.lineId)}",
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Machine Overview Card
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(statusContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (mStatus) {
                                    MachineStatus.RUNNING -> Icons.Outlined.PlayCircle
                                    MachineStatus.STOP -> Icons.Outlined.StopCircle
                                    MachineStatus.PROBLEM -> Icons.Outlined.Warning
                                    MachineStatus.MAINTENANCE -> Icons.Outlined.Build
                                },
                                contentDescription = mStatus.name,
                                tint = statusColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = currentMachine.machineName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Line ${String.format("%02d", currentMachine.lineId)}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    // Large Status Pill
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp),
                        shape = RoundedCornerShape(19.dp),
                        color = statusContainer
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (mStatus) {
                                    MachineStatus.RUNNING -> Icons.Outlined.PlayCircle
                                    MachineStatus.STOP -> Icons.Outlined.StopCircle
                                    MachineStatus.PROBLEM -> Icons.Outlined.Warning
                                    MachineStatus.MAINTENANCE -> Icons.Outlined.Build
                                },
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "STATUS: ${mStatus.displayName}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                        }
                    }

                    // Metrics Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(text = "Produksi Hari ini", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = "${currentMachine.production} unit",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (currentMachine.production == 0) Error else TextPrimary
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(text = "Lini", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = "Line ${String.format("%02d", currentMachine.lineId)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Problem Aktif Card (if active)
            activeProblem?.let { problem ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    border = BorderStroke(1.dp, Error)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Icon(
                                    imageVector = Icons.Outlined.Error,
                                    contentDescription = "Problem",
                                    tint = Error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Problem Aktif",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Error
                                )
                            }
                            Text(
                                text = "${problem.reportedDate ?: "Tanggal tidak tersedia"}, ${problem.reportedAt}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        // Tags Row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(status = problem.status)
                            StatusBadge(impact = problem.impact)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = NeutralContainer,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Text(
                                    text = problem.category.displayName,
                                    fontSize = 10.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        // Description
                        Text(
                            text = problem.description,
                            fontSize = 13.sp,
                            color = TextPrimary
                        )

                        // Reporter Row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Pelapor: ${problem.reportedBy}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        val photoUrl = ApiClient.resolveMediaUrl(problem.photoUrl)
                        if (photoUrl == null) {
                            Text("Tidak ada foto bukti yang dilampirkan.", fontSize = 11.sp, color = TextSecondary)
                        } else if (evidenceLoadFailed) {
                            Text("Foto bukti gagal dimuat dari server.", fontSize = 11.sp, color = Error)
                        } else {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "Foto bukti kerusakan",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(8.dp)),
                                onError = { evidenceLoadFailed = true }
                            )
                        }
                    }
                }
            }

            // Action Buttons Box
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Button Lapor Problem (Available for everyone)
                PrimaryButton(
                    text = "Lapor Problem",
                    onClick = { onLaporProblem(currentMachine.lineId, currentMachine.id) },
                    icon = Icons.Outlined.Warning,
                    modifier = Modifier.fillMaxWidth()
                )

                // Button Maintenance (Only for Teknisi / Supervisor)
                if (can(role, Permission.SET_MAINTENANCE)) {
                    Button(
                        onClick = { showMaintenanceDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarningContainer,
                            contentColor = Warning
                        ),
                        border = BorderStroke(1.dp, Warning)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Build,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (mStatus == MachineStatus.MAINTENANCE) "Kembalikan ke Operasional" else "Ubah ke Maintenance",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showMaintenanceDialog) {
        ConfirmDialog(
            title = if (mStatus == MachineStatus.MAINTENANCE) "Selesaikan Maintenance?" else "Ubah Status ke Maintenance?",
            message = if (mStatus == MachineStatus.MAINTENANCE)
                "Mesin akan dikembalikan ke status operasional otomatis berdasarkan problem yang aktif."
            else
                "Mesin akan ditandai dalam kondisi perawatan/perbaikan dan waktu henti akan mulai dicatat.",
            confirmText = "Ya, Lanjutkan",
            cancelText = "Batal",
            onConfirm = {
                showMaintenanceDialog = false
                coroutineScope.launch {
                    val result = onSetMaintenance()
                    if (result.isSuccess) snackbarHostState.showSnackbar(result.getOrThrow())
                    else snackbarHostState.showSnackbar(result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui status mesin.")
                }
            },
            onDismiss = { showMaintenanceDialog = false }
        )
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
fun PreviewMachineDetailScreen() {
    MonitoringTheme {
        MachineDetailScreen(
            machineId = 3,
            role = Role.TECHNICIAN,
            userName = "Teknisi Rudi",
            onBack = {},
            onNavigate = {},
            onLaporProblem = { _, _ -> },
            onSwitchRoleRequested = {}
        )
    }
}
