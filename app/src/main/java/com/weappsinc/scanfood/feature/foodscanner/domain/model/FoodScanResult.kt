package com.weappsinc.scanfood.feature.foodscanner.domain.model

sealed interface FoodScanResult<out T> {
    data class Success<T>(val data: T) : FoodScanResult<T>

    data class Error(
        val error: FoodScanError,
        val debugMessage: String? = null,
    ) : FoodScanResult<Nothing>
}
