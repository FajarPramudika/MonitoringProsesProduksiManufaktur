package com.example.monitoringprosesproduksimanufaktur.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient
import com.example.monitoringprosesproduksimanufaktur.data.remote.apiErrorMessage
import com.example.monitoringprosesproduksimanufaktur.data.remote.SessionManager
import com.example.monitoringprosesproduksimanufaktur.data.repo.FakeRepository
import com.example.monitoringprosesproduksimanufaktur.domain.enums.Role
import com.example.monitoringprosesproduksimanufaktur.ui.components.mesTextFieldColors
import com.example.monitoringprosesproduksimanufaktur.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onOpenApiConfig: () -> Unit, onLoggedIn: () -> Unit, modifier: Modifier = Modifier) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier.fillMaxSize().background(Background).imePadding().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("MES", color = Primary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("Manufacturing Production Monitoring", color = TextSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(28.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Surface)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Masuk ke akun", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(username, { username = it; error = null }, Modifier.fillMaxWidth(), label = { Text("Username") }, singleLine = true, enabled = !loading, colors = mesTextFieldColors())
                OutlinedTextField(
                    password, { password = it; error = null }, Modifier.fillMaxWidth(), label = { Text("Kata sandi") }, singleLine = true,
                    enabled = !loading,
                    colors = mesTextFieldColors(),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, "Tampilkan kata sandi") } }
                )
                error?.let { Text(it, color = com.example.monitoringprosesproduksimanufaktur.ui.theme.Error, fontSize = 13.sp) }
                Button(
                    onClick = {
                        if (username.isBlank() || password.isBlank()) { error = "Masukkan username dan kata sandi."; return@Button }
                        scope.launch {
                            loading = true; error = null
                            try {
                                SessionManager.clear()
                                val response = ApiClient.getService().login(mapOf("username" to username.trim(), "password" to password))
                                if (!response.success) throw IllegalStateException(response.message ?: "Login ditolak oleh server.")
                                val payload = checkNotNull(response.data) { "Respons login tidak lengkap." }
                                val token = payload.token?.takeIf { it.isNotBlank() }
                                    ?: throw IllegalStateException("Server tidak mengirim token login.")
                                val user = payload.resolvedUser()
                                    ?: throw IllegalStateException("Server tidak mengirim profil user lengkap (id, username, display_name, role).")
                                SessionManager.save(token, user)
                                FakeRepository.setSession(Role.fromString(user.role), user.displayName)
                                password = ""
                                onLoggedIn()
                            } catch (e: Exception) {
                                error = apiErrorMessage(e, "Tidak dapat menghubungi server.")
                            } finally { loading = false }
                        }
                    }, Modifier.fillMaxWidth().height(52.dp), enabled = !loading, shape = RoundedCornerShape(12.dp)
                ) {
                    if (loading) CircularProgressIndicator(Modifier.size(22.dp), color = OnPrimary, strokeWidth = 2.dp)
                    else Text("Masuk", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
        TextButton(onClick = onOpenApiConfig, modifier = Modifier.padding(top = 8.dp)) { Text("Pengaturan koneksi server") }
    }
}
