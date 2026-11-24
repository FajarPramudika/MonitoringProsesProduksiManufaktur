package com.example.monitoringprosesproduksimanufaktur.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.repo.DashboardSummary
import com.example.monitoringprosesproduksimanufaktur.data.repo.LineData
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProblemData
import com.example.monitoringprosesproduksimanufaktur.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: AppRepository = AppRepository
) : ViewModel() {

    val summary: StateFlow<DashboardSummary> = repository.dashboardSummary
    val lines: StateFlow<List<LineData>> = repository.lines
    val problems: StateFlow<List<ProblemData>> = repository.problems
    val isLoading: StateFlow<Boolean> = repository.isLoading
    val isOffline: StateFlow<Boolean> = repository.isOffline
    val errorMessage: StateFlow<String?> = repository.errorMessage

    init {
        refresh()
        repository.startAutoRefresh(viewModelScope, intervalMs = 20000L)
    }

    fun refresh() {
        viewModelScope.launch {
            repository.refreshAll()
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.stopAutoRefresh()
    }
}
