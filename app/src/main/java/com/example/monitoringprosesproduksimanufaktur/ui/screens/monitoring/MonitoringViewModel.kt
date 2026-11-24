package com.example.monitoringprosesproduksimanufaktur.ui.screens.monitoring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.repo.LineData
import com.example.monitoringprosesproduksimanufaktur.data.repository.AppRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MonitoringViewModel(
    private val repository: AppRepository = AppRepository
) : ViewModel() {

    val lines: StateFlow<List<LineData>> = repository.lines
    val isLoading: StateFlow<Boolean> = repository.isLoading
    val errorMessage: StateFlow<String?> = repository.errorMessage

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            repository.refreshAll()
        }
    }
}
