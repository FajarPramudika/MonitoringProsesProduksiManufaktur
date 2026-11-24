package com.example.monitoringprosesproduksimanufaktur.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProblemData
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProductionRecordData
import com.example.monitoringprosesproduksimanufaktur.data.repository.AppRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val repository: AppRepository = AppRepository
) : ViewModel() {

    val productionRecords: StateFlow<List<ProductionRecordData>> = repository.productionRecords
    val problems: StateFlow<List<ProblemData>> = repository.problems
    val isLoading: StateFlow<Boolean> = repository.isLoading

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            repository.refreshAll()
        }
    }
}
