package com.example.monitoringprosesproduksimanufaktur.data.repository

import com.example.monitoringprosesproduksimanufaktur.data.model.Line
import com.example.monitoringprosesproduksimanufaktur.data.model.LineMachinesResponse
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class LineRepository(private val apiService: ApiService) {

    fun getLines(date: String? = null, shift: Int? = null): Flow<Resource<List<Line>>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.getLines(date, shift)
            if (response.success && response.data != null) {
                emit(Resource.Success(response.data))
            } else {
                emit(Resource.Error(response.message ?: "Gagal memuat data line"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Koneksi gagal: ${e.localizedMessage ?: "Tidak dapat terhubung ke server"}", e))
        }
    }.flowOn(Dispatchers.IO)

    fun getLineMachines(lineId: Int, date: String? = null): Flow<Resource<LineMachinesResponse>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.getLineMachines(lineId, date)
            if (response.success && response.data != null) {
                emit(Resource.Success(response.data))
            } else {
                emit(Resource.Error(response.message ?: "Gagal memuat data mesin line"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Koneksi gagal: ${e.localizedMessage ?: "Tidak dapat memuat detail mesin"}", e))
        }
    }.flowOn(Dispatchers.IO)
}
