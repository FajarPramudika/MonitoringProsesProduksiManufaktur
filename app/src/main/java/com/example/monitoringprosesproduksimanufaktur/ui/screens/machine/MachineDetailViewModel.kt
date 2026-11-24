package com.example.monitoringprosesproduksimanufaktur.ui.screens.machine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.repo.MachineData
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProblemData
import com.example.monitoringprosesproduksimanufaktur.data.repository.AppRepository
import com.example.monitoringprosesproduksimanufaktur.domain.enums.MachineStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MachineDetailViewModel(
    private val machineId: Int,
    private val repository: AppRepository = AppRepository
) : ViewModel() {

    val machine: StateFlow<MachineData?> = repository.lineMachines.map { map ->
        map.values.flatten().find { it.id == machineId }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val activeProblems: StateFlow<List<ProblemData>> = repository.problems.map { list ->
        list.filter { it.machineId == machineId }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val isLoading: StateFlow<Boolean> = repository.isLoading

    fun setMaintenance(isMaintenance: Boolean) {
        viewModelScope.launch {
            val newStatus = if (isMaintenance) MachineStatus.MAINTENANCE else MachineStatus.RUNNING
            repository.updateMachineStatus(machineId, newStatus)
        }
    }
}
