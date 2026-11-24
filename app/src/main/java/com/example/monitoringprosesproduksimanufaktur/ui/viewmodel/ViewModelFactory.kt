package com.example.monitoringprosesproduksimanufaktur.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient
import com.example.monitoringprosesproduksimanufaktur.data.repository.DashboardRepository
import com.example.monitoringprosesproduksimanufaktur.data.repository.LineRepository
import com.example.monitoringprosesproduksimanufaktur.data.repository.ProblemRepository
import com.example.monitoringprosesproduksimanufaktur.data.repository.ProductionRepository

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {

    private val apiService by lazy { ApiClient.getService(context) }
    private val dashboardRepository by lazy { DashboardRepository(apiService) }
    private val lineRepository by lazy { LineRepository(apiService) }
    private val productionRepository by lazy { ProductionRepository(apiService) }
    private val problemRepository by lazy { ProblemRepository(apiService) }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> {
                DashboardViewModel(dashboardRepository) as T
            }
            modelClass.isAssignableFrom(MonitoringViewModel::class.java) -> {
                MonitoringViewModel(lineRepository) as T
            }
            modelClass.isAssignableFrom(ProductionViewModel::class.java) -> {
                ProductionViewModel(productionRepository, lineRepository) as T
            }
            modelClass.isAssignableFrom(ProblemViewModel::class.java) -> {
                ProblemViewModel(problemRepository, lineRepository) as T
            }
            modelClass.isAssignableFrom(HistoryViewModel::class.java) -> {
                HistoryViewModel(productionRepository, problemRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
