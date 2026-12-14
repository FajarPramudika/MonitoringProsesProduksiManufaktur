package com.example.monitoringprosesproduksimanufaktur.data.remote

import com.example.monitoringprosesproduksimanufaktur.data.model.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface ApiService {

    @GET("health")
    suspend fun getHealth(): ApiResponse<Map<String, String>>

    @POST("auth/login")
    suspend fun login(@Body body: Map<String, String>): ApiResponse<LoginPayload>

    @POST("auth/logout")
    suspend fun logout(@Header("Authorization") authorization: String): ApiResponse<Map<String, Any>>

    @GET("users")
    suspend fun getUsers(): ApiResponse<List<UserAccount>>

    @GET("audit-logs")
    suspend fun getAuditLogs(
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
        @Query("user_id") userId: Int? = null,
        @Query("response_status") responseStatus: Int? = null
    ): ApiResponse<AuditLogsPage>

    @POST("users")
    suspend fun createUser(@Body body: Map<String, String>): ApiResponse<UserAccount>

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: Int, @Body body: Map<String, @JvmSuppressWildcards Any?>): ApiResponse<Map<String, Any>>

    @PATCH("problems/{id}/resolve")
    suspend fun resolveProblem(@Path("id") problemId: String): ApiResponse<MachineProblem>

    @PATCH("problems/{id}/approve")
    suspend fun approveProblem(
        @Path("id") problemId: String,
        @Body body: Map<String, String>
    ): ApiResponse<MachineProblem>

    @GET("dashboard")
    suspend fun getDashboard(
        @Query("date") date: String? = null
    ): ApiResponse<DashboardData>

    @GET("lines")
    suspend fun getLines(
        @Query("date") date: String? = null,
        @Query("shift") shift: Int? = null
    ): ApiResponse<List<Line>>

    @GET("lines/{id}/machines")
    suspend fun getLineMachines(
        @Path("id") lineId: Int,
        @Query("date") date: String? = null
    ): ApiResponse<LineMachinesResponse>

    @GET("production")
    suspend fun getProductionRecords(
        @Query("line_id") lineId: Int? = null,
        @Query("machine_id") machineId: Int? = null,
        @Query("date") date: String? = null,
        @Query("shift") shift: Int? = null
    ): ApiResponse<List<ProductionRecord>>

    @POST("production")
    suspend fun createProductionRecord(
        @Body body: Map<String, @JvmSuppressWildcards Any?>
    ): ApiResponse<ProductionRecord>

    @PUT("production/{id}")
    suspend fun updateProductionRecord(
        @Path("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any?>
    ): ApiResponse<ProductionRecord>

    @DELETE("production/{id}")
    suspend fun deleteProductionRecord(
        @Path("id") id: Int
    ): ApiResponse<Map<String, Any>>

    @GET("problems")
    suspend fun getProblems(
        @Query("line_id") lineId: Int? = null,
        @Query("machine_id") machineId: Int? = null,
        @Query("status") status: String? = null,
        @Query("date") date: String? = null
    ): ApiResponse<List<MachineProblem>>

    @GET("problems/{id}")
    suspend fun getProblemById(
        @Path("id") id: String
    ): ApiResponse<MachineProblem>

    @POST("problems")
    suspend fun createProblem(
        @Body body: Map<String, @JvmSuppressWildcards Any?>
    ): ApiResponse<MachineProblem>

    @PUT("problems/{id}")
    suspend fun updateProblemStatus(
        @Path("id") problemId: Int,
        @Body body: Map<String, String>
    ): ApiResponse<MachineProblem>

    @DELETE("problems/{id}")
    suspend fun deleteProblem(
        @Path("id") problemId: Int
    ): ApiResponse<Map<String, Any>>

    @Multipart
    @POST("uploads")
    suspend fun uploadPhoto(
        @Part photo: MultipartBody.Part
    ): ApiResponse<Map<String, Any>>

    @PUT("machines/{id}/status")
    suspend fun updateMachineStatus(
        @Path("id") machineId: Int,
        @Body body: Map<String, String>
    ): ApiResponse<Machine>
}
