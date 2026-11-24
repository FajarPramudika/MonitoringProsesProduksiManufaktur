package com.example.monitoringprosesproduksimanufaktur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.model.DashboardData
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.data.repository.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: DashboardRepository) : ViewModel() {

    private val _dashboardState = MutableStateFlow<Resource<DashboardData>>(Resource.Loading)
    val dashboardState: StateFlow<Resource<DashboardData>> = _dashboardState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard(date: String? = null) {
        viewModelScope.launch {
            repository.getDashboard(date).collect {
                _dashboardState.value = it
            }
        }
    }
}
