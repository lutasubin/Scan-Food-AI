package com.weappsinc.scanfood.feature.foodscanner.domain.usecase

import android.graphics.Bitmap
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodAnalysis
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanResult
import com.weappsinc.scanfood.feature.foodscanner.domain.repository.FoodScanRepository

class AnalyzeFoodImageUseCase(
    private val repository: FoodScanRepository,
) {
    suspend operator fun invoke(bitmap: Bitmap): FoodScanResult<FoodAnalysis> =
        repository.analyzeFoodImage(bitmap)
}
