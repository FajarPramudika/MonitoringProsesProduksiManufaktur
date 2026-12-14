package com.example.monitoringprosesproduksimanufaktur.data.remote

import org.json.JSONObject
import retrofit2.HttpException

fun apiErrorMessage(error: Throwable, fallback: String): String {
    val responseBody = runCatching { (error as? HttpException)?.response()?.errorBody()?.string() }.getOrNull()
    val serverMessage = runCatching {
        responseBody?.let { JSONObject(it).optString("message") }
    }.getOrNull()?.takeIf { it.isNotBlank() }

    return serverMessage ?: error.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
}
