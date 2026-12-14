package com.example.monitoringprosesproduksimanufaktur.ui.screens.roleselect

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.SwitchAccount
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import androidx.compose.material.icons.outlined.Dns
import com.example.monitoringprosesproduksimanufaktur.ui.components.PrimaryButton
import com.example.monitoringprosesproduksimanufaktur.ui.components.SecondaryButton
import com.example.monitoringprosesproduksimanufaktur.ui.components.RoleBadge
import com.example.monitoringprosesproduksimanufaktur.ui.components.getRoleIcon
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.PrimaryContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary

fun getRolePermissionsSummary(role: Role): List<String> = when (role) {
    Role.ADMIN -> listOf("Mengelola akun pengguna", "Akses dashboard dan monitoring", "Melihat dan mengelola laporan masalah", "Input dan rekap data produksi")
    Role.OPERATOR -> listOf(
        "Input produksi mesin atau seluruh lini",
        "Melaporkan problem mesin (dengan foto)",
        "Melihat riwayat kiriman sendiri hari ini",
        "Aksi cepat langsung dari beranda"
    )
    Role.LEADER -> listOf(
        "Input dan rekap produksi per lini & shift",
        "Memantau seluruh lini dan problem aktif",
        "Melaporkan gangguan dan melihat riwayat",
        "Ubah/hapus data produksi hari yang sama"
    )
    Role.TECHNICIAN -> listOf(
        "Melihat daftar problem aktif secara prioritas",
        "Mengajukan hasil perbaikan untuk persetujuan Supervisor",
        "Mengubah status operasional mesin ke Maintenance",
        "Melihat riwayat penanganan problem"
    )
    Role.SUPERVISOR -> listOf(
        "Akses monitoring penuh seluruh 10 lini",
        "Menyetujui atau menolak hasil perbaikan Teknisi",
        "Rekapitulasi produksi dan filter riwayat",
        "Manajemen penuh laporan problem (termasuk hapus)",
        "Ubah status operasional dan maintenance mesin"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleMenuBottomSheet(
    role: Role,
    userName: String,
    onSwitchRoleClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenApiConfig: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState()
    val permissions = getRolePermissionsSummary(role)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(PrimaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getRoleIcon(role),
                        contentDescription = role.displayName,
                        tint = Primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = userName.ifBlank { role.displayName },
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    RoleBadge(roleName = role.displayName)
                }
            }

            HorizontalDivider(thickness = 1.dp, color = Outline)

            Text(
                text = "Hak Akses Peran",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                permissions.forEach { perm ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            tint = Success,
                            modifier = Modifier
                                .size(16.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = perm,
                            fontSize = 13.sp,
                            color = TextPrimary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            PrimaryButton(
                text = "Logout",
                onClick = onSwitchRoleClick,
                icon = Icons.Outlined.SwitchAccount
            )

            if (onOpenApiConfig != null) {
                SecondaryButton(
                    text = "Status & Pengaturan Server API",
                    onClick = onOpenApiConfig,
                    icon = Icons.Outlined.Dns
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RoleMenuBottomSheetPreview() {
    MonitoringTheme {
        RoleMenuBottomSheet(
            role = Role.SUPERVISOR,
            userName = "Supervisor Dewi",
            onSwitchRoleClick = {},
            onDismiss = {}
        )
    }
}
