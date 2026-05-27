package com.weappsinc.scanfood.feature.foodscanner.domain.repository

import android.graphics.Bitmap
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodAnalysis
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanQuotaStatus
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanResult

interface FoodScanRepository {
    suspend fun analyzeFoodImage(bitmap: Bitmap): FoodScanResult<FoodAnalysis>
    suspend fun syncQuota(): FoodScanResult<FoodScanQuotaStatus>
}
