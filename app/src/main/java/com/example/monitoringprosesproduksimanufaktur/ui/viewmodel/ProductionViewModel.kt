package com.example.monitoringprosesproduksimanufaktur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.model.Line
import com.example.monitoringprosesproduksimanufaktur.data.model.ProductionRecord
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.data.repository.LineRepository
import com.example.monitoringprosesproduksimanufaktur.data.repository.ProductionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductionViewModel(
    private val productionRepository: ProductionRepository,
    private val lineRepository: LineRepository
) : ViewModel() {

    private val _lines = MutableStateFlow<List<Line>>(emptyList())
    val lines: StateFlow<List<Line>> = _lines.asStateFlow()

    private val _submitState = MutableStateFlow<Resource<ProductionRecord>?>(null)
    val submitState: StateFlow<Resource<ProductionRecord>?> = _submitState.asStateFlow()

    init {
        loadLines()
    }

    fun loadLines() {
        viewModelScope.launch {
            lineRepository.getLines().collect { resource ->
                if (resource is Resource.Success) {
                    _lines.value = resource.data
                }
            }
        }
    }

    fun submitProduction(
        lineId: Int,
        machineId: Int?,
        productionDate: String,
        shift: Int,
        productionTime: String,
        productionOk: Int,
        rejectQty: Int,
        operatorName: String,
        notes: String?
    ) {
        viewModelScope.launch {
            productionRepository.submitProduction(
                lineId, machineId, productionDate, shift, productionTime,
                productionOk, rejectQty, operatorName, notes
            ).collect {
                _submitState.value = it
            }
        }
    }

    fun resetSubmitState() {
        _submitState.value = null
    }
}
