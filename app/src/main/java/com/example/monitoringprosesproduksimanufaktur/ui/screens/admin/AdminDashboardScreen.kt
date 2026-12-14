package com.example.monitoringprosesproduksimanufaktur.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.data.model.AuditLog
import com.example.monitoringprosesproduksimanufaktur.data.model.AuditLogsPage
import com.example.monitoringprosesproduksimanufaktur.data.model.UserAccount
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient
import com.example.monitoringprosesproduksimanufaktur.data.remote.apiErrorMessage
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.components.AppTopBar
import com.example.monitoringprosesproduksimanufaktur.ui.components.BottomNav
import com.example.monitoringprosesproduksimanufaktur.ui.components.NavItem
import com.example.monitoringprosesproduksimanufaktur.ui.components.RoleBadge
import com.example.monitoringprosesproduksimanufaktur.ui.components.mesTextFieldColors
import com.example.monitoringprosesproduksimanufaktur.ui.screens.roleselect.RoleMenuBottomSheet
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.ErrorContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.NeutralContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.SuccessContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Warning
import com.example.monitoringprosesproduksimanufaktur.ui.theme.WarningContainer
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val AUDIT_PAGE_SIZE = 25
private val auditStatusChoices = listOf(null, 200, 201, 400, 401, 403, 404, 409, 422, 500)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    userName: String,
    onNavigate: (String) -> Unit,
    onOpenApiConfig: () -> Unit,
    onSwitchRoleRequested: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var showRoleMenu by remember { mutableStateOf(false) }
    var users by remember { mutableStateOf(emptyList<UserAccount>()) }
    var logsPage by remember { mutableStateOf(AuditLogsPage()) }
    var selectedUserId by remember { mutableStateOf<Int?>(null) }
    var selectedStatus by remember { mutableStateOf<Int?>(null) }
    var userMenuExpanded by remember { mutableStateOf(false) }
    var statusMenuExpanded by remember { mutableStateOf(false) }
    var expandedLogId by remember { mutableIntStateOf(-1) }
    var offset by remember { mutableIntStateOf(0) }
    var refreshVersion by remember { mutableIntStateOf(0) }
    var loadingUsers by remember { mutableStateOf(false) }
    var loadingLogs by remember { mutableStateOf(false) }
    var accountError by remember { mutableStateOf<String?>(null) }
    var auditError by remember { mutableStateOf<String?>(null) }

    fun loadUsers() {
        scope.launch {
            loadingUsers = true
            accountError = null
            runCatching {
                val response = ApiClient.getService().getUsers()
                if (!response.success || response.data == null) {
                    throw IllegalStateException(response.message ?: "Server tidak mengembalikan daftar akun.")
                }
                response.data
            }.onSuccess { users = it }
                .onFailure { accountError = apiErrorMessage(it, "Gagal memuat akun.") }
            loadingUsers = false
        }
    }

    LaunchedEffect(Unit) { loadUsers() }

    LaunchedEffect(selectedUserId, selectedStatus, offset, refreshVersion) {
        loadingLogs = true
        auditError = null
        runCatching {
            val response = ApiClient.getService().getAuditLogs(
                limit = AUDIT_PAGE_SIZE,
                offset = offset,
                userId = selectedUserId,
                responseStatus = selectedStatus
            )
            if (!response.success || response.data == null) {
                throw IllegalStateException(response.message ?: "Server tidak mengembalikan log aktivitas.")
            }
            response.data
        }.onSuccess { logsPage = it }
            .onFailure { auditError = apiErrorMessage(it, "Gagal memuat log aktivitas.") }
        loadingLogs = false
    }

    val activeUsers = users.count { it.isActive == 1 }

    if (showRoleMenu) {
        RoleMenuBottomSheet(
            role = Role.ADMIN,
            userName = userName,
            onSwitchRoleClick = {
                showRoleMenu = false
                onSwitchRoleRequested()
            },
            onDismiss = { showRoleMenu = false },
            onOpenApiConfig = {
                showRoleMenu = false
                onOpenApiConfig()
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Background,
        topBar = {
            AppTopBar(
                title = "Dashboard Admin",
                subtitle = "Akun dan jejak aktivitas sistem",
                onAvatarClick = { showRoleMenu = true }
            )
        },
        bottomBar = {
            BottomNav(
                currentRoute = NavItem.BERANDA.route,
                role = Role.ADMIN,
                onNavigate = { onNavigate(it.route) }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Outline),
                    colors = CardDefaults.cardColors(containerColor = Surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Pusat Administrasi", color = TextPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Pantau akses pengguna dan rekam request serta response API. Data kredensial disamarkan.", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MetricTile("Akun", users.size.toString(), Modifier.weight(1f))
                            MetricTile("Aktif", activeUsers.toString(), Modifier.weight(1f))
                            MetricTile("Log", logsPage.total.toString(), Modifier.weight(1f))
                        }
                        Button(
                            onClick = { onNavigate("users") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Outlined.ManageAccounts, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text("Kelola Akun")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Log request & response", color = TextPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${logsPage.total} aktivitas tercatat", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    if (loadingLogs || loadingUsers) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Primary, strokeWidth = 2.dp)
                    } else {
                        IconButton(onClick = {
                            loadUsers()
                            refreshVersion++
                        }) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Muat ulang", tint = Primary)
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ExposedDropdownMenuBox(
                        expanded = userMenuExpanded,
                        onExpandedChange = { userMenuExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = users.firstOrNull { it.id == selectedUserId }?.let { "${it.displayName} (@${it.username})" } ?: "Semua akun",
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            label = { Text("Akun") },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            colors = mesTextFieldColors()
                        )
                        ExposedDropdownMenu(expanded = userMenuExpanded, onDismissRequest = { userMenuExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Semua akun") },
                                onClick = {
                                    selectedUserId = null
                                    offset = 0
                                    userMenuExpanded = false
                                }
                            )
                            users.forEach { user ->
                                DropdownMenuItem(
                                    text = { Text("${user.displayName} (@${user.username})") },
                                    onClick = {
                                        selectedUserId = user.id
                                        offset = 0
                                        userMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = statusMenuExpanded,
                        onExpandedChange = { statusMenuExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedStatus?.toString() ?: "Semua",
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            label = { Text("HTTP") },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            colors = mesTextFieldColors()
                        )
                        ExposedDropdownMenu(expanded = statusMenuExpanded, onDismissRequest = { statusMenuExpanded = false }) {
                            auditStatusChoices.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status?.toString() ?: "Semua status") },
                                    onClick = {
                                        selectedStatus = status
                                        offset = 0
                                        statusMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            accountError?.let { item { InlineMessage(it, isError = true) } }
            auditError?.let { item { InlineMessage(it, isError = true) } }

            if (!loadingLogs && auditError == null && logsPage.items.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Outline),
                        colors = CardDefaults.cardColors(containerColor = Surface)
                    ) {
                        Text(
                            "Tidak ada request yang cocok dengan filter ini.",
                            color = TextSecondary,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            items(logsPage.items, key = { it.id }) { log ->
                AuditLogCard(
                    log = log,
                    expanded = expandedLogId == log.id,
                    onToggle = { expandedLogId = if (expandedLogId == log.id) -1 else log.id }
                )
            }

            if (logsPage.total > AUDIT_PAGE_SIZE) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(onClick = { offset = (offset - AUDIT_PAGE_SIZE).coerceAtLeast(0) }, enabled = offset > 0) {
                            Text("Sebelumnya")
                        }
                        Text(
                            "${offset + 1}–${(offset + logsPage.items.size).coerceAtMost(logsPage.total)} dari ${logsPage.total}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Button(
                            onClick = { offset += AUDIT_PAGE_SIZE },
                            enabled = offset + logsPage.items.size < logsPage.total
                        ) { Text("Berikutnya") }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = NeutralContainer,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(value, color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(label, color = TextSecondary, fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
private fun InlineMessage(text: String, isError: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (isError) ErrorContainer else SuccessContainer,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = text,
            color = if (isError) Error else Success,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun AuditLogCard(log: AuditLog, expanded: Boolean, onToggle: () -> Unit) {
    val statusColor = when {
        log.responseStatus >= 500 -> Error
        log.responseStatus >= 400 -> Warning
        else -> Success
    }
    val statusContainer = when {
        log.responseStatus >= 500 -> ErrorContainer
        log.responseStatus >= 400 -> WarningContainer
        else -> SuccessContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Outline),
        colors = CardDefaults.cardColors(containerColor = Surface),
        onClick = onToggle
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        log.displayName?.takeIf { it.isNotBlank() } ?: log.username?.let { "@$it" } ?: "Tidak terautentikasi",
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        log.userId?.let { Text("Akun #$it", color = TextSecondary, fontSize = 10.sp) }
                        log.role?.takeIf { it.isNotBlank() }?.let { RoleBadge(roleName = Role.fromString(it).displayName) }
                    }
                }
                Surface(color = statusContainer, shape = RoundedCornerShape(9.dp)) {
                    Text(
                        "HTTP ${log.responseStatus}",
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "${log.method}  ${log.path}",
                color = Primary,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(formatAuditDate(log.createdAt), color = TextSecondary, fontSize = 11.sp)
                Text("${log.durationMs} ms", color = TextSecondary, fontSize = 11.sp)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Request ID  ${log.requestId}",
                    color = TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Tutup detail" else "Lihat detail",
                    tint = TextSecondary
                )
            }

            if (expanded) {
                androidx.compose.material3.HorizontalDivider(color = Outline)
                AuditValue("Query", log.queryJson)
                AuditValue("Request", log.requestBody)
                AuditValue("Response", log.responseBody)
                log.clientIp?.takeIf { it.isNotBlank() }?.let { AuditValue("Alamat klien", it) }
            }
        }
    }
}

@Composable
private fun AuditValue(title: String, value: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        SelectionContainer {
            Text(
                text = value?.takeIf { it.isNotBlank() } ?: "(tidak ada data)",
                color = TextPrimary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

private fun formatAuditDate(value: String): String = runCatching {
    Instant.parse(value).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm:ss", Locale("id", "ID")))
}.getOrElse { value.replace('T', ' ').removeSuffix("Z").take(19) }
