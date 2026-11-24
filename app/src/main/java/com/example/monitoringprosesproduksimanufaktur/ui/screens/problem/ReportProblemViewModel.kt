package com.example.monitoringprosesproduksimanufaktur.ui.screens.problem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.repo.LineData
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProblemData
import com.example.monitoringprosesproduksimanufaktur.data.repository.AppRepository
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemCategory
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemImpact
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class ReportProblemViewModel(
    private val repository: AppRepository = AppRepository
) : ViewModel() {

    val lines: StateFlow<List<LineData>> = repository.lines

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    fun reportProblem(
        lineId: Int,
        machineId: Int,
        category: ProblemCategory,
        description: String,
        impact: ProblemImpact,
        reportedBy: String,
        photoFile: File? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSending.value = true
            var photoUrl: String? = null
            if (photoFile != null && photoFile.exists()) {
                photoUrl = repository.uploadPhoto(photoFile)
            }
            val res = repository.submitProblem(
                lineId = lineId,
                machineId = machineId,
                category = category,
                description = description,
                impact = impact,
                reportedBy = reportedBy,
                photoUrl = photoUrl
            )
            _isSending.value = false
            if (res.isSuccess) {
                onSuccess()
            }
        }
    }
}
