package com.example.monitoringprosesproduksimanufaktur.data.repository

import com.example.monitoringprosesproduksimanufaktur.data.model.ProductionRecord
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class ProductionRepository(private val apiService: ApiService) {

    fun getProductionRecords(
        lineId: Int? = null,
        machineId: Int? = null,
        date: String? = null,
        shift: Int? = null
    ): Flow<Resource<List<ProductionRecord>>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.getProductionRecords(lineId, machineId, date, shift)
            if (response.success && response.data != null) {
                emit(Resource.Success(response.data))
            } else {
                emit(Resource.Error(response.message ?: "Gagal memuat histori produksi"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Koneksi gagal: ${e.localizedMessage ?: "Gagal menghubungi server"}", e))
        }
    }.flowOn(Dispatchers.IO)

    fun submitProduction(
        lineId: Int,
        machineId: Int?,
        productionDate: String,
        shift: Int,
        productionTime: String,
        productionOk: Int,
        rejectQty: Int,
        operatorName: String,
        notes: String?
    ): Flow<Resource<ProductionRecord>> = flow {
        emit(Resource.Loading)
        try {
            val body = mapOf(
                "line_id" to lineId,
                "machine_id" to machineId,
                "production_date" to productionDate,
                "shift" to shift,
                "production_time" to productionTime,
                "production_ok" to productionOk,
                "reject_qty" to rejectQty,
                "operator_name" to operatorName,
                "notes" to notes
            )
            val response = apiService.createProductionRecord(body)
            if (response.success && response.data != null) {
                emit(Resource.Success(response.data))
            } else {
                emit(Resource.Error(response.message ?: "Gagal menyimpan input produksi"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Gagal menyimpan produksi: ${e.localizedMessage ?: "Error jaringan"}", e))
        }
    }.flowOn(Dispatchers.IO)
}
