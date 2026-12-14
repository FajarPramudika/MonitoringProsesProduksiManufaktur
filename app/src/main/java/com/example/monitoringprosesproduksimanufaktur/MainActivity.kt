package com.example.monitoringprosesproduksimanufaktur

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.monitoringprosesproduksimanufaktur.navigation.AppNavGraph
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Background
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient.init(applicationContext)
        com.example.monitoringprosesproduksimanufaktur.data.remote.SessionManager.init(applicationContext)
        com.example.monitoringprosesproduksimanufaktur.data.remote.SessionManager.user()?.let { user ->
            com.example.monitoringprosesproduksimanufaktur.data.repo.FakeRepository.setSession(
                com.example.monitoringprosesproduksimanufaktur.domain.enums.Role.fromString(user.role), user.displayName
            )
        }
        enableEdgeToEdge()
        setContent {
            MonitoringTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Background
                ) {
                    AppNavGraph()
                }
            }
        }
    }
}
