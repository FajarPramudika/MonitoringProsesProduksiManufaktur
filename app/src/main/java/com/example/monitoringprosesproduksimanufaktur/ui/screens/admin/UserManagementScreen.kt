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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.data.model.UserAccount
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient
import com.example.monitoringprosesproduksimanufaktur.data.remote.SessionManager
import com.example.monitoringprosesproduksimanufaktur.data.remote.apiErrorMessage
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.components.AppTopBar
import com.example.monitoringprosesproduksimanufaktur.ui.components.BottomNav
import com.example.monitoringprosesproduksimanufaktur.ui.components.NavItem
import com.example.monitoringprosesproduksimanufaktur.ui.components.PrimaryButton
import com.example.monitoringprosesproduksimanufaktur.ui.components.RoleBadge
import com.example.monitoringprosesproduksimanufaktur.ui.components.mesTextFieldColors
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.ErrorContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.NeutralContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Success
import com.example.monitoringprosesproduksimanufaktur.ui.theme.SuccessContainer
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface as AppSurface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagementScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var users by remember { mutableStateOf(emptyList<UserAccount>()) }
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(Role.OPERATOR) }
    var expanded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var messageIsError by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var loadingUsers by remember { mutableStateOf(false) }
    var savingPasswordFor by remember { mutableStateOf<Int?>(null) }
    var updatingUserId by remember { mutableStateOf<Int?>(null) }

    fun showMessage(text: String, isError: Boolean = false) {
        message = text
        messageIsError = isError
        scope.launch { snackbarHostState.showSnackbar(text) }
    }

    fun loadUsers() {
        scope.launch {
            loadingUsers = true
            runCatching {
                val response = ApiClient.getService().getUsers()
                if (!response.success || response.data == null) {
                    throw IllegalStateException(response.message ?: "Server tidak mengembalikan daftar akun.")
                }
                response.data
            }
                .onSuccess { users = it }
                .onFailure { showMessage(apiErrorMessage(it, "Gagal memuat daftar akun."), true) }
            loadingUsers = false
        }
    }

    LaunchedEffect(Unit) { loadUsers() }

    Scaffold(
        containerColor = Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AppTopBar(
                title = "Kelola Akun",
                subtitle = "Akun dan akses pengguna",
                showBackButton = true,
                onBackClick = onBack,
                showAvatar = false
            )
        },
        bottomBar = {
            BottomNav(
                currentRoute = NavItem.ACCOUNTS.route,
                role = Role.ADMIN,
                onNavigate = { onNavigate(it.route) }
            )
        }
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Outline),
                    colors = CardDefaults.cardColors(containerColor = AppSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Buat akun pengguna",
                                color = TextPrimary,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Tetapkan username, role, dan kata sandi awal.",
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it; message = null },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Username") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            enabled = !busy,
                            colors = mesTextFieldColors()
                        )
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it; message = null },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Nama tampilan") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            enabled = !busy,
                            colors = mesTextFieldColors()
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; message = null },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Kata sandi awal") },
                            supportingText = { Text("Minimal 10 karakter") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            enabled = !busy,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = if (passwordVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                                    )
                                }
                            },
                            colors = mesTextFieldColors()
                        )

                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = it }
                        ) {
                            OutlinedTextField(
                                value = role.displayName,
                                onValueChange = {},
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                    .fillMaxWidth(),
                                readOnly = true,
                                label = { Text("Role") },
                                singleLine = true,
                                shape = MaterialTheme.shapes.small,
                                colors = mesTextFieldColors()
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                Role.values().filter { it != Role.ADMIN }.forEach { item ->
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text(item.displayName) },
                                        onClick = {
                                            role = item
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }

                        message?.let { text ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = if (messageIsError) ErrorContainer else SuccessContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = text,
                                    color = if (messageIsError) Error else Success,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }

                        PrimaryButton(
                            text = "Buat Akun",
                            onClick = {
                                if (password.length < 10 || username.isBlank() || displayName.isBlank()) {
                                    showMessage("Lengkapi data dan gunakan kata sandi minimal 10 karakter.", true)
                                    return@PrimaryButton
                                }
                                scope.launch {
                                    busy = true
                                    runCatching {
                                        val response = ApiClient.getService().createUser(
                                            mapOf(
                                                "username" to username.trim(),
                                                "display_name" to displayName.trim(),
                                                "password" to password,
                                                "role" to role.name
                                            )
                                        )
                                        if (!response.success || response.data == null) {
                                            throw IllegalStateException(response.message ?: "Server tidak mengonfirmasi pembuatan akun.")
                                        }
                                        response
                                    }.onSuccess { response ->
                                        showMessage(response.message ?: "Akun berhasil dibuat.")
                                        username = ""
                                        displayName = ""
                                        password = ""
                                        passwordVisible = false
                                        loadUsers()
                                    }.onFailure {
                                        showMessage(apiErrorMessage(it, "Gagal membuat akun."), true)
                                    }
                                    busy = false
                                }
                            },
                            enabled = !busy,
                            isLoading = busy
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Akun terdaftar",
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${users.size} akun",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (loadingUsers) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }

            if (!loadingUsers && users.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Outline),
                        colors = CardDefaults.cardColors(containerColor = AppSurface)
                    ) {
                        Text(
                            text = "Belum ada akun yang dapat ditampilkan.",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            items(users, key = { it.id }) { user ->
                var newPassword by remember(user.id) { mutableStateOf("") }
                var passwordFormOpen by remember(user.id) { mutableStateOf(false) }
                val active = user.isActive == 1
                val isCurrentAccount = SessionManager.user()?.id == user.id

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Outline),
                    colors = CardDefaults.cardColors(containerColor = AppSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                color = com.example.monitoringprosesproduksimanufaktur.ui.theme.PrimaryContainer,
                                shape = CircleShape
                            ) {
                                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = user.displayName.trim().take(1).uppercase().ifBlank { "?" },
                                        color = com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = user.displayName,
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "@${user.username}",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                RoleBadge(roleName = Role.fromString(user.role).displayName)
                                Surface(
                                    color = if (active) SuccessContainer else NeutralContainer,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = if (active) "Aktif" else "Nonaktif",
                                        color = if (active) Success else TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = Outline)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = { passwordFormOpen = !passwordFormOpen },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (passwordFormOpen) "Tutup" else "Ubah sandi", maxLines = 1)
                            }
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        updatingUserId = user.id
                                        runCatching {
                                            ApiClient.getService().updateUser(
                                                user.id,
                                                mapOf("is_active" to !active)
                                            )
                                        }.onSuccess { response ->
                                            if (!response.success) {
                                                showMessage(response.message ?: "Server menolak perubahan status akun.", true)
                                                return@onSuccess
                                            }
                                            showMessage(response.message ?: if (active) "Akun dinonaktifkan." else "Akun diaktifkan.")
                                            loadUsers()
                                        }.onFailure {
                                            showMessage(apiErrorMessage(it, "Gagal memperbarui status akun."), true)
                                        }
                                        updatingUserId = null
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                enabled = updatingUserId != user.id && !(isCurrentAccount && active),
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = if (active) Error else Success
                                )
                            ) {
                                Text(when {
                                    updatingUserId == user.id -> "Memproses…"
                                    isCurrentAccount && active -> "Akun saat ini"
                                    active -> "Nonaktifkan"
                                    else -> "Aktifkan"
                                }, maxLines = 1)
                            }
                        }

                        if (passwordFormOpen) {
                            Spacer(Modifier.height(1.dp))
                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it; message = null },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Kata sandi baru") },
                                supportingText = { Text("Minimal 10 karakter") },
                                singleLine = true,
                                shape = MaterialTheme.shapes.small,
                                visualTransformation = PasswordVisualTransformation(),
                                enabled = savingPasswordFor != user.id,
                                colors = mesTextFieldColors()
                            )
                            PrimaryButton(
                                text = "Simpan Kata Sandi",
                                onClick = {
                                    if (newPassword.length < 10) {
                                        showMessage("Kata sandi baru minimal 10 karakter.", true)
                                        return@PrimaryButton
                                    }
                                    scope.launch {
                                        savingPasswordFor = user.id
                                        runCatching {
                                            val response = ApiClient.getService().updateUser(
                                                user.id,
                                                mapOf("password" to newPassword)
                                            )
                                            if (!response.success) throw IllegalStateException(response.message ?: "Server menolak perubahan kata sandi.")
                                            response
                                        }.onSuccess { response ->
                                            showMessage(response.message ?: "Kata sandi akun ${user.username} diperbarui.")
                                            newPassword = ""
                                            passwordFormOpen = false
                                        }.onFailure {
                                            showMessage(apiErrorMessage(it, "Gagal memperbarui kata sandi."), true)
                                        }
                                        savingPasswordFor = null
                                    }
                                },
                                enabled = savingPasswordFor != user.id,
                                isLoading = savingPasswordFor == user.id
                            )
                        }
                    }
                }
            }
        }
    }
}
