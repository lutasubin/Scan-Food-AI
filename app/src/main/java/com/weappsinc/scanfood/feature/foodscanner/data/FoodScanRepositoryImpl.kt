package com.weappsinc.scanfood.feature.foodscanner.data

import android.graphics.Bitmap
import com.weappsinc.scanfood.core.device.AiClientIdProvider
import com.weappsinc.scanfood.core.device.DeviceFingerprintProvider
import com.weappsinc.scanfood.core.locale.AppLanguageProvider
import com.weappsinc.scanfood.feature.foodscanner.data.local.FoodScanQuotaStore
import com.weappsinc.scanfood.feature.foodscanner.data.parser.FoodAnalysisJsonParser
import com.weappsinc.scanfood.feature.foodscanner.data.remote.FoodScanRemoteDataSource
import com.weappsinc.scanfood.feature.foodscanner.data.util.FoodBitmapScaler
import com.weappsinc.scanfood.feature.foodscanner.data.util.NetworkChecker
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodAnalysis
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanError
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanQuotaStatus
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanResult
import com.weappsinc.scanfood.feature.foodscanner.domain.repository.FoodScanRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class FoodScanRepositoryImpl(
    private val remote: FoodScanRemoteDataSource,
    private val parser: FoodAnalysisJsonParser,
    private val networkChecker: NetworkChecker,
    private val clientIdProvider: AiClientIdProvider,
    private val fingerprintProvider: DeviceFingerprintProvider,
    private val languageProvider: AppLanguageProvider,
    private val quotaStore: FoodScanQuotaStore,
) : FoodScanRepository {

    override suspend fun syncQuota(): FoodScanResult<FoodScanQuotaStatus> = withContext(Dispatchers.IO) {
        if (!networkChecker.isOnline()) {
            return@withContext FoodScanResult.Error(FoodScanError.NoInternet)
        }
        val outcome = remote.peekQuota(
            clientId = clientIdProvider.getClientId(),
            deviceFingerprint = fingerprintProvider.getFingerprint(),
            timezone = languageProvider.getTimezoneId(),
        )
        when (outcome) {
            is FoodScanRemoteDataSource.RemoteOutcome.Success -> {
                quotaStore.saveFromServer(
                    scansToday = outcome.data.scansToday,
                    remaining = outcome.data.remaining,
                    dailyLimit = outcome.data.dailyLimit,
                )
                FoodScanResult.Success(outcome.data)
            }
            is FoodScanRemoteDataSource.RemoteOutcome.Failure ->
                FoodScanResult.Error(outcome.error, outcome.debugMessage)
        }
    }

    override suspend fun analyzeFoodImage(bitmap: Bitmap): FoodScanResult<FoodAnalysis> =
        withContext(Dispatchers.IO) {
            if (!networkChecker.isOnline()) {
                return@withContext FoodScanResult.Error(FoodScanError.NoInternet)
            }
            if (!quotaStore.hasLocalQuota()) {
                return@withContext FoodScanResult.Error(FoodScanError.DailyScanQuotaExceeded)
            }

            val scaled = FoodBitmapScaler.scaleForScan(bitmap)
            val shouldRecycleScaled = scaled !== bitmap
            val base64 = FoodBitmapScaler.toJpegBase64(scaled, recycleAfter = shouldRecycleScaled)

            val outcome = remote.scanFood(
                clientId = clientIdProvider.getClientId(),
                deviceFingerprint = fingerprintProvider.getFingerprint(),
                timezone = languageProvider.getTimezoneId(),
                language = languageProvider.getLanguageCode(),
                imageBase64 = base64,
                mimeType = "image/jpeg",
            )

            when (outcome) {
                is FoodScanRemoteDataSource.RemoteOutcome.Success -> {
                    val root = JSONObject(outcome.data)
                    val parseSource = when {
                        root.has("nutrition") -> root.getJSONObject("nutrition").toString()
                        else -> outcome.data
                    }
                    val analysis = parser.parse(parseSource)
                        ?: return@withContext FoodScanResult.Error(FoodScanError.InvalidResponse)

                    root.optJSONObject("quota")?.let { q ->
                        val status = FoodScanQuotaStatus(
                            scansToday = q.optInt("scans_today"),
                            remaining = q.optInt("remaining"),
                            dailyLimit = q.optInt("daily_limit"),
                        )
                        quotaStore.saveFromServer(
                            status.scansToday,
                            status.remaining,
                            status.dailyLimit,
                        )
                    }

                    FoodScanResult.Success(analysis)
                }
                is FoodScanRemoteDataSource.RemoteOutcome.Failure -> {
                    outcome.quota?.let {
                        quotaStore.saveFromServer(it.scansToday, it.remaining, it.dailyLimit)
                    }
                    FoodScanResult.Error(outcome.error, outcome.debugMessage)
                }
            }
        }
}
