package com.example.monitoringprosesproduksimanufaktur.ui.screens.production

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProductionRecordData
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.components.AppTopBar
import com.example.monitoringprosesproduksimanufaktur.ui.components.BottomNav
import com.example.monitoringprosesproduksimanufaktur.ui.components.CalcCard
import com.example.monitoringprosesproduksimanufaktur.ui.components.ConfirmDialog
import com.example.monitoringprosesproduksimanufaktur.ui.components.FormDropdown
import com.example.monitoringprosesproduksimanufaktur.ui.components.NavItem
import com.example.monitoringprosesproduksimanufaktur.ui.components.NumberField
import com.example.monitoringprosesproduksimanufaktur.ui.components.PrimaryButton
import com.example.monitoringprosesproduksimanufaktur.ui.screens.roleselect.RoleMenuBottomSheet
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.PrimaryContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.SuccessContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import com.example.monitoringprosesproduksimanufaktur.util.Formatter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputProductionScreen(
    role: Role,
    userName: String,
    onNavigate: (String) -> Unit,
    onSwitchRoleRequested: () -> Unit,
    modifier: Modifier = Modifier,
    initialLineId: Int = 1,
    initialMachineId: Int = 1,
    records: List<ProductionRecordData> = FakeRepository.sampleProductionRecords,
    onSaveProduction: (lineId: Int, machineId: Int, shift: Int, ok: Int, reject: Int, notes: String?) -> Unit = { _, _, _, _, _, _ -> }
) {
    var showRoleMenu by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Form Input, 1: Kiriman Saya / Rekap

    val secondTabLabel = if (role == Role.OPERATOR) "Kiriman Saya" else "Rekap Produksi"

    // Form states
    val lines = FakeRepository.sampleLines
    var selectedLineId by remember { mutableIntStateOf(initialLineId) }
    val selectedLine = lines.find { it.id == selectedLineId } ?: lines.first()

    val machines = FakeRepository.sampleLine02Machines
    var selectedMachineId by remember { mutableIntStateOf(initialMachineId) }
    val selectedMachine = machines.find { it.id == selectedMachineId } ?: machines.first()

    var selectedShift by remember { mutableIntStateOf(1) } // 1, 2, 3
    var okText by remember { mutableStateOf("850") }
    var rejectText by remember { mutableStateOf("30") }
    var notesText by remember { mutableStateOf("Material batch #42 lancar, toleransi dimensi normal.") }

    var isSubmitting by remember { mutableStateOf(false) }
    var okError by remember { mutableStateOf<String?>(null) }
    var rejectError by remember { mutableStateOf<String?>(null) }

    val okQty = okText.toIntOrNull() ?: 0
    val rejectQty = rejectText.toIntOrNull() ?: 0

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var recordToDelete by remember { mutableStateOf<ProductionRecordData?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = "Input Produksi",
                showAvatar = true,
                onAvatarClick = { showRoleMenu = true }
            )
        },
        bottomBar = {
            BottomNav(
                currentRoute = NavItem.INPUT.route,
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
            // TabBar (Form Input vs Kiriman Saya / Rekap)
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
                        // Tab 0: Form Input
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = 0 }
                                .padding(top = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Form Input",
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

                        // Tab 1: Kiriman Saya / Rekap Produksi
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = 1 }
                                .padding(top = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = secondTabLabel,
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

            // Tab Content
            if (selectedTab == 0) {
                // FORM INPUT
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Dropdown Line
                        FormDropdown(
                            label = "Line Produksi *",
                            items = lines,
                            selectedItem = selectedLine,
                            onItemSelected = { selectedLineId = it.id },
                            itemLabel = { "${it.lineName} (Machining & Assembly)" },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Dropdown Mesin
                        FormDropdown(
                            label = "Mesin *",
                            items = machines,
                            selectedItem = selectedMachine,
                            onItemSelected = { selectedMachineId = it.id },
                            itemLabel = { "${it.machineName} (CNC Milling)" },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Row: Tanggal & Jam
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Tanggal Field
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = Surface),
                                border = BorderStroke(1.dp, Outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(text = "Tanggal *", fontSize = 11.sp, color = TextSecondary)
                                        Text(text = "24/11/2026", fontSize = 13.sp, color = TextPrimary)
                                    }
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Jam Field
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = Surface),
                                border = BorderStroke(1.dp, Outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(text = "Jam *", fontSize = 11.sp, color = TextSecondary)
                                        Text(text = "08:30 WIB", fontSize = 13.sp, color = TextPrimary)
                                    }
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Shift Segmented Box
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(text = "Shift Kerja *", fontSize = 11.sp, color = TextSecondary)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Surface)
                                    .border(BorderStroke(1.dp, Outline), RoundedCornerShape(8.dp))
                            ) {
                                for (s in 1..3) {
                                    val isSelected = selectedShift == s
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .background(if (isSelected) PrimaryContainer else Surface)
                                            .clickable { selectedShift = s },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = null,
                                                    tint = Primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                            Text(
                                                text = "Shift $s",
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) Primary else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Row: Produksi OK & Reject
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                NumberField(
                                    label = "Produksi OK *",
                                    value = okText,
                                    onValueChange = {
                                        okText = it
                                        okError = if (it.isNotBlank() && (it.toIntOrNull() == null || it.toInt() < 0)) "Tidak valid" else null
                                    },
                                    errorMessage = okError,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                NumberField(
                                    label = "Produksi Reject *",
                                    value = rejectText,
                                    onValueChange = {
                                        rejectText = it
                                        rejectError = if (it.isNotBlank() && (it.toIntOrNull() == null || it.toInt() < 0)) "Tidak valid" else null
                                    },
                                    errorMessage = rejectError,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // CalcCard (Auto preview)
                        val totalOut = okQty + rejectQty
                        val rejRate = if (totalOut > 0) (rejectQty.toDouble() / totalOut.toDouble()) * 100.0 else 0.0
                        val ach = (okQty.toDouble() / 1000.0) * 100.0
                        CalcCard(
                            totalOutput = totalOut,
                            rejectRate = rejRate,
                            achievement = ach,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Operator Name (read-only)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Surface),
                            border = BorderStroke(1.dp, Outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(text = "Nama Operator (Pelapor)", fontSize = 11.sp, color = TextSecondary)
                                    Text(text = userName, fontSize = 14.sp, color = TextPrimary)
                                }
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Catatan (Optional)
                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            label = { Text("Catatan (Opsional)", fontSize = 11.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Surface,
                                unfocusedContainerColor = Surface,
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Outline
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Sticky Submit Button
                        PrimaryButton(
                            text = if (isSubmitting) "Menyimpan Data..." else "Simpan Data Produksi",
                            onClick = {
                                if (okText.isBlank() || okText.toIntOrNull() == null || okText.toInt() < 0) {
                                    okError = "Harus diisi angka valid"
                                    return@PrimaryButton
                                }
                                if (rejectText.isBlank() || rejectText.toIntOrNull() == null || rejectText.toInt() < 0) {
                                    rejectError = "Harus diisi angka valid"
                                    return@PrimaryButton
                                }
                                isSubmitting = true
                                onSaveProduction(
                                    selectedLineId,
                                    selectedMachineId,
                                    selectedShift,
                                    okQty,
                                    rejectQty,
                                    notesText.ifBlank { null }
                                )
                                coroutineScope.launch {
                                    kotlinx.coroutines.delay(400)
                                    isSubmitting = false
                                    snackbarHostState.showSnackbar("Data produksi berhasil disimpan (Total: ${okQty + rejectQty} unit)")
                                }
                            },
                            isLoading = isSubmitting,
                            icon = Icons.Outlined.Check,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            } else {
                // TAB 1: KIRIMAN SAYA / REKAP PRODUKSI
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Summary Banner
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Surface),
                        border = BorderStroke(1.dp, Outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${records.size} Entri Tercatat Hari Ini",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                val totalOutRecord = records.sumOf { it.totalOutput }
                                Text(
                                    text = "Total Output: ${Formatter.formatNumber(totalOutRecord)} unit",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SuccessContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = Success,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Hari Ini",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Success
                                    )
                                }
                            }
                        }
                    }

                    // Section Header
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (role == Role.OPERATOR) "Daftar Kiriman Produksi" else "Rekap Produksi Shift Berjalan",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Entri hari yang sama dapat diubah atau dihapus.",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }

                    // List of entries
                    records.forEach { record ->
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
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${record.machineName ?: "Machine"} (${record.lineName})",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${record.productionTime} WIB",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }

                                Text(
                                    text = "OK: ${record.productionOk} unit | Reject: ${record.rejectQty} unit | Total: ${record.totalOutput} unit (Shift ${record.shift})",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Background,
                                        border = BorderStroke(1.dp, Outline),
                                        modifier = Modifier.clickable {
                                            selectedTab = 0
                                            okText = record.productionOk.toString()
                                            rejectText = record.rejectQty.toString()
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = "Edit",
                                                tint = Primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(text = "Ubah", fontSize = 11.sp, color = Primary)
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Background,
                                        border = BorderStroke(1.dp, Outline),
                                        modifier = Modifier.clickable {
                                            recordToDelete = record
                                            showDeleteConfirmDialog = true
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Delete,
                                                contentDescription = "Hapus",
                                                tint = Error,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(text = "Hapus", fontSize = 11.sp, color = Error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showDeleteConfirmDialog && recordToDelete != null) {
        ConfirmDialog(
            title = "Hapus Data Produksi?",
            message = "Data produksi untuk ${recordToDelete?.machineName} (Total: ${recordToDelete?.totalOutput} unit) akan dihapus secara permanen.",
            confirmText = "Hapus",
            cancelText = "Batal",
            isDestructive = true,
            onConfirm = {
                showDeleteConfirmDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Data produksi berhasil dihapus")
                }
            },
            onDismiss = { showDeleteConfirmDialog = false }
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
fun PreviewInputProductionScreen() {
    MonitoringTheme {
        InputProductionScreen(
            role = Role.OPERATOR,
            userName = "Operator Budi",
            onNavigate = {},
            onSwitchRoleRequested = {}
        )
    }
}
