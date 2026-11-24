package com.example.monitoringprosesproduksimanufaktur.ui.screens.problem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProblemData
import com.example.monitoringprosesproduksimanufaktur.data.repository.AppRepository
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProblemDetailViewModel(
    private val problemId: String,
    private val repository: AppRepository = AppRepository
) : ViewModel() {

    val problem: StateFlow<ProblemData?> = repository.problems.map { list ->
        list.find { it.id == problemId }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun updateStatus(newStatus: ProblemStatus, updatedBy: String) {
        viewModelScope.launch {
            repository.updateProblemStatus(problemId, newStatus, updatedBy)
        }
    }

    fun deleteProblem(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteProblem(problemId)
            onDeleted()
        }
    }
}
