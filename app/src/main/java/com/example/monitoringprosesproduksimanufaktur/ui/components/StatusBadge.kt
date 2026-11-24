package com.example.monitoringprosesproduksimanufaktur.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.domain.enums.LineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.MachineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemImpact
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemStatus
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.PrimaryContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.StatusUiInfo
import com.example.monitoringprosesproduksimanufaktur.ui.theme.getImpactUi
import com.example.monitoringprosesproduksimanufaktur.ui.theme.getLineStatusUi
import com.example.monitoringprosesproduksimanufaktur.ui.theme.getMachineStatusUi
import com.example.monitoringprosesproduksimanufaktur.ui.theme.getProblemStatusUi

@Composable
fun StatusBadge(
    uiInfo: StatusUiInfo,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(uiInfo.containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = uiInfo.icon,
                contentDescription = uiInfo.label,
                tint = uiInfo.color,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = uiInfo.label,
                color = uiInfo.color,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun StatusBadge(
    status: MachineStatus,
    modifier: Modifier = Modifier
) = StatusBadge(uiInfo = getMachineStatusUi(status), modifier = modifier)

@Composable
fun StatusBadge(
    status: LineStatus,
    modifier: Modifier = Modifier
) = StatusBadge(uiInfo = getLineStatusUi(status), modifier = modifier)

@Composable
fun StatusBadge(
    status: ProblemStatus,
    modifier: Modifier = Modifier
) = StatusBadge(uiInfo = getProblemStatusUi(status), modifier = modifier)

@Composable
fun StatusBadge(
    impact: ProblemImpact,
    modifier: Modifier = Modifier
) = StatusBadge(uiInfo = getImpactUi(impact), modifier = modifier)

@Composable
fun RoleBadge(
    roleName: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val clickableModifier = if (onClick != null) modifier.clickable { onClick() } else modifier
    Box(
        modifier = clickableModifier
            .clip(RoundedCornerShape(14.dp))
            .background(PrimaryContainer)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = roleName,
            color = Primary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StatusBadgePreview() {
    MonitoringTheme {
        Row(modifier = Modifier.padding(16.dp)) {
            StatusBadge(status = MachineStatus.RUNNING)
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadge(status = MachineStatus.STOP)
            Spacer(modifier = Modifier.width(8.dp))
            RoleBadge(roleName = "Supervisor")
        }
    }
}
