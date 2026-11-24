package com.example.monitoringprosesproduksimanufaktur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.model.MachineProblem
import com.example.monitoringprosesproduksimanufaktur.data.model.ProductionRecord
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.data.repository.ProblemRepository
import com.example.monitoringprosesproduksimanufaktur.data.repository.ProductionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val productionRepository: ProductionRepository,
    private val problemRepository: ProblemRepository
) : ViewModel() {

    private val _productionHistory = MutableStateFlow<Resource<List<ProductionRecord>>>(Resource.Loading)
    val productionHistory: StateFlow<Resource<List<ProductionRecord>>> = _productionHistory.asStateFlow()

    private val _problemHistory = MutableStateFlow<Resource<List<MachineProblem>>>(Resource.Loading)
    val problemHistory: StateFlow<Resource<List<MachineProblem>>> = _problemHistory.asStateFlow()

    init {
        loadProductionHistory()
        loadProblemHistory()
    }

    fun loadProductionHistory(lineId: Int? = null, date: String? = null, shift: Int? = null) {
        viewModelScope.launch {
            productionRepository.getProductionRecords(lineId = lineId, date = date, shift = shift).collect {
                _productionHistory.value = it
            }
        }
    }

    fun loadProblemHistory(lineId: Int? = null, status: String? = null, date: String? = null) {
        viewModelScope.launch {
            problemRepository.getProblems(lineId = lineId, status = status, date = date).collect {
                _problemHistory.value = it
            }
        }
    }
}
