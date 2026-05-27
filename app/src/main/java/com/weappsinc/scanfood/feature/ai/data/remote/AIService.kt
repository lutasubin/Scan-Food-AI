package com.weappsinc.scanfood.feature.ai.data.remote

import com.weappsinc.scanfood.BuildConfig
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class AIService(
    private val client: OkHttpClient = defaultClient(),
) {
    suspend fun postJson(body: String): Result<String> = withContext(Dispatchers.IO) {
        val url = BuildConfig.SUPABASE_FUNCTION_URL
        val anonKey = BuildConfig.SUPABASE_ANON_KEY
        if (url.isBlank() || anonKey.isBlank()) {
            return@withContext Result.failure(IllegalStateException("missing_supabase_config"))
        }

        val request = Request.Builder()
            .url(url)
            .post(body.toRequestBody(JSON_MEDIA))
            .addHeader("Authorization", "Bearer $anonKey")
            .addHeader("apikey", anonKey)
            .addHeader("Content-Type", "application/json")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    Result.failure(HttpException(response.code, text))
                } else {
                    Result.success(text)
                }
            }
        } catch (e: IOException) {
            Result.failure(e)
        }
    }

    class HttpException(val code: Int, val body: String) : Exception("HTTP $code")

    companion object {
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .build()
    }
}
