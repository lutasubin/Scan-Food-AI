package com.weappsinc.scanfood.feature.foodscanner.domain.usecase

import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanQuotaStatus
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanResult
import com.weappsinc.scanfood.feature.foodscanner.domain.repository.FoodScanRepository

class SyncFoodScanQuotaUseCase(
    private val repository: FoodScanRepository,
) {
    suspend operator fun invoke(): FoodScanResult<FoodScanQuotaStatus> = repository.syncQuota()
}
