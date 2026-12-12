package com.example.monitoringprosesproduksimanufaktur.ui.screens.problem

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.monitoringprosesproduksimanufaktur.util.ImageUtils
import java.io.File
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
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemCategory
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemImpact
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.components.AppTopBar
import com.example.monitoringprosesproduksimanufaktur.ui.components.BottomNav
import com.example.monitoringprosesproduksimanufaktur.ui.components.FormDropdown
import com.example.monitoringprosesproduksimanufaktur.ui.components.NavItem
import com.example.monitoringprosesproduksimanufaktur.ui.components.PrimaryButton
import com.example.monitoringprosesproduksimanufaktur.ui.components.StatusBadge
import com.example.monitoringprosesproduksimanufaktur.ui.screens.roleselect.RoleMenuBottomSheet
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.ErrorContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Info
import com.example.monitoringprosesproduksimanufaktur.ui.theme.InfoContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.NeutralContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.PrimaryContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Warning
import com.example.monitoringprosesproduksimanufaktur.ui.theme.WarningContainer
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportProblemScreen(
    role: Role,
    userName: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    onSwitchRoleRequested: () -> Unit,
    modifier: Modifier = Modifier,
    initialLineId: Int = 2,
    initialMachineId: Int = 3,
    onSubmitSuccess: () -> Unit = {},
    onSubmitProblem: (lineId: Int, machineId: Int, category: ProblemCategory, description: String, impact: ProblemImpact) -> Unit = { _, _, _, _, _ -> },
    viewModel: ReportProblemViewModel = viewModel()
) {
    val context = LocalContext.current
    var showRoleMenu by remember { mutableStateOf(false) }

    val lines = FakeRepository.sampleLines
    var selectedLineId by remember { mutableIntStateOf(initialLineId) }
    val selectedLine = lines.find { it.id == selectedLineId } ?: lines.first()

    val machines = FakeRepository.sampleLine02Machines
    var selectedMachineId by remember { mutableIntStateOf(initialMachineId) }
    val selectedMachine = machines.find { it.id == selectedMachineId } ?: machines.first()

    var selectedCategory by remember { mutableStateOf(ProblemCategory.SENSOR) }
    var descriptionText by remember { mutableStateOf("Sensor proximity pada conveyor jalur masuk tidak merespons deteksi part, motor penggerak mengalami trip otomatis.") }
    var selectedImpact by remember { mutableStateOf(ProblemImpact.STOP_PRODUCTION) }

    var compressedPhotoFile by remember { mutableStateOf<File?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val isSending by viewModel.isSending.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val photoUploadFailed by viewModel.photoUploadFailed.collectAsState()
    var descriptionError by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            compressedPhotoFile = ImageUtils.compressUriToFile(context, uri)
            viewModel.clearError()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            compressedPhotoFile = ImageUtils.compressUriToFile(context, uri)
            viewModel.clearError()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = ImageUtils.createCameraImageFile(context)
            val uri = ImageUtils.getUriForFile(context, file)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Izin kamera diperlukan untuk mengambil foto bukti.")
            }
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = "Lapor Problem",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Info Initial Status Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = InfoContainer,
                border = BorderStroke(1.dp, Info)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = Info,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Status awal laporan problem:",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    StatusBadge(status = ProblemStatus.OPEN)
                }
            }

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
                label = "Nomor Mesin *",
                items = machines,
                selectedItem = selectedMachine,
                onItemSelected = { selectedMachineId = it.id },
                itemLabel = { "${it.machineName} (Conveyor Feeder)" },
                modifier = Modifier.fillMaxWidth()
            )

            // Row: Tanggal & Waktu Kejadian
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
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
                            Text(text = "Waktu Kejadian *", fontSize = 11.sp, color = TextSecondary)
                            Text(text = "10:15 WIB (Now)", fontSize = 13.sp, color = TextPrimary)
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

            // Kategori Problem Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = "Kategori Problem *", fontSize = 11.sp, color = TextSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProblemCategory.values().forEach { category ->
                        val isSelected = selectedCategory == category
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) PrimaryContainer else Surface,
                            border = if (!isSelected) BorderStroke(1.dp, Outline) else null,
                            modifier = Modifier
                                .height(32.dp)
                                .clickable { selectedCategory = category }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                    text = category.displayName,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Primary else TextSecondary,
                                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // Deskripsi Masalah Textarea
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "Deskripsi Masalah / Indikasi *", fontSize = 11.sp, color = TextSecondary)
                OutlinedTextField(
                    value = descriptionText,
                    onValueChange = {
                        descriptionText = it
                        descriptionError = if (it.trim().length < 10) "Deskripsi minimal 10 karakter" else null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    shape = RoundedCornerShape(8.dp),
                    isError = descriptionError != null,
                    supportingText = {
                        descriptionError?.let {
                            Text(text = it, fontSize = 11.sp, color = Error)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Surface,
                        unfocusedContainerColor = Surface,
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = Outline
                    )
                )
            }

            // Tingkat Dampak Segmented Box
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = "Tingkat Dampak Terhadap Produksi *", fontSize = 11.sp, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Surface)
                        .border(BorderStroke(1.dp, Outline), RoundedCornerShape(8.dp))
                ) {
                    // Stop Produksi
                    val isStop = selectedImpact == ProblemImpact.STOP_PRODUCTION
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxSize()
                            .background(if (isStop) ErrorContainer else Surface)
                            .clickable { selectedImpact = ProblemImpact.STOP_PRODUCTION },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Block,
                                contentDescription = null,
                                tint = if (isStop) Error else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Stop Produksi",
                                fontSize = 11.sp,
                                fontWeight = if (isStop) FontWeight.Bold else FontWeight.Normal,
                                color = if (isStop) Error else TextSecondary
                            )
                        }
                    }

                    // Reduced Speed
                    val isSpeed = selectedImpact == ProblemImpact.REDUCED_SPEED
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxSize()
                            .background(if (isSpeed) WarningContainer else Surface)
                            .clickable { selectedImpact = ProblemImpact.REDUCED_SPEED },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Speed,
                                contentDescription = null,
                                tint = if (isSpeed) Warning else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Reduced Speed",
                                fontSize = 11.sp,
                                fontWeight = if (isSpeed) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSpeed) Warning else TextSecondary
                            )
                        }
                    }

                    // Minor
                    val isMinor = selectedImpact == ProblemImpact.MINOR
                    Box(
                        modifier = Modifier
                            .weight(1.0f)
                            .fillMaxSize()
                            .background(if (isMinor) InfoContainer else Surface)
                            .clickable { selectedImpact = ProblemImpact.MINOR },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = if (isMinor) Info else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Minor",
                                fontSize = 11.sp,
                                fontWeight = if (isMinor) FontWeight.Bold else FontWeight.Normal,
                                color = if (isMinor) Info else TextSecondary
                            )
                        }
                    }
                }
            }

            // Nama Pelapor (Terkunci Sesuai Akun)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = NeutralContainer),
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
                        Text(text = "Nama Pelapor (Terkunci Sesuai Akun)", fontSize = 11.sp, color = TextSecondary)
                        Text(text = "$userName (${role.displayName})", fontSize = 13.sp, color = TextPrimary)
                    }
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "Terkunci",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Foto Bukti Kerusakan (Opsional)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Foto Bukti Kerusakan (Opsional)", fontSize = 11.sp, color = TextSecondary)
                val currentPhoto = compressedPhotoFile
                if (currentPhoto != null && currentPhoto.exists()) {
                    val sizeKb = (currentPhoto.length() / 1024).coerceAtLeast(1)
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                                        contentDescription = "Preview",
                                        tint = Primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(text = currentPhoto.name, fontSize = 12.sp, color = TextPrimary)
                                    Text(text = "$sizeKb KB - Terkompresi & siap diunggah", fontSize = 10.sp, color = Primary)
                                }
                            }
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Hapus foto",
                                tint = Error,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable {
                                        compressedPhotoFile = null
                                        viewModel.clearError()
                                    }
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(84.dp)
                                .clickable {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = Surface,
                            border = BorderStroke(1.dp, Outline)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = "Ambil Foto",
                                    tint = Primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Ambil Foto",
                                    fontSize = 11.sp,
                                    color = Primary
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(84.dp)
                                .clickable {
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = Surface,
                            border = BorderStroke(1.dp, Outline)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoLibrary,
                                    contentDescription = "Pilih Galeri",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Pilih Galeri",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                if (photoUploadFailed) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = ErrorContainer,
                        border = BorderStroke(1.dp, Error)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Upload foto gagal.",
                                fontSize = 11.sp,
                                color = Error
                            )
                            Text(
                                text = "Kirim Tanpa Foto",
                                fontSize = 11.sp,
                                color = Primary,
                                modifier = Modifier.clickable {
                                    viewModel.reportProblem(
                                        lineId = selectedLineId,
                                        machineId = selectedMachineId,
                                        category = selectedCategory,
                                        description = descriptionText.trim(),
                                        impact = selectedImpact,
                                        reportedBy = userName,
                                        photoFile = null,
                                        skipPhotoOnFail = true,
                                        onSuccess = {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Laporan problem berhasil dikirim dengan status OPEN")
                                                onSubmitSuccess()
                                            }
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Submit Button
            PrimaryButton(
                text = if (isSending) "Mengirim Laporan..." else "Kirim Laporan Problem",
                onClick = {
                    if (descriptionText.trim().length < 10) {
                        descriptionError = "Deskripsi minimal 10 karakter"
                        return@PrimaryButton
                    }
                    viewModel.reportProblem(
                        lineId = selectedLineId,
                        machineId = selectedMachineId,
                        category = selectedCategory,
                        description = descriptionText.trim(),
                        impact = selectedImpact,
                        reportedBy = userName,
                        photoFile = compressedPhotoFile,
                        onSuccess = {
                            onSubmitProblem(
                                selectedLineId,
                                selectedMachineId,
                                selectedCategory,
                                descriptionText.trim(),
                                selectedImpact
                            )
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Laporan problem berhasil dikirim dengan status OPEN")
                                onSubmitSuccess()
                            }
                        }
                    )
                },
                isLoading = isSending,
                icon = Icons.Outlined.Send,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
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
fun PreviewReportProblemScreen() {
    MonitoringTheme {
        ReportProblemScreen(
            role = Role.OPERATOR,
            userName = "Operator Budi",
            onBack = {},
            onNavigate = {},
            onSwitchRoleRequested = {}
        )
    }
}
