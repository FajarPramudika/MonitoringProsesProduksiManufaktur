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
import kotlinx.coroutines.Job
import java.io.File

class ReportProblemViewModel(
    private val repository: AppRepository = AppRepository
) : ViewModel() {

    val lines: StateFlow<List<LineData>> = repository.lines
    val lineMachines = repository.lineMachines
    val loadedMachineLines = repository.loadedMachineLines

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _photoUploadFailed = MutableStateFlow(false)
    val photoUploadFailed: StateFlow<Boolean> = _photoUploadFailed.asStateFlow()

    private var cachedPhotoFile: File? = null
    private var cachedPhotoUrl: String? = null
    private var machineLoadJob: Job? = null
    private val _loadingMachineLineId = MutableStateFlow<Int?>(null)
    val loadingMachineLineId: StateFlow<Int?> = _loadingMachineLineId.asStateFlow()

    private val _machineLoadError = MutableStateFlow<String?>(null)
    val machineLoadError: StateFlow<String?> = _machineLoadError.asStateFlow()

    fun loadMachines(lineId: Int) {
        machineLoadJob?.cancel()
        machineLoadJob = viewModelScope.launch {
            _loadingMachineLineId.value = lineId
            _machineLoadError.value = null
            val result = repository.refreshLineMachines(lineId)
            if (result.isFailure && lineId !in repository.loadedMachineLines.value) {
                _machineLoadError.value = result.exceptionOrNull()?.message ?: "Gagal memuat daftar mesin."
            }
            if (_loadingMachineLineId.value == lineId) _loadingMachineLineId.value = null
        }
    }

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
        onSuccess: (ProblemData) -> Unit
    ) {
        viewModelScope.launch {
            _isSending.value = true
            _errorMessage.value = null
            _photoUploadFailed.value = false

            var photoUrl: String? = null
            if (photoFile != null && photoFile.exists() && !skipPhotoOnFail) {
                if (photoFile == cachedPhotoFile && cachedPhotoUrl != null) {
                    photoUrl = cachedPhotoUrl
                } else {
                    val uploadResult = repository.uploadPhoto(photoFile)
                    if (uploadResult.isFailure) {
                        _isSending.value = false
                        _photoUploadFailed.value = true
                        _errorMessage.value = uploadResult.exceptionOrNull()?.message
                            ?: "Gagal mengunggah foto bukti. Coba lagi atau kirim tanpa foto."
                        return@launch
                    }
                    photoUrl = uploadResult.getOrThrow()
                    cachedPhotoFile = photoFile
                    cachedPhotoUrl = photoUrl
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
                cachedPhotoFile = null
                cachedPhotoUrl = null
                onSuccess(res.getOrThrow())
            } else {
                _errorMessage.value = res.exceptionOrNull()?.message ?: "Gagal mengirim laporan problem"
            }
        }
    }
}
