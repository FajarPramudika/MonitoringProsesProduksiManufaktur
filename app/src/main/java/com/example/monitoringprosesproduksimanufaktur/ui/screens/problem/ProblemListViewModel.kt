package com.example.monitoringprosesproduksimanufaktur.ui.screens.problem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProblemData
import com.example.monitoringprosesproduksimanufaktur.data.repository.AppRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProblemListViewModel(
    private val repository: AppRepository = AppRepository
) : ViewModel() {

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
