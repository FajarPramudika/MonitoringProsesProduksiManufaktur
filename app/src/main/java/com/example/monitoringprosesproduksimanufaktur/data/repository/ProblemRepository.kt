package com.example.monitoringprosesproduksimanufaktur.data.repository

import com.example.monitoringprosesproduksimanufaktur.data.model.MachineProblem
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MultipartBody
import java.io.File

class ProblemRepository(private val apiService: ApiService) {

    fun getProblems(
        lineId: Int? = null,
        machineId: Int? = null,
        status: String? = null,
        date: String? = null
    ): Flow<Resource<List<MachineProblem>>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.getProblems(lineId, machineId, status, date)
            if (response.success && response.data != null) {
                emit(Resource.Success(response.data))
            } else {
                emit(Resource.Error(response.message ?: "Gagal memuat daftar problem"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Koneksi gagal: ${e.localizedMessage ?: "Tidak dapat menghubungi server"}", e))
        }
    }.flowOn(Dispatchers.IO)

    fun submitProblem(
        lineId: Int,
        machineId: Int,
        category: String,
        description: String,
        impact: String,
        reportedBy: String,
        photoUrl: String? = null
    ): Flow<Resource<MachineProblem>> = flow {
        emit(Resource.Loading)
        try {
            val body = mapOf(
                "line_id" to lineId,
                "machine_id" to machineId,
                "problem_category" to category,
                "description" to description,
                "impact" to impact,
                "reported_by" to reportedBy,
                "photo_url" to photoUrl
            )
            val response = apiService.createProblem(body)
            if (response.success && response.data != null) {
                emit(Resource.Success(response.data))
            } else {
                emit(Resource.Error(response.message ?: "Gagal melaporkan problem mesin"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Gagal mengirim laporan: ${e.localizedMessage ?: "Error koneksi"}", e))
        }
    }.flowOn(Dispatchers.IO)

    fun updateProblemStatus(
        problemId: Int,
        newStatus: String,
        updatedBy: String
    ): Flow<Resource<MachineProblem>> = flow {
        emit(Resource.Loading)
        try {
            val body = mapOf(
                "problem_status" to newStatus,
                "updated_by" to updatedBy
            )
            val response = apiService.updateProblemStatus(problemId, body)
            if (response.success && response.data != null) {
                emit(Resource.Success(response.data))
            } else {
                emit(Resource.Error(response.message ?: "Gagal memperbarui status problem"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Gagal memperbarui status: ${e.localizedMessage ?: "Error koneksi"}", e))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun uploadPhoto(photoPart: MultipartBody.Part): String? {
        return try {
            val response = apiService.uploadPhoto(photoPart)
            if (response.success && response.data != null) {
                response.data["photo_url"] as? String
            } else null
        } catch (e: Exception) {
            null
        }
    }
}
