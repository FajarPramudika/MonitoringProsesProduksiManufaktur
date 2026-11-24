package com.example.monitoringprosesproduksimanufaktur.ui.screens.monitoring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.repo.LineData
import com.example.monitoringprosesproduksimanufaktur.data.repo.MachineData
import com.example.monitoringprosesproduksimanufaktur.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LineDetailViewModel(
    private val lineId: Int,
    private val repository: AppRepository = AppRepository
) : ViewModel() {

    val line: StateFlow<LineData?> = repository.lines.map { list ->
        list.find { it.id == lineId }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val machines: StateFlow<List<MachineData>> = repository.lineMachines.map { map ->
        map[lineId] ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val isLoading: StateFlow<Boolean> = repository.isLoading
    val errorMessage: StateFlow<String?> = repository.errorMessage

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            repository.refreshLineMachines(lineId)
        }
    }
}
