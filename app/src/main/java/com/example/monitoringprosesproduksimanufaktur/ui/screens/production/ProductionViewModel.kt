package com.example.monitoringprosesproduksimanufaktur.ui.screens.production

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoringprosesproduksimanufaktur.data.repo.LineData
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProductionRecordData
import com.example.monitoringprosesproduksimanufaktur.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductionViewModel(
    private val repository: AppRepository = AppRepository
) : ViewModel() {

    val lines: StateFlow<List<LineData>> = repository.lines
    val records: StateFlow<List<ProductionRecordData>> = repository.productionRecords

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _submitResult = MutableStateFlow<String?>(null)
    val submitResult: StateFlow<String?> = _submitResult.asStateFlow()

    fun submitProduction(
        lineId: Int,
        machineId: Int?,
        productionDate: String,
        shift: Int,
        productionTime: String,
        productionOk: Int,
        rejectQty: Int,
        operatorName: String,
        notes: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.submitProductionRecord(
                lineId = lineId,
                machineId = machineId,
                productionDate = productionDate,
                shift = shift,
                productionTime = productionTime,
                productionOk = productionOk,
                rejectQty = rejectQty,
                operatorName = operatorName,
                notes = notes
            )
            _isSubmitting.value = false
            if (res.isSuccess) {
                _submitResult.value = "Data produksi berhasil disimpan!"
                onSuccess()
            } else {
                _submitResult.value = res.exceptionOrNull()?.message ?: "Gagal menyimpan data produksi."
            }
        }
    }
}
