package com.weappsinc.scanfood.core.di

import android.content.Context
import com.weappsinc.scanfood.core.device.AiClientIdProvider
import com.weappsinc.scanfood.core.device.DeviceFingerprintProvider
import com.weappsinc.scanfood.core.locale.AppLanguageProvider
import com.weappsinc.scanfood.feature.ai.data.remote.AIService
import com.weappsinc.scanfood.feature.foodscanner.data.FoodScanRepositoryImpl
import com.weappsinc.scanfood.feature.foodscanner.data.local.FoodScanQuotaStore
import com.weappsinc.scanfood.feature.foodscanner.data.parser.FoodAnalysisJsonParser
import com.weappsinc.scanfood.feature.foodscanner.data.remote.FoodScanRemoteDataSource
import com.weappsinc.scanfood.feature.foodscanner.data.util.FoodImageDecoder
import com.weappsinc.scanfood.feature.foodscanner.data.util.NetworkChecker
import com.weappsinc.scanfood.feature.foodscanner.domain.usecase.AnalyzeFoodFromUriUseCase
import com.weappsinc.scanfood.feature.foodscanner.presentation.FoodAnalysisViewModel
import com.weappsinc.scanfood.feature.foodscanner.presentation.mapper.FoodScannerErrorMapper
import com.weappsinc.scanfood.feature.foodscanner.domain.repository.FoodScanRepository
import com.weappsinc.scanfood.feature.foodscanner.domain.usecase.AnalyzeFoodImageUseCase
import com.weappsinc.scanfood.feature.foodscanner.domain.usecase.SyncFoodScanQuotaUseCase

class AiFoodModule(context: Context) {

    private val appContext = context.applicationContext

    private val aiService: AIService by lazy { AIService() }
    private val remote: FoodScanRemoteDataSource by lazy { FoodScanRemoteDataSource(aiService) }
    private val parser: FoodAnalysisJsonParser by lazy { FoodAnalysisJsonParser() }
    private val networkChecker: NetworkChecker by lazy { NetworkChecker(appContext) }
    private val clientIdProvider: AiClientIdProvider by lazy { AiClientIdProvider(appContext) }
    private val fingerprintProvider: DeviceFingerprintProvider by lazy {
        DeviceFingerprintProvider(appContext)
    }
    private val languageProvider: AppLanguageProvider by lazy { AppLanguageProvider() }
    private val quotaStore: FoodScanQuotaStore by lazy { FoodScanQuotaStore(appContext) }

    val foodScanRepository: FoodScanRepository by lazy {
        FoodScanRepositoryImpl(
            remote = remote,
            parser = parser,
            networkChecker = networkChecker,
            clientIdProvider = clientIdProvider,
            fingerprintProvider = fingerprintProvider,
            languageProvider = languageProvider,
            quotaStore = quotaStore,
        )
    }

    val analyzeFoodImageUseCase: AnalyzeFoodImageUseCase by lazy {
        AnalyzeFoodImageUseCase(foodScanRepository)
    }

    val syncFoodScanQuotaUseCase: SyncFoodScanQuotaUseCase by lazy {
        SyncFoodScanQuotaUseCase(foodScanRepository)
    }

    private val foodImageDecoder: FoodImageDecoder by lazy { FoodImageDecoder(appContext) }

    val analyzeFoodFromUriUseCase: AnalyzeFoodFromUriUseCase by lazy {
        AnalyzeFoodFromUriUseCase(foodImageDecoder, analyzeFoodImageUseCase)
    }

    fun foodAnalysisViewModel(): FoodAnalysisViewModel = FoodAnalysisViewModel(
        analyzeFoodFromUri = analyzeFoodFromUriUseCase,
        syncFoodScanQuota = syncFoodScanQuotaUseCase,
        errorMapper = FoodScannerErrorMapper(appContext),
    )
}
