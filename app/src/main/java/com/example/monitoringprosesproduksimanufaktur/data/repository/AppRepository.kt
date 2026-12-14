package com.example.monitoringprosesproduksimanufaktur.data.repository

import com.example.monitoringprosesproduksimanufaktur.data.model.*
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient
import com.example.monitoringprosesproduksimanufaktur.data.remote.apiErrorMessage
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiService
import com.example.monitoringprosesproduksimanufaktur.data.repo.DashboardSummary
import com.example.monitoringprosesproduksimanufaktur.data.repo.FakeRepository
import com.example.monitoringprosesproduksimanufaktur.data.repo.LineData
import com.example.monitoringprosesproduksimanufaktur.data.repo.MachineData
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProblemData
import com.example.monitoringprosesproduksimanufaktur.data.repo.ProductionRecordData
import com.example.monitoringprosesproduksimanufaktur.domain.enums.LineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.MachineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemCategory
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemImpact
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

data class ConnectionCheckResult(
    val isConnected: Boolean,
    val httpCode: Int = 0,
    val latencyMs: Long = 0,
    val message: String
)

object AppRepository {

    private val _dashboardSummary = MutableStateFlow(DashboardSummary())
    val dashboardSummary: StateFlow<DashboardSummary> = _dashboardSummary.asStateFlow()

    private val _lines = MutableStateFlow(FakeRepository.sampleLines)
    val lines: StateFlow<List<LineData>> = _lines.asStateFlow()

    private val _lineMachines = MutableStateFlow<Map<Int, List<MachineData>>>(
        emptyMap()
    )
    val lineMachines: StateFlow<Map<Int, List<MachineData>>> = _lineMachines.asStateFlow()

    private val _loadedMachineLines = MutableStateFlow<Set<Int>>(emptySet())
    val loadedMachineLines: StateFlow<Set<Int>> = _loadedMachineLines.asStateFlow()

    private val _problems = MutableStateFlow(FakeRepository.sampleProblems)
    val problems: StateFlow<List<ProblemData>> = _problems.asStateFlow()

    private val _productionRecords = MutableStateFlow(FakeRepository.sampleProductionRecords)
    val productionRecords: StateFlow<List<ProductionRecordData>> = _productionRecords.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isOffline = MutableStateFlow(false)
    val isOffline: StateFlow<Boolean> = _isOffline.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var autoRefreshJob: Job? = null

    // Helper mappings
    private fun mapLineStatus(statusStr: String): LineStatus = when (statusStr.uppercase()) {
        "ACHIEVED" -> LineStatus.ACHIEVED
        "BEHIND TARGET" -> LineStatus.BEHIND_TARGET
        else -> LineStatus.ON_PROGRESS
    }

    private fun mapMachineStatus(statusStr: String): MachineStatus = MachineStatus.fromString(statusStr)

    private fun mapProblemCategory(catStr: String): ProblemCategory = when (catStr.uppercase()) {
        "ELECTRICAL" -> ProblemCategory.ELECTRICAL
        "MECHANICAL" -> ProblemCategory.MECHANICAL
        "SENSOR" -> ProblemCategory.SENSOR
        "QUALITY" -> ProblemCategory.QUALITY
        else -> ProblemCategory.OTHER
    }

    private fun mapProblemImpact(impactStr: String): ProblemImpact = when (impactStr.uppercase()) {
        "STOP PRODUKSI" -> ProblemImpact.STOP_PRODUCTION
        "REDUCED SPEED" -> ProblemImpact.REDUCED_SPEED
        else -> ProblemImpact.MINOR
    }

    private fun mapProblemStatus(statStr: String): ProblemStatus = when (statStr.uppercase()) {
        "IN PROGRESS", "IN_PROGRESS" -> ProblemStatus.IN_PROGRESS
        "PENDING_APPROVAL", "PENDING APPROVAL" -> ProblemStatus.PENDING_APPROVAL
        "CLOSED" -> ProblemStatus.CLOSED
        "REJECTED" -> ProblemStatus.REJECTED
        "RESOLVED" -> ProblemStatus.RESOLVED
        else -> ProblemStatus.OPEN
    }

    private fun apiFailureMessage(error: Throwable, fallback: String): String {
        return apiErrorMessage(error, fallback)
    }

