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

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _photoUploadFailed = MutableStateFlow(false)
    val photoUploadFailed: StateFlow<Boolean> = _photoUploadFailed.asStateFlow()

    fun clearError() {
        _errorMessage.value = null
        _photoUploadFailed.value = false
    }

    fun reportProblem(
        lineId: Int,
        machineId: Int,
        category: ProblemCategory,
        description: String,
        impact: ProblemImpact,
        reportedBy: String,
        photoFile: File? = null,
        skipPhotoOnFail: Boolean = false,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSending.value = true
            _errorMessage.value = null
            _photoUploadFailed.value = false

            var photoUrl: String? = null
            if (photoFile != null && photoFile.exists() && !skipPhotoOnFail) {
                photoUrl = repository.uploadPhoto(photoFile)
                if (photoUrl == null) {
                    _isSending.value = false
                    _photoUploadFailed.value = true
                    _errorMessage.value = "Gagal mengunggah foto bukti. Coba lagi atau kirim tanpa foto."
                    return@launch
                }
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
            } else {
                _errorMessage.value = res.exceptionOrNull()?.message ?: "Gagal mengirim laporan problem"
            }
        }
    }
}
