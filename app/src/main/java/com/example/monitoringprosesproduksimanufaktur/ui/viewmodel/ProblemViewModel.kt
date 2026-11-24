package com.example.monitoringprosesproduksimanufaktur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.model.Line
import com.example.monitoringprosesproduksimanufaktur.data.model.MachineProblem
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.data.repository.LineRepository
import com.example.monitoringprosesproduksimanufaktur.data.repository.ProblemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

class ProblemViewModel(
    private val problemRepository: ProblemRepository,
    private val lineRepository: LineRepository
) : ViewModel() {

    private val _problemsState = MutableStateFlow<Resource<List<MachineProblem>>>(Resource.Loading)
    val problemsState: StateFlow<Resource<List<MachineProblem>>> = _problemsState.asStateFlow()

    private val _submitState = MutableStateFlow<Resource<MachineProblem>?>(null)
    val submitState: StateFlow<Resource<MachineProblem>?> = _submitState.asStateFlow()

    private val _lines = MutableStateFlow<List<Line>>(emptyList())
    val lines: StateFlow<List<Line>> = _lines.asStateFlow()

    init {
        loadLines()
        loadProblems()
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

    fun loadProblems(lineId: Int? = null, status: String? = null) {
        viewModelScope.launch {
            problemRepository.getProblems(lineId = lineId, status = status).collect {
                _problemsState.value = it
            }
        }
    }

    fun submitProblem(
        lineId: Int,
        machineId: Int,
        category: String,
        description: String,
        impact: String,
        reportedBy: String,
        photoPart: MultipartBody.Part? = null
    ) {
        viewModelScope.launch {
            _submitState.value = Resource.Loading
            var photoUrl: String? = null
            if (photoPart != null) {
                photoUrl = problemRepository.uploadPhoto(photoPart)
            }

            problemRepository.submitProblem(
                lineId, machineId, category, description, impact, reportedBy, photoUrl
            ).collect {
                _submitState.value = it
            }
        }
    }

    fun updateStatus(problemId: Int, newStatus: String, updatedBy: String) {
        viewModelScope.launch {
            problemRepository.updateProblemStatus(problemId, newStatus, updatedBy).collect {
                if (it is Resource.Success) {
                    // Refresh problems list
                    loadProblems()
                }
            }
        }
    }

    fun resetSubmitState() {
        _submitState.value = null
    }
}
