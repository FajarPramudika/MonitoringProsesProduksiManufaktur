package com.example.monitoringprosesproduksimanufaktur.data.remote

import android.content.Context
import android.net.Uri
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

import com.example.monitoringprosesproduksimanufaktur.BuildConfig

object ApiClient {
    // Default emulator loopback host from BuildConfig. If using physical device, change or set via SharedPreferences
    private const val PREFS_NAME = "mes_network_settings"
    private const val KEY_BASE_URL = "custom_base_url"
    val DEFAULT_BASE_URL: String = if (BuildConfig.BASE_URL.endsWith("/")) "${BuildConfig.BASE_URL}api/" else "${BuildConfig.BASE_URL}/api/"

    private var retrofit: Retrofit? = null
    private var currentBaseUrl: String = DEFAULT_BASE_URL

    fun normalizeBaseUrl(value: String): String {
        val trimmed = value.trim().trimEnd('/')
        return if (trimmed.endsWith("/api", ignoreCase = true)) "$trimmed/" else "$trimmed/api/"
    }

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        currentBaseUrl = normalizeBaseUrl(prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL)
        retrofit = null
    }

    fun getBaseUrl(context: Context? = null): String {
        if (context != null) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return normalizeBaseUrl(prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL)
        }
        return currentBaseUrl
    }

    fun resolveMediaUrl(path: String?): String? {
        val value = path?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val parsed = Uri.parse(value)
        if (parsed.scheme.equals("http", true) || parsed.scheme.equals("https", true)) return value

        val apiUri = Uri.parse(getBaseUrl())
        val origin = "${apiUri.scheme}://${apiUri.encodedAuthority}"
        return if (value.startsWith('/')) "$origin$value" else "$origin/$value"
    }

    fun setBaseUrl(context: Context, newUrl: String) {
        val formatted = normalizeBaseUrl(newUrl)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_BASE_URL, formatted).apply()
        currentBaseUrl = formatted
        retrofit = null // Reset retrofit instance
    }

    fun getService(context: Context? = null): ApiService {
        val targetUrl = getBaseUrl(context)
        if (retrofit == null || currentBaseUrl != targetUrl) {
            currentBaseUrl = targetUrl
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val token = SessionManager.token
                    val request = chain.request().newBuilder().apply {
                        if (!token.isNullOrBlank() && !chain.request().url.encodedPath.endsWith("/auth/login")) {
                            header("Authorization", "Bearer $token")
                        }
                    }.build()
                    val response = chain.proceed(request)
                    if (response.code == 401 && !chain.request().url.encodedPath.endsWith("/auth/login")) {
                        SessionManager.clear()
                        com.example.monitoringprosesproduksimanufaktur.data.repo.FakeRepository.clearSession()
                    }
                    response
                }
                .addInterceptor(loggingInterceptor)
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(targetUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!.create(ApiService::class.java)
    }
}
