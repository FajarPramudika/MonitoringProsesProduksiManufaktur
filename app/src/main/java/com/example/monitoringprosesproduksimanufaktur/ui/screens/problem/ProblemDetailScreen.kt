package com.example.monitoringprosesproduksimanufaktur.ui.screens.problem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Image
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.data.repo.FakeRepository
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProblemData
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Permission
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemStatus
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
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Neutral
import com.example.monitoringprosesproduksimanufaktur.ui.theme.NeutralContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProblemDetailScreen(
    problemId: String,
    role: Role,
    userName: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    onSwitchRoleRequested: () -> Unit,
    modifier: Modifier = Modifier,
    initialProblem: ProblemData? = FakeRepository.sampleProblems.find { it.id == problemId } ?: FakeRepository.sampleProblems.first(),
    onStatusUpdated: (newStatus: ProblemStatus) -> Unit = {},
    onDeleted: () -> Unit = {}
) {
    var showRoleMenu by remember { mutableStateOf(false) }
    var currentProblem by remember { mutableStateOf(initialProblem ?: FakeRepository.sampleProblems.first()) }

    var showHandleDialog by remember { mutableStateOf(false) }
    var showResolveDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = "Problem #${currentProblem.id}",
                subtitle = "${currentProblem.lineName} / ${currentProblem.machineName}",
                showBackButton = true,
                onBackClick = onBack,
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Status & Dampak Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, Outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "Status Tiket", fontSize = 11.sp, color = TextSecondary)
                        StatusBadge(status = currentProblem.status)
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "Tingkat Dampak", fontSize = 11.sp, color = TextSecondary)
                        StatusBadge(impact = currentProblem.impact)
                    }
                }
            }

            // Card Details
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, Outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = currentProblem.description,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Lokasi Mesin", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = "${currentProblem.lineName} • ${currentProblem.machineName}",
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Kategori", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = currentProblem.category.displayName,
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Pelapor", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = "${currentProblem.reportedBy} (Operator)",
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Waktu Lapor", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = "24 Nov 2026, ${currentProblem.reportedAt} WIB",
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = Outline)

                    Text(
                        text = "Deskripsi Masalah:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                    Text(
                        text = currentProblem.description,
                        fontSize = 12.sp,
                        color = TextPrimary
                    )
                }
            }

            // Card Foto Bukti
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, Outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NeutralContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = "Foto bukti",
                            tint = TextSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "bukti_sensor_rusak.jpg",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "1,2 MB • Foto Kamera Operator",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "Ketuk untuk memperbesar",
                            fontSize = 11.sp,
                            color = Primary
                        )
                    }
                }
            }

            // Card Timeline Penanganan
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, Outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Riwayat Status Penanganan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    // Step 1: OPEN
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Error)
                            )
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(32.dp)
                                    .background(Outline)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${currentProblem.reportedAt} WIB - OPEN",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Error
                            )
                            Text(
                                text = "Problem dilaporkan oleh ${currentProblem.reportedBy}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    // Step 2: IN PROGRESS
                    val isInProgress = currentProblem.status == ProblemStatus.IN_PROGRESS || currentProblem.status == ProblemStatus.RESOLVED
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(if (isInProgress) Primary else Surface)
                                    .border(2.dp, if (isInProgress) Primary else Outline, CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(32.dp)
                                    .background(Outline)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isInProgress) "08:45 WIB - IN PROGRESS" else "Menunggu Penanganan",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isInProgress) Primary else Neutral
                            )
                            Text(
                                text = if (isInProgress) "Sedang ditangani oleh ${currentProblem.updatedBy ?: "Teknisi"}" else "Tiket belum diambil oleh teknisi jaga",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    // Step 3: RESOLVED
                    val isResolved = currentProblem.status == ProblemStatus.RESOLVED
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(if (isResolved) Success else Surface)
                                    .border(2.dp, if (isResolved) Success else Outline, CircleShape)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isResolved) "${currentProblem.resolvedAt ?: "09:30"} WIB - RESOLVED" else "Selesai Penanganan",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isResolved) Success else Neutral
                            )
                            Text(
                                text = if (isResolved) "Problem dinyatakan selesai dan mesin kembali normal" else "Menunggu konfirmasi perbaikan selesai",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Action Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Teknisi or Supervisor action button
                if (can(role, Permission.UPDATE_PROBLEM)) {
                    if (currentProblem.status == ProblemStatus.OPEN) {
                        PrimaryButton(
                            text = "Mulai Tangani Problem",
                            onClick = { showHandleDialog = true },
                            icon = Icons.Outlined.Build,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (currentProblem.status == ProblemStatus.IN_PROGRESS) {
                        Button(
                            onClick = { showResolveDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Success)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = Surface,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Tandai Selesai",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Surface
                                )
                            }
                        }
                    }
                }

                // Supervisor delete button
                if (can(role, Permission.DELETE_PROBLEM)) {
                    Button(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Surface,
                            contentColor = Error
                        ),
                        border = BorderStroke(1.dp, Error)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = Error,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Hapus Laporan Problem",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Error
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showHandleDialog) {
        ConfirmDialog(
            title = "Mulai Tangani Problem?",
            message = "Status tiket #${currentProblem.id} akan diubah menjadi IN PROGRESS dan dicatat atas nama Anda.",
            confirmText = "Ya, Mulai",
            cancelText = "Batal",
            onConfirm = {
                showHandleDialog = false
                currentProblem = currentProblem.copy(
                    status = ProblemStatus.IN_PROGRESS,
                    updatedBy = userName
                )
                onStatusUpdated(ProblemStatus.IN_PROGRESS)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Status problem diubah ke IN PROGRESS")
                }
            },
            onDismiss = { showHandleDialog = false }
        )
    }

    if (showResolveDialog) {
        ConfirmDialog(
            title = "Tandai Problem Selesai?",
            message = "Perbaikan pada ${currentProblem.machineName} dinyatakan selesai. Status tiket akan menjadi RESOLVED dan mesin kembali beroperasi normal.",
            confirmText = "Ya, Selesai",
            cancelText = "Batal",
            onConfirm = {
                showResolveDialog = false
                currentProblem = currentProblem.copy(
                    status = ProblemStatus.RESOLVED,
                    resolvedAt = "10:30",
                    updatedBy = userName
                )
                onStatusUpdated(ProblemStatus.RESOLVED)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Status problem diubah ke RESOLVED. Mesin kembali normal.")
                }
            },
            onDismiss = { showResolveDialog = false }
        )
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = "Hapus Laporan Problem?",
            message = "Laporan problem #${currentProblem.id} akan dihapus secara permanen dari basis data sistem.",
            confirmText = "Hapus Permanen",
            cancelText = "Batal",
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                onDeleted()
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Laporan problem berhasil dihapus")
                }
            },
            onDismiss = { showDeleteDialog = false }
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
fun PreviewProblemDetailScreen() {
    MonitoringTheme {
        ProblemDetailScreen(
            problemId = "P001",
            role = Role.TECHNICIAN,
            userName = "Teknisi Rudi",
            onBack = {},
            onNavigate = {},
            onSwitchRoleRequested = {}
        )
    }
}
