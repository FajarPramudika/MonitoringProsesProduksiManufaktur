package com.example.monitoringprosesproduksimanufaktur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.model.Line
import com.example.monitoringprosesproduksimanufaktur.data.model.LineMachinesResponse
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.data.repository.LineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MonitoringViewModel(private val repository: LineRepository) : ViewModel() {

    private val _linesState = MutableStateFlow<Resource<List<Line>>>(Resource.Loading)
    val linesState: StateFlow<Resource<List<Line>>> = _linesState.asStateFlow()

    private val _lineMachinesState = MutableStateFlow<Resource<LineMachinesResponse>>(Resource.Loading)
    val lineMachinesState: StateFlow<Resource<LineMachinesResponse>> = _lineMachinesState.asStateFlow()

    private var currentShift: Int? = null

    init {
        loadLines()
    }

    fun loadLines(shift: Int? = currentShift) {
        currentShift = shift
        viewModelScope.launch {
            repository.getLines(shift = shift).collect {
                _linesState.value = it
            }
        }
    }

    fun loadLineMachines(lineId: Int) {
        viewModelScope.launch {
            repository.getLineMachines(lineId).collect {
                _lineMachinesState.value = it
            }
        }
    }
}
