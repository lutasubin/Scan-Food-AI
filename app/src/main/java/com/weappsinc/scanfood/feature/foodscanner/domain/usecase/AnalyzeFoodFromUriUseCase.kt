package com.weappsinc.scanfood.feature.foodscanner.domain.usecase

import com.weappsinc.scanfood.feature.foodscanner.data.util.FoodImageDecoder
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodAnalysis
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanError
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanResult

class AnalyzeFoodFromUriUseCase(
    private val decoder: FoodImageDecoder,
    private val analyzeFoodImage: AnalyzeFoodImageUseCase,
) {
    suspend operator fun invoke(uri: String): FoodScanResult<FoodAnalysis> {
        val bitmap = decoder.decode(uri)
            ?: return FoodScanResult.Error(FoodScanError.InvalidResponse, "Cannot decode image")
        return analyzeFoodImage(bitmap)
    }
}
