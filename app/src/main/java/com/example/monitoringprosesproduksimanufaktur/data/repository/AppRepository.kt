package com.example.monitoringprosesproduksimanufaktur.data.repository

import com.example.monitoringprosesproduksimanufaktur.data.model.*
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient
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
        mapOf(2 to FakeRepository.sampleLine02Machines)
    )
    val lineMachines: StateFlow<Map<Int, List<MachineData>>> = _lineMachines.asStateFlow()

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

    private fun mapMachineStatus(statusStr: String): MachineStatus = when (statusStr.uppercase()) {
        "STOP" -> MachineStatus.STOP
        "PROBLEM" -> MachineStatus.PROBLEM
        "MAINTENANCE" -> MachineStatus.MAINTENANCE
        else -> MachineStatus.RUNNING
    }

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
        "IN PROGRESS" -> ProblemStatus.IN_PROGRESS
        "RESOLVED" -> ProblemStatus.RESOLVED
        else -> ProblemStatus.OPEN
    }

    suspend fun refreshAll() = withContext(Dispatchers.IO) {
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
                    activeProblems = if (sum.problemTotal > 0) sum.problemTotal else sum.activeProblemsCount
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
                        reportedAt = p.reportedAt.let { if (it.contains(" ")) it.split(" ")[1].take(5) else it.take(5) },
                        status = mapProblemStatus(p.problemStatus),
                        photoUrl = p.photoUrl,
                        resolvedAt = p.resolvedAt?.let { if (it.contains(" ")) it.split(" ")[1].take(5) else it.take(5) },
                        updatedBy = p.updatedBy
                    )
                }
            }

            // Refresh Line 02 machines by default
            refreshLineMachines(2)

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

    suspend fun refreshLineMachines(lineId: Int) = withContext(Dispatchers.IO) {
        try {
            val api = ApiClient.getService()
            val res = api.getLineMachines(lineId)
            if (res.success && res.data != null) {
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
                val currentMap = _lineMachines.value.toMutableMap()
                currentMap[lineId] = machineList
                _lineMachines.value = currentMap
            }
        } catch (e: Exception) {
            // Keep existing cached machines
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
                refreshAll()
                Result.success(recordData)
            } else {
                Result.failure(Exception(res.message ?: "Gagal menyimpan produksi"))
            }
        } catch (e: Exception) {
            // Optimistic offline insert
            val offlineRecord = ProductionRecordData(
                id = (_productionRecords.value.maxOfOrNull { it.id } ?: 0) + 1,
                lineId = lineId,
                lineName = "Line ${String.format("%02d", lineId)}",
                machineId = machineId,
                machineName = machineId?.let { "Machine ${String.format("%02d", it)}" } ?: "All Line",
                productionDate = productionDate,
                shift = shift,
                productionTime = productionTime,
                productionOk = productionOk,
                rejectQty = rejectQty,
                operatorName = operatorName,
                notes = notes
            )
            _productionRecords.value = listOf(offlineRecord) + _productionRecords.value
            Result.success(offlineRecord)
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
                    category = category,
                    description = p.description,
                    impact = impact,
                    reportedBy = p.reportedBy,
                    reportedAt = p.reportedAt.takeLast(8),
                    status = ProblemStatus.OPEN,
                    photoUrl = p.photoUrl
                )
                _problems.value = listOf(newProb) + _problems.value
                refreshAll()
                Result.success(newProb)
            } else {
                Result.failure(Exception(res.message ?: "Gagal melaporkan problem"))
            }
        } catch (e: Exception) {
            // Optimistic offline insert
            val newCode = "P${String.format("%03d", _problems.value.size + 1)}"
            val offlineProb = ProblemData(
                id = newCode,
                lineId = lineId,
                lineName = "Line ${String.format("%02d", lineId)}",
                machineId = machineId,
                machineName = "Machine ${String.format("%02d", machineId)}",
                category = category,
                description = description,
                impact = impact,
                reportedBy = reportedBy,
                reportedAt = "Baru Saja",
                status = ProblemStatus.OPEN,
                photoUrl = photoUrl
            )
            _problems.value = listOf(offlineProb) + _problems.value
            Result.success(offlineProb)
        }
    }

    suspend fun updateProblemStatus(
        problemId: String,
        newStatus: ProblemStatus,
        updatedBy: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val statusStr = when (newStatus) {
            ProblemStatus.IN_PROGRESS -> "IN PROGRESS"
            ProblemStatus.RESOLVED -> "RESOLVED"
            ProblemStatus.OPEN -> "OPEN"
        }

        try {
            val api = ApiClient.getService()
            val numericId = problemId.filter { it.isDigit() }.toIntOrNull() ?: 1
            api.updateProblemStatus(numericId, mapOf("problem_status" to statusStr, "updated_by" to updatedBy))
            refreshAll()
            Result.success(Unit)
        } catch (e: Exception) {
            // Local fallback update
            _problems.value = _problems.value.map { p ->
                if (p.id == problemId) {
                    p.copy(
                        status = newStatus,
                        updatedBy = updatedBy,
                        resolvedAt = if (newStatus == ProblemStatus.RESOLVED) "Baru saja" else p.resolvedAt
                    )
                } else p
            }
            Result.success(Unit)
        }
    }

    suspend fun deleteProblem(problemId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val api = ApiClient.getService()
            val numericId = problemId.filter { it.isDigit() }.toIntOrNull() ?: 1
            api.deleteProblem(numericId)
            _problems.value = _problems.value.filterNot { it.id == problemId }
            refreshAll()
            Result.success(Unit)
        } catch (e: Exception) {
            _problems.value = _problems.value.filterNot { it.id == problemId }
            Result.success(Unit)
        }
    }

    suspend fun updateMachineStatus(machineId: Int, status: MachineStatus): Result<Unit> = withContext(Dispatchers.IO) {
        val statusStr = when (status) {
            MachineStatus.STOP -> "STOP"
            MachineStatus.PROBLEM -> "PROBLEM"
            MachineStatus.MAINTENANCE -> "MAINTENANCE"
            MachineStatus.RUNNING -> "RUNNING"
        }
        try {
            val api = ApiClient.getService()
            api.updateMachineStatus(machineId, mapOf("status" to statusStr))
            refreshAll()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.success(Unit)
        }
    }

    suspend fun uploadPhoto(file: File): String? = withContext(Dispatchers.IO) {
        try {
            val api = ApiClient.getService()
            val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("photo", file.name, requestBody)
            val res = api.uploadPhoto(part)
            if (res.success && res.data != null) {
                res.data["photo_url"] as? String
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun testConnection(targetUrl: String? = null): ConnectionCheckResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        try {
            val testService = if (!targetUrl.isNullOrBlank()) {
                val formatted = if (targetUrl.endsWith("/")) targetUrl else "$targetUrl/"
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
            val response = testService.getDashboard()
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
