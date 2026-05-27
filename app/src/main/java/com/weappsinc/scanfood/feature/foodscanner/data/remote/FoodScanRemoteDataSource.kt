package com.weappsinc.scanfood.feature.foodscanner.data.remote

import com.weappsinc.scanfood.feature.ai.data.remote.AIService
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanError
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanQuotaStatus
import org.json.JSONObject

class FoodScanRemoteDataSource(
    private val aiService: AIService,
) {
    suspend fun peekQuota(
        clientId: String,
        deviceFingerprint: String,
        timezone: String,
    ): RemoteOutcome<FoodScanQuotaStatus> {
        val body = JSONObject()
            .put("promptVersion", "food_quota_peek_v1")
            .put("clientId", clientId)
            .put("deviceFingerprint", deviceFingerprint)
            .put("timezone", timezone)
            .toString()
        return postAndMap(body) { json -> parseQuota(json) }
    }

    suspend fun scanFood(
        clientId: String,
        deviceFingerprint: String,
        timezone: String,
        language: String,
        imageBase64: String,
        mimeType: String,
    ): RemoteOutcome<String> {
        val body = JSONObject()
            .put("promptVersion", "food_nutrition_v1")
            .put("clientId", clientId)
            .put("deviceFingerprint", deviceFingerprint)
            .put("timezone", timezone)
            .put("language", language)
            .put("imageBase64", imageBase64)
            .put("mimeType", mimeType)
            .toString()
        return postAndMap(body) { json -> json.toString() }
    }

    private suspend inline fun <T> postAndMap(
        body: String,
        crossinline mapper: (JSONObject) -> T?,
    ): RemoteOutcome<T> {
        val result = aiService.postJson(body)
        result.exceptionOrNull()?.let { e ->
            return when (e) {
                is AIService.HttpException -> RemoteOutcome.Failure(mapHttp(e.code, e.body))
                is java.io.IOException -> RemoteOutcome.Failure(FoodScanError.NoInternet)
                is IllegalStateException -> RemoteOutcome.Failure(FoodScanError.MissingApiKey)
                else -> RemoteOutcome.Failure(FoodScanError.ApiFailure, e.message)
            }
        }

        val text = result.getOrThrow()
        val json = runCatching { JSONObject(text) }.getOrNull()
            ?: return RemoteOutcome.Failure(FoodScanError.InvalidResponse)

        if (!json.optBoolean("ok", false)) {
            val code = json.optString("error")
            val quota = parseQuota(json)
                ?: json.optJSONObject("quota")?.let { parseQuota(it) }
            return RemoteOutcome.Failure(mapErrorCode(code), json.optString("debugMessage"), quota)
        }

        val mapped = mapper(json)
            ?: return RemoteOutcome.Failure(FoodScanError.InvalidResponse)
        return RemoteOutcome.Success(mapped)
    }

    private fun parseQuota(json: JSONObject): FoodScanQuotaStatus? {
        val scans = json.optInt("scans_today", -1)
        val remaining = json.optInt("remaining", -1)
        val limit = json.optInt("daily_limit", -1)
        if (scans < 0 || remaining < 0 || limit < 0) return null
        return FoodScanQuotaStatus(
            scansToday = scans,
            remaining = remaining,
            dailyLimit = limit,
        )
    }

    private fun mapHttp(code: Int, body: String): FoodScanError {
        val err = runCatching { JSONObject(body).optString("error") }.getOrDefault("")
        if (err.isNotBlank()) return mapErrorCode(err)
        return when (code) {
            401, 403 -> FoodScanError.Unauthorized
            429 -> FoodScanError.RateLimited
            in 500..599 -> FoodScanError.ServerNotReady
            else -> FoodScanError.ApiFailure
        }
    }

    private fun mapErrorCode(code: String): FoodScanError = when (code) {
        "daily_scan_quota_exceeded" -> FoodScanError.DailyScanQuotaExceeded
        "rate_limit_exceeded" -> FoodScanError.RateLimited
        "missing_client_id", "missing_device_fingerprint" -> FoodScanError.ServerNotReady
        "invalid_ai_response" -> FoodScanError.InvalidResponse
        "server_not_ready", "missing_supabase_config" -> FoodScanError.MissingApiKey
        else -> FoodScanError.ApiFailure
    }

    sealed interface RemoteOutcome<out T> {
        data class Success<T>(val data: T) : RemoteOutcome<T>
        data class Failure(
            val error: FoodScanError,
            val debugMessage: String? = null,
            val quota: FoodScanQuotaStatus? = null,
        ) : RemoteOutcome<Nothing>
    }
}