    private fun toDatePart(value: String?): String? = value
        ?.replace('T', ' ')
        ?.substringBefore(' ')
        ?.takeIf { it.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) }

    private fun toTimePart(value: String?): String? = value
        ?.replace('T', ' ')
        ?.substringAfter(' ', value)
        ?.take(5)
        ?.takeIf { it.length == 5 }

    suspend fun refreshAll(extraMachineLineId: Int? = null) = withContext(Dispatchers.IO) {
        _isLoading.value = true
        try {
            val api = ApiClient.getService()
            val dashRes = api.getDashboard()
            if (dashRes.success && dashRes.data != null) {
                val sum = dashRes.data.summary
                _dashboardSummary.value = DashboardSummary(
                    totalLines = sum.totalLines,
                    totalMachines = sum.totalMachines,
                    productionToday = sum.todayProductionOk,
                    targetTotal = sum.totalTarget,
                    achievement = sum.totalAchievement,
                    normalLines = sum.normalLinesCount,
                    problemLines = sum.problemLinesCount,
                    activeProblems = if (sum.problemTotal > 0) sum.problemTotal else sum.activeProblemsCount,
                    pendingApproval = sum.pendingApproval
                )

                _lines.value = dashRes.data.lines.map { l ->
                    LineData(
                        id = l.id,
                        lineCode = l.lineCode,
                        lineName = l.lineName,
                        dailyTarget = l.dailyTarget,
                        actual = l.actual,
                        gap = l.gap,
                        achievement = l.achievement,
                        status = mapLineStatus(l.status),
                        totalMachines = l.totalMachines,
                        problemCount = if (l.problemCount > 0) l.problemCount else l.activeProblems
                    )
                }
            }

            // Also refresh problems
            val probRes = api.getProblems()
            if (probRes.success && probRes.data != null) {
                _problems.value = probRes.data.map { p ->
                    ProblemData(
                        id = p.problemCode.ifBlank { "P${String.format("%03d", p.id)}" },
                        lineId = p.lineId,
                        lineName = p.lineName ?: "Line ${String.format("%02d", p.lineId)}",
                        machineId = p.machineId,
                        machineName = p.machineName ?: "Machine ${String.format("%02d", p.machineId % 10.let { if (it == 0) 10 else it })}",
                        category = mapProblemCategory(p.problemCategory),
                        description = p.description,
                        impact = mapProblemImpact(p.impact),
                        reportedBy = p.reportedBy,
                        reportedAt = toTimePart(p.reportedAt) ?: p.reportedAt.take(5),
                        reportedDate = toDatePart(p.reportedAt),
                        status = mapProblemStatus(p.problemStatus),
                        photoUrl = p.photoUrl,
                        resolvedAt = toTimePart(p.resolvedAt),
                        updatedBy = p.updatedBy,
                        resolvedBy = p.resolvedBy,
                        approvedBy = p.approvedBy,
                        approvalNote = p.approvalNote,
                        approvedAt = p.approvedAt
                    )
                }
            }

            // Keep the default line and every line already opened by the user in sync.
            val machineLineIds = (_loadedMachineLines.value + 2 + listOfNotNull(extraMachineLineId)).sorted()
            for (lineId in machineLineIds) refreshLineMachines(lineId)

            // Refresh production records
            val prodRes = api.getProductionRecords()
            if (prodRes.success && prodRes.data != null) {
                _productionRecords.value = prodRes.data.map { r ->
                    ProductionRecordData(
                        id = r.id,
                        lineId = r.lineId,
                        lineName = r.lineName ?: "Line ${String.format("%02d", r.lineId)}",
                        machineId = r.machineId,
                        machineName = r.machineName ?: (r.machineId?.let { "Machine ${String.format("%02d", it % 10.let { m -> if (m == 0) 10 else m })}" } ?: "All Line"),
                        productionDate = r.productionDate,
                        shift = r.shift,
                        productionTime = r.productionTime,
                        productionOk = r.productionOk,
                        rejectQty = r.rejectQty,
                        operatorName = r.operatorName,
                        notes = r.notes
                    )
                }
            }

            _isOffline.value = false
            _errorMessage.value = null
        } catch (e: Exception) {
            // Offline fallback: keep cached data, mark offline
            _isOffline.value = true
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun refreshLineMachines(lineId: Int): Result<List<MachineData>> = withContext(Dispatchers.IO) {
        try {
            val api = ApiClient.getService()
            val res = api.getLineMachines(lineId)
            if (!res.success || res.data == null) {
                return@withContext Result.failure(Exception(res.message ?: "Gagal memuat mesin untuk Line $lineId."))
            }

            val machineList = res.data.machines.map { m ->
                MachineData(
                    id = m.id,
                    lineId = m.lineId,
                    machineCode = m.machineCode,
                    machineName = m.machineName,
                    status = mapMachineStatus(m.status),
                    production = m.todayProduction,
                    activeProblemDescription = m.activeProblem?.let { "${it.problemCode}: ${it.description}" }
                )
            }
            _lineMachines.value = _lineMachines.value.toMutableMap().apply { put(lineId, machineList) }
            _loadedMachineLines.value = _loadedMachineLines.value + lineId
            Result.success(machineList)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(apiFailureMessage(e, "Gagal memuat mesin untuk Line $lineId."), e))
        }
    }

    suspend fun submitProductionRecord(
        lineId: Int,
        machineId: Int?,
        productionDate: String,
        shift: Int,
        productionTime: String,
        productionOk: Int,
        rejectQty: Int,
        operatorName: String,
        notes: String?
    ): Result<ProductionRecordData> = withContext(Dispatchers.IO) {
        try {
            val api = ApiClient.getService()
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
            val res = api.createProductionRecord(body)
            if (res.success && res.data != null) {
                val r = res.data
                val recordData = ProductionRecordData(
                    id = r.id,
                    lineId = r.lineId,
                    lineName = r.lineName ?: "Line ${String.format("%02d", r.lineId)}",
                    machineId = r.machineId,
                    machineName = r.machineName ?: (r.machineId?.let { "Machine ${String.format("%02d", it)}" } ?: "All Line"),
                    productionDate = r.productionDate,
                    shift = r.shift,
                    productionTime = r.productionTime,
                    productionOk = r.productionOk,
                    rejectQty = r.rejectQty,
                    operatorName = r.operatorName,
                    notes = r.notes
                )
                // Prepend to local records
                _productionRecords.value = listOf(recordData) + _productionRecords.value
                // Refresh dashboard numbers
                refreshAll(lineId)
                Result.success(recordData)
            } else {
                Result.failure(Exception(res.message ?: "Gagal menyimpan produksi"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(apiFailureMessage(e, "Gagal menyimpan data produksi."), e))
        }
    }

    suspend fun deleteProductionRecord(recordId: Int): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.getService().deleteProductionRecord(recordId)
            if (!response.success) {
                return@withContext Result.failure(Exception(response.message ?: "Gagal menghapus catatan produksi."))
            }
            val affectedLineId = _productionRecords.value.firstOrNull { it.id == recordId }?.lineId
            _productionRecords.value = _productionRecords.value.filterNot { it.id == recordId }
            refreshAll(affectedLineId)
            Result.success(response.message ?: "Catatan produksi berhasil dihapus.")
        } catch (e: Exception) {
            Result.failure(Exception(apiFailureMessage(e, "Gagal menghapus catatan produksi."), e))
        }
    }

    suspend fun submitProblem(
        lineId: Int,
        machineId: Int,
        category: ProblemCategory,
        description: String,
        impact: ProblemImpact,
        reportedBy: String,
        photoUrl: String? = null
    ): Result<ProblemData> = withContext(Dispatchers.IO) {
        val categoryStr = when (category) {
            ProblemCategory.ELECTRICAL -> "Electrical"
            ProblemCategory.MECHANICAL -> "Mechanical"
            ProblemCategory.SENSOR -> "Sensor"
            ProblemCategory.QUALITY -> "Quality"
            ProblemCategory.OTHER -> "Other"
        }
        val impactStr = when (impact) {
            ProblemImpact.STOP_PRODUCTION -> "Stop Produksi"
            ProblemImpact.REDUCED_SPEED -> "Reduced Speed"
            ProblemImpact.MINOR -> "Minor"
        }

        try {
            val api = ApiClient.getService()
            val body = mapOf(
                "line_id" to lineId,
                "machine_id" to machineId,
                "problem_category" to categoryStr,
                "description" to description,
                "impact" to impactStr,
                "reported_by" to reportedBy,
                "photo_url" to photoUrl
            )
            val res = api.createProblem(body)
            if (res.success && res.data != null) {
                val p = res.data
                val newProb = ProblemData(
                    id = p.problemCode.ifBlank { "P${String.format("%03d", p.id)}" },
                    lineId = p.lineId,
                    lineName = p.lineName ?: "Line ${String.format("%02d", p.lineId)}",
                    machineId = p.machineId,
                    machineName = p.machineName ?: "Machine ${String.format("%02d", p.machineId)}",
                    category = mapProblemCategory(p.problemCategory),
                    description = p.description,
                    impact = mapProblemImpact(p.impact),
                    reportedBy = p.reportedBy,
                    reportedAt = toTimePart(p.reportedAt) ?: p.reportedAt.takeLast(5),
                    reportedDate = toDatePart(p.reportedAt),
                    status = mapProblemStatus(p.problemStatus),
                    photoUrl = p.photoUrl
                )
                _problems.value = listOf(newProb) + _problems.value
                refreshAll(lineId)
                Result.success(newProb)
            } else {
                Result.failure(Exception(res.message ?: "Gagal melaporkan problem"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(apiFailureMessage(e, "Gagal menyimpan laporan problem."), e))
        }
    }

    suspend fun updateProblemStatus(
        problemId: String,
        newStatus: ProblemStatus,
        updatedBy: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val statusStr = when (newStatus) {
            ProblemStatus.IN_PROGRESS -> "IN_PROGRESS"
            ProblemStatus.RESOLVED -> "RESOLVED"
            ProblemStatus.OPEN -> "OPEN"
            else -> newStatus.name
        }

        try {
            val affectedLineId = _problems.value.firstOrNull { it.id == problemId }?.lineId
            val api = ApiClient.getService()
            val numericId = problemId.filter { it.isDigit() }.toIntOrNull() ?: 1
            val response = api.updateProblemStatus(numericId, mapOf("problem_status" to statusStr, "updated_by" to updatedBy))
            if (!response.success) {
                return@withContext Result.failure(Exception(response.message ?: "Gagal memperbarui status problem."))
            }
            refreshAll(affectedLineId)
            Result.success(response.message ?: "Status problem berhasil diperbarui.")
        } catch (e: Exception) {
            Result.failure(Exception(apiFailureMessage(e, "Gagal memperbarui status problem."), e))
        }
    }

    suspend fun resolveProblem(problemId: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val affectedLineId = _problems.value.firstOrNull { it.id == problemId }?.lineId
            val response = ApiClient.getService().resolveProblem(problemId)
            if (!response.success) {
                return@withContext Result.failure(Exception(response.message ?: "Gagal mengajukan penyelesaian problem."))
            }
            refreshAll(affectedLineId)
            Result.success(response.message ?: "Pengajuan penyelesaian berhasil dikirim.")
        } catch (e: Exception) { Result.failure(Exception(apiFailureMessage(e, "Gagal mengajukan penyelesaian problem."), e)) }
    }

    suspend fun approveProblem(problemId: String, action: String, note: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val affectedLineId = _problems.value.firstOrNull { it.id == problemId }?.lineId
            val response = ApiClient.getService().approveProblem(problemId, mapOf("action" to action, "approval_note" to note))
            if (!response.success) {
                return@withContext Result.failure(Exception(response.message ?: "Gagal memproses persetujuan problem."))
            }
            refreshAll(affectedLineId)
            Result.success(response.message ?: "Persetujuan problem berhasil diproses.")
        } catch (e: Exception) { Result.failure(Exception(apiFailureMessage(e, "Gagal memproses persetujuan problem."), e)) }
    }

    suspend fun deleteProblem(problemId: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val affectedLineId = _problems.value.firstOrNull { it.id == problemId }?.lineId
            val api = ApiClient.getService()
            val numericId = problemId.filter { it.isDigit() }.toIntOrNull() ?: 1
            val response = api.deleteProblem(numericId)
            if (!response.success) {
                return@withContext Result.failure(Exception(response.message ?: "Gagal menghapus laporan problem."))
            }
            _problems.value = _problems.value.filterNot { it.id == problemId }
            refreshAll(affectedLineId)
            Result.success(response.message ?: "Laporan problem berhasil dihapus.")
        } catch (e: Exception) {
            Result.failure(Exception(apiFailureMessage(e, "Gagal menghapus laporan problem."), e))
        }
    }

    suspend fun updateMachineStatus(machineId: Int, status: MachineStatus): Result<String> = withContext(Dispatchers.IO) {
        val statusStr = when (status) {
            MachineStatus.STOP -> "STOP"
            MachineStatus.PROBLEM -> "PROBLEM"
            MachineStatus.MAINTENANCE -> "MAINTENANCE"
            MachineStatus.RUNNING -> "RUNNING"
        }
        try {
            val api = ApiClient.getService()
            val affectedLineId = _lineMachines.value.values.flatten().firstOrNull { it.id == machineId }?.lineId
            val response = api.updateMachineStatus(machineId, mapOf("status" to statusStr))
            if (!response.success) {
                return@withContext Result.failure(Exception(response.message ?: "Gagal memperbarui status mesin."))
            }
            refreshAll(affectedLineId)
            Result.success(response.message ?: "Status mesin berhasil diperbarui.")
        } catch (e: Exception) {
            Result.failure(Exception(apiFailureMessage(e, "Gagal memperbarui status mesin."), e))
        }
    }

    suspend fun uploadPhoto(file: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            val api = ApiClient.getService()
            val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("photo", file.name, requestBody)
            val res = api.uploadPhoto(part)
            if (res.success && res.data != null) {
                val url = res.data["photo_url"] as? String
                if (url.isNullOrBlank()) Result.failure(Exception("Server tidak mengembalikan alamat foto."))
                else Result.success(url)
            } else Result.failure(Exception(res.message ?: "Server menolak upload foto."))
        } catch (e: Exception) {
            Result.failure(Exception(apiFailureMessage(e, "Gagal mengunggah foto bukti."), e))
        }
    }

    suspend fun testConnection(targetUrl: String? = null): ConnectionCheckResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        try {
            val testService = if (!targetUrl.isNullOrBlank()) {
                val formatted = ApiClient.normalizeBaseUrl(targetUrl)
                val client = OkHttpClient.Builder()
                    .connectTimeout(5, TimeUnit.SECONDS)
                    .readTimeout(5, TimeUnit.SECONDS)
                    .build()
                Retrofit.Builder()
                    .baseUrl(formatted)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService::class.java)
            } else {
                ApiClient.getService()
            }
            val response = testService.getHealth()
            val latency = System.currentTimeMillis() - startTime
            if (response.success) {
                _isOffline.value = false
                ConnectionCheckResult(
                    isConnected = true,
                    httpCode = 200,
                    latencyMs = latency,
                    message = "Berhasil terhubung ke server API (${latency} ms)"
                )
            } else {
                ConnectionCheckResult(
                    isConnected = false,
                    httpCode = 200,
                    latencyMs = latency,
                    message = response.message ?: "Server merespons tetapi data tidak valid"
                )
            }
        } catch (e: Exception) {
            val latency = System.currentTimeMillis() - startTime
            val errMsg = when {
                e is java.net.ConnectException -> "Koneksi ditolak (Connection Refused). Pastikan server backend sudah aktif (npm start)."
                e is java.net.SocketTimeoutException -> "Koneksi timeout (5 detik). Pastikan HP dan PC berada pada jaringan Wi-Fi yang sama."
                e is java.net.UnknownHostException -> "Host tidak ditemukan. Periksa kembali format IP atau domain URL server."
                else -> e.localizedMessage ?: "Gagal terhubung ke server backend"
            }
            ConnectionCheckResult(
                isConnected = false,
                httpCode = 0,
                latencyMs = latency,
                message = errMsg
            )
        }
    }

    fun startAutoRefresh(scope: CoroutineScope, intervalMs: Long = 20000L) {
        autoRefreshJob?.cancel()
        autoRefreshJob = scope.launch {
            while (isActive) {
                delay(intervalMs)
                refreshAll()
            }
        }
    }

    fun stopAutoRefresh() {
        autoRefreshJob?.cancel()
        autoRefreshJob = null
    }
}
