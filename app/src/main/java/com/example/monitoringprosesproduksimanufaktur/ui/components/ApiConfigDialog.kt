package com.example.monitoringprosesproduksimanufaktur.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.NetworkCheck
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient
import com.example.monitoringprosesproduksimanufaktur.data.repository.AppRepository
import com.example.monitoringprosesproduksimanufaktur.data.repository.ConnectionCheckResult
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.PrimaryContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private data class ConnectionPreset(
    val title: String,
    val url: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun ApiConfigDialog(
    onDismissRequest: () -> Unit,
    onUrlApplied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var currentUrl by remember { mutableStateOf(ApiClient.getBaseUrl(context)) }
    var isTesting by remember { mutableStateOf(false) }
    var checkResult by remember { mutableStateOf<ConnectionCheckResult?>(null) }

    val presets = remember {
        listOf(
            ConnectionPreset(
                title = "Kabel Data USB (ADB Reverse)",
                url = "http://localhost:3000/api/",
                description = "Tercepat & paling stabil. Jalankan di PC: adb reverse tcp:3000 tcp:3000",
                icon = Icons.Outlined.Usb
            ),
            ConnectionPreset(
                title = "Wi-Fi / LAN (Satu Jaringan)",
                url = "http://192.168.0.219:3000/api/",
                description = "HP dan PC harus terhubung pada Wi-Fi yang sama (IP Wi-Fi PC)",
                icon = Icons.Outlined.Wifi
            ),
            ConnectionPreset(
                title = "Emulator Android Studio",
                url = "http://10.0.2.2:3000/api/",
                description = "Loopback bawaan khusus emulator Android Studio",
                icon = Icons.Outlined.PhoneAndroid
            )
        )
    }

    // Auto-test current URL on open
    LaunchedEffect(Unit) {
        isTesting = true
        checkResult = AppRepository.testConnection(currentUrl)
        isTesting = false
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface,
            tonalElevation = 6.dp,
            modifier = modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Dns,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Status & Pengaturan API",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Konfigurasi koneksi server backend",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = onDismissRequest) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Tutup",
                            tint = TextSecondary
                        )
                    }
                }

                HorizontalDivider(color = Outline)

                // Realtime Connection Status Card
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isTesting -> PrimaryContainer.copy(alpha = 0.5f)
                            checkResult?.isConnected == true -> Color(0xFFE8F5E9)
                            else -> Color(0xFFFFEBEE)
                        }
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = when {
                            isTesting -> Primary
                            checkResult?.isConnected == true -> Success
                            else -> Error
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        if (isTesting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp,
                                color = Primary
                            )
                        } else if (checkResult?.isConnected == true) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = Success,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = Error,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    isTesting -> "Sedang Menguji Koneksi..."
                                    checkResult?.isConnected == true -> "Server API Terhubung"
                                    else -> "Server API Tidak Terhubung"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isTesting -> Primary
                                    checkResult?.isConnected == true -> Success
                                    else -> Error
                                }
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = checkResult?.message ?: "Belum dilakukan pengujian koneksi.",
                                fontSize = 12.sp,
                                color = TextPrimary,
                                lineHeight = 16.sp
                            )
                            if (checkResult != null && checkResult!!.latencyMs > 0) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Latensi: ${checkResult!!.latencyMs} ms",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                // Presets Title
                Text(
                    text = "Pilih Metode Koneksi:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                // Presets List
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { preset ->
                        val isSelected = currentUrl.trim().trimEnd('/') == preset.url.trim().trimEnd('/')
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) PrimaryContainer else Background
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) Primary else Outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentUrl = preset.url
                                    coroutineScope.launch {
                                        isTesting = true
                                        checkResult = AppRepository.testConnection(preset.url)
                                        isTesting = false
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = preset.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) Primary else TextSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = preset.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Primary else TextPrimary
                                    )
                                    Text(
                                        text = preset.url,
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = preset.description,
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Custom URL Input
                OutlinedTextField(
                    value = currentUrl,
                    onValueChange = { currentUrl = it },
                    label = { Text("Kustomisasi URL API", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Background,
                        unfocusedContainerColor = Background,
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = Outline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecondaryButton(
                        text = if (isTesting) "Menguji..." else "Tes Koneksi",
                        onClick = {
                            coroutineScope.launch {
                                isTesting = true
                                checkResult = AppRepository.testConnection(currentUrl)
                                isTesting = false
                            }
                        },
                        icon = Icons.Outlined.NetworkCheck,
                        modifier = Modifier.weight(1f)
                    )

                    PrimaryButton(
                        text = "Terapkan",
                        onClick = {
                            ApiClient.setBaseUrl(context, currentUrl)
                            coroutineScope.launch {
                                AppRepository.refreshAll()
                                onUrlApplied()
                                onDismissRequest()
                            }
                        },
                        icon = Icons.Outlined.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                }

                TextButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "Tutup",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
