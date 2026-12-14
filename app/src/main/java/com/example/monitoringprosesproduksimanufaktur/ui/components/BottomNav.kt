package com.example.monitoringprosesproduksimanufaktur.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Factory
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.PrimaryContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary

enum class NavItem(val route: String, val label: String, val icon: ImageVector) {
    BERANDA("home", "Beranda", Icons.Outlined.Dashboard),
    MONITORING("monitoring_line", "Monitor", Icons.Outlined.Factory),
    INPUT("input_production", "Input", Icons.Outlined.EditNote),
    PROBLEM("problems", "Problem", Icons.Outlined.Warning),
    RIWAYAT("history", "Riwayat", Icons.Outlined.History),
    ACCOUNTS("users", "Akun", Icons.Outlined.ManageAccounts)
}

fun getNavItemsForRole(role: Role): List<NavItem> = when (role) {
    Role.OPERATOR, Role.LEADER -> listOf(
        NavItem.BERANDA, NavItem.MONITORING, NavItem.INPUT, NavItem.PROBLEM, NavItem.RIWAYAT
    )
    Role.TECHNICIAN, Role.SUPERVISOR -> listOf(
        NavItem.BERANDA, NavItem.MONITORING, NavItem.PROBLEM, NavItem.RIWAYAT
    )
    Role.ADMIN -> listOf(
        NavItem.BERANDA, NavItem.MONITORING, NavItem.INPUT, NavItem.PROBLEM, NavItem.RIWAYAT, NavItem.ACCOUNTS
    )
}

@Composable
fun BottomNav(
    currentRoute: String,
    onNavigate: (NavItem) -> Unit,
    modifier: Modifier = Modifier,
    role: Role = Role.SUPERVISOR
) {
    val items = getNavItemsForRole(role)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Surface)
    ) {
        HorizontalDivider(thickness = 1.dp, color = Outline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.route
                val interactionSource = remember { MutableInteractionSource() }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { onNavigate(item) }
                        .padding(horizontal = 1.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) PrimaryContainer else Surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (selected) Primary else TextSecondary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Text(
                        text = item.label,
                        color = if (selected) Primary else TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BottomNavPreview() {
    MonitoringTheme {
        Column {
            BottomNav(currentRoute = "home", onNavigate = {}, role = Role.SUPERVISOR)
            BottomNav(currentRoute = "users", onNavigate = {}, role = Role.ADMIN)
        }
    }
}
