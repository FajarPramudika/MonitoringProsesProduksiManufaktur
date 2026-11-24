package com.example.monitoringprosesproduksimanufaktur.data.repository

import com.example.monitoringprosesproduksimanufaktur.data.model.DashboardData
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class DashboardRepository(private val apiService: ApiService) {

    fun getDashboard(date: String? = null): Flow<Resource<DashboardData>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.getDashboard(date)
            if (response.success && response.data != null) {
                emit(Resource.Success(response.data))
            } else {
                emit(Resource.Error(response.message ?: "Gagal memuat ringkasan dashboard"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Koneksi gagal: ${e.localizedMessage ?: "Tidak dapat menghubungi server"}", e))
        }
    }.flowOn(Dispatchers.IO)
}
