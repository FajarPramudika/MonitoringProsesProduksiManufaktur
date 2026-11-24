package com.example.monitoringprosesproduksimanufaktur

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient
import com.example.monitoringprosesproduksimanufaktur.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootContainer) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setupNavigation()
        setupRoleSelector()
        setupNetworkConfig()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
        binding.bottomNavigation.setupWithNavController(navController)
    }

    private fun setupRoleSelector() {
        val roles = arrayOf("Operator", "Leader", "Teknisi", "Supervisor")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, roles)
        binding.spinnerUserRole.adapter = adapter

        binding.spinnerUserRole.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val currentRole = roles[position]
                Toast.makeText(this@MainActivity, "Beralih ke peran: $currentRole", Toast.LENGTH_SHORT).show()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupNetworkConfig() {
        binding.btnNetworkConfig.setOnClickListener {
            val currentUrl = ApiClient.getBaseUrl(this)
            val editText = EditText(this).apply {
                setText(currentUrl)
                setHint("http://10.0.2.2:3000/api/")
                setSelection(text.length)
            }

            AlertDialog.Builder(this)
                .setTitle("Konfigurasi Server REST API")
                .setMessage("Ubah Base URL API backend jika menggunakan perangkat fisik (LAN) atau emulator:")
                .setView(editText)
                .setPositiveButton("Simpan") { _, _ ->
                    val newUrl = editText.text.toString().trim()
                    if (newUrl.isNotEmpty()) {
                        ApiClient.setBaseUrl(this, newUrl)
                        Toast.makeText(this, "Base URL diperbarui: $newUrl", Toast.LENGTH_LONG).show()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}
