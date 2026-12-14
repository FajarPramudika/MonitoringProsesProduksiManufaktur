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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient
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
import com.example.monitoringprosesproduksimanufaktur.ui.components.mesTextFieldColors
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
import coil.compose.AsyncImage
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
    onStatusUpdated: suspend (newStatus: ProblemStatus) -> Result<String> = { Result.failure(IllegalStateException("Perubahan status belum tersedia.")) },
    onResolveRequested: suspend () -> Result<String> = { Result.failure(IllegalStateException("Pengajuan penyelesaian belum tersedia.")) },
    onApprovalRequested: suspend (action: String, note: String) -> Result<String> = { _, _ -> Result.failure(IllegalStateException("Persetujuan problem belum tersedia.")) },
    onDeleted: suspend () -> Result<String> = { Result.failure(IllegalStateException("Penghapusan problem belum tersedia.")) }
) {
    var showRoleMenu by remember { mutableStateOf(false) }
    var currentProblemState by remember(problemId) { mutableStateOf(initialProblem) }
    LaunchedEffect(initialProblem) {
        if (initialProblem != null) currentProblemState = initialProblem
    }
    var showPhotoDialog by remember { mutableStateOf(false) }
    var photoLoadFailed by remember(initialProblem?.photoUrl) { mutableStateOf(false) }

    var showHandleDialog by remember { mutableStateOf(false) }
    var showResolveDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showApprovalDialog by remember { mutableStateOf(false) }
    var approvalNote by remember { mutableStateOf("") }
    var approvalError by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    if (currentProblemState == null) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                AppTopBar(title = "Problem #$problemId", showBackButton = true, onBackClick = onBack)
            },
            bottomBar = {
                BottomNav(
                    currentRoute = NavItem.PROBLEM.route,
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
                Text("Problem tidak ditemukan", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Data problem ini tidak tersedia dari server.", color = TextSecondary)
            }
        }
        return
    }
    val currentProblem = currentProblemState ?: return
    val evidenceUrl = ApiClient.resolveMediaUrl(currentProblem.photoUrl)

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
                            text = currentProblem.reportedBy,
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
                            text = "${currentProblem.reportedDate ?: "Tanggal tidak tersedia"}, ${currentProblem.reportedAt}",
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                        }

                        currentProblem.resolvedBy?.takeIf { it.isNotBlank() }?.let { detailRow("Teknisi", it) }
                        currentProblem.approvedBy?.takeIf { it.isNotBlank() }?.let { detailRow("Verifikator", it) }
                    }

                    currentProblem.approvalNote?.takeIf { it.isNotBlank() }?.let { note ->
                        Surface(color = NeutralContainer, shape = RoundedCornerShape(8.dp)) {
                            Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Catatan verifikasi", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                                Text(note, fontSize = 12.sp, color = TextPrimary)
                            }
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

            // Foto bukti yang tersimpan pada server
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, Outline)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Foto bukti", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    if (evidenceUrl == null) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(NeutralContainer).padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Image, contentDescription = null, tint = TextSecondary)
                            Text("Tidak ada foto bukti yang dilampirkan.", color = TextSecondary, fontSize = 12.sp)
                        }
                    } else if (photoLoadFailed) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(NeutralContainer).padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Image, contentDescription = null, tint = TextSecondary)
                            Text("Foto bukti gagal dimuat dari server.", color = TextSecondary, fontSize = 12.sp)
                        }
                    } else {
                        AsyncImage(
                            model = evidenceUrl,
                            contentDescription = "Foto bukti kerusakan",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showPhotoDialog = true },
                            onError = { photoLoadFailed = true }
                        )
                        Text(
                            text = "Ketuk foto untuk memperbesar",
                            color = Primary,
                            fontSize = 11.sp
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
                            text = "${currentProblem.reportedDate ?: "Tanggal tidak tersedia"}, ${currentProblem.reportedAt} - OPEN",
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
                    val isInProgress = currentProblem.status in setOf(
                        ProblemStatus.IN_PROGRESS,
                        ProblemStatus.PENDING_APPROVAL,
                        ProblemStatus.REJECTED,
                        ProblemStatus.CLOSED,
                        ProblemStatus.RESOLVED
                    )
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
                                text = if (isInProgress) currentProblem.status.name.replace('_', ' ') else "Menunggu Penanganan",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isInProgress) Primary else Neutral
                            )
                            Text(
                                text = if (isInProgress) {
                                    currentProblem.updatedBy?.let { "Pembaruan terakhir oleh $it" } ?: "Status diperbarui pada server"
                                } else "Tiket belum diambil oleh teknisi",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    // Step 3: RESOLVED
                    val isResolved = currentProblem.status == ProblemStatus.CLOSED || currentProblem.status == ProblemStatus.RESOLVED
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
                                text = if (isResolved) "RESOLVED${currentProblem.resolvedAt?.let { " • $it" } ?: ""}" else "Selesai Penanganan",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isResolved) Success else Neutral
                            )
                            Text(
                                text = if (isResolved) {
                                    currentProblem.approvedBy?.let { "Disetujui oleh $it" } ?: "Status penyelesaian tercatat di server"
                                } else "Menunggu konfirmasi perbaikan selesai",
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
                    }
                }
                if (can(role, Permission.RESOLVE_PROBLEM) && currentProblem.status in setOf(ProblemStatus.OPEN, ProblemStatus.IN_PROGRESS)) {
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
                                    text = "Ajukan Selesai",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Surface
                                )
                            }
                        }
                }

                if (can(role, Permission.APPROVE_PROBLEM) && currentProblem.status == ProblemStatus.PENDING_APPROVAL) {
                    PrimaryButton(text = "Verifikasi / Approve", onClick = { showApprovalDialog = true }, modifier = Modifier.fillMaxWidth())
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
                coroutineScope.launch {
                    val result = onStatusUpdated(ProblemStatus.IN_PROGRESS)
                    if (result.isSuccess) {
                        currentProblemState = currentProblem.copy(status = ProblemStatus.IN_PROGRESS, updatedBy = userName)
                        snackbarHostState.showSnackbar(result.getOrThrow())
                    } else {
                        snackbarHostState.showSnackbar(result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui status problem.")
                    }
                }
            },
            onDismiss = { showHandleDialog = false }
        )
    }

    if (showResolveDialog) {
        ConfirmDialog(
            title = "Tandai Problem Selesai?",
            message = "Perbaikan pada ${currentProblem.machineName} akan diajukan kepada Supervisor. Mesin tetap berstatus MAINTENANCE sampai diverifikasi.",
            confirmText = "Ajukan",
            cancelText = "Batal",
            onConfirm = {
                showResolveDialog = false
                coroutineScope.launch {
                    val result = onResolveRequested()
                    if (result.isSuccess) {
                        currentProblemState = currentProblem.copy(status = ProblemStatus.PENDING_APPROVAL, updatedBy = userName)
                        snackbarHostState.showSnackbar(result.getOrThrow())
                    } else snackbarHostState.showSnackbar(result.exceptionOrNull()?.localizedMessage ?: "Pengajuan gagal dikirim.")
                }
            },
            onDismiss = { showResolveDialog = false }
        )
    }

    if (showApprovalDialog) {
        AlertDialog(
            onDismissRequest = { showApprovalDialog = false },
            title = { Text("Verifikasi perbaikan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${currentProblem.machineName}: ${currentProblem.description}", fontSize = 13.sp)
                    OutlinedTextField(
                        value = approvalNote,
                        onValueChange = { approvalNote = it; approvalError = null },
                        label = { Text("Catatan approval / penolakan") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        colors = mesTextFieldColors()
                    )
                    approvalError?.let { Text(it, color = Error, fontSize = 12.sp) }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        if (approvalNote.isBlank()) approvalError = "Catatan wajib diisi untuk menolak."
                        else {
                            showApprovalDialog = false
                            coroutineScope.launch {
                                val result = onApprovalRequested("REJECT", approvalNote)
                                if (result.isSuccess) {
                                    currentProblemState = currentProblem.copy(status = ProblemStatus.IN_PROGRESS, approvedBy = userName, approvalNote = approvalNote)
                                    snackbarHostState.showSnackbar(result.getOrThrow())
                                } else snackbarHostState.showSnackbar(result.exceptionOrNull()?.localizedMessage ?: "Penolakan gagal diproses.")
                            }
                        }
                    }) { Text("Reject", color = Error) }
                    Button(onClick = {
                        showApprovalDialog = false
                        coroutineScope.launch {
                            val result = onApprovalRequested("APPROVE", approvalNote)
                            if (result.isSuccess) {
                                currentProblemState = currentProblem.copy(status = ProblemStatus.CLOSED, approvedBy = userName, approvalNote = approvalNote)
                                snackbarHostState.showSnackbar(result.getOrThrow())
                            } else snackbarHostState.showSnackbar(result.exceptionOrNull()?.localizedMessage ?: "Approval gagal diproses.")
                        }
                    }) { Text("Approve") }
                }
            },
            dismissButton = { TextButton(onClick = { showApprovalDialog = false }) { Text("Batal") } }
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
                coroutineScope.launch {
                    val result = onDeleted()
                    if (result.isSuccess) {
                        snackbarHostState.showSnackbar(result.getOrThrow())
                        onBack()
                    } else {
                        snackbarHostState.showSnackbar(result.exceptionOrNull()?.localizedMessage ?: "Gagal menghapus laporan problem.")
                    }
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

    if (showPhotoDialog && evidenceUrl != null) {
        Dialog(onDismissRequest = { showPhotoDialog = false }) {
            Surface(shape = RoundedCornerShape(14.dp), color = Surface) {
                AsyncImage(
                    model = evidenceUrl,
                    contentDescription = "Foto bukti kerusakan ukuran penuh",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(420.dp)
                )
            }
        }
    }
}

@Composable
private fun detailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 11.sp, color = TextSecondary)
        Text(value, fontSize = 12.sp, color = TextPrimary)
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
