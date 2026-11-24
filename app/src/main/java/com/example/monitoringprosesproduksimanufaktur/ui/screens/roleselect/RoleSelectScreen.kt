package com.example.monitoringprosesproduksimanufaktur.ui.screens.roleselect

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dns
import com.example.monitoringprosesproduksimanufaktur.ui.components.SecondaryButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.components.RoleCard
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary

@Composable
fun RoleSelectScreen(
    onRoleSelected: (Role, String) -> Unit,
    modifier: Modifier = Modifier,
    onOpenApiConfig: (() -> Unit)? = null
) {
    var userName by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Manufacturing Production Monitoring",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Primary,
                lineHeight = 26.sp
            )
            Text(
                text = "Pilih peran Anda untuk melanjutkan",
                fontSize = 13.sp,
                color = TextSecondary
            )
        }

        OutlinedTextField(
            value = userName,
            onValueChange = { userName = it },
            label = { Text(text = "Nama Pengguna (Opsional)", fontSize = 12.sp, color = TextSecondary) },
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Surface,
                unfocusedContainerColor = Surface,
                focusedBorderColor = Primary,
                unfocusedBorderColor = Outline,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(4.dp))

        RoleCard(
            role = Role.OPERATOR,
            onClick = { onRoleSelected(Role.OPERATOR, userName) }
        )
        RoleCard(
            role = Role.LEADER,
            onClick = { onRoleSelected(Role.LEADER, userName) }
        )
        RoleCard(
            role = Role.TECHNICIAN,
            onClick = { onRoleSelected(Role.TECHNICIAN, userName) }
        )
        RoleCard(
            role = Role.SUPERVISOR,
            onClick = { onRoleSelected(Role.SUPERVISOR, userName) }
        )

        if (onOpenApiConfig != null) {
            Spacer(modifier = Modifier.height(4.dp))
            SecondaryButton(
                text = "Status & Pengaturan Server API",
                onClick = onOpenApiConfig,
                icon = Icons.Outlined.Dns
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun RoleSelectScreenPreview() {
    MonitoringTheme {
        RoleSelectScreen(onRoleSelected = { _, _ -> })
    }
}
