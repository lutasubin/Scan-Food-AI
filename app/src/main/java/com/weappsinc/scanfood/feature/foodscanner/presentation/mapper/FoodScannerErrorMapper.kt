package com.weappsinc.scanfood.feature.foodscanner.presentation.mapper

import android.content.Context
import com.weappsinc.scanfood.R
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanError

class FoodScannerErrorMapper(
    private val context: Context,
) {
    fun toMessage(error: FoodScanError): String = when (error) {
        FoodScanError.NoInternet -> context.getString(R.string.food_scanner_error_no_internet)
        FoodScanError.MissingApiKey -> context.getString(R.string.food_scanner_error_config)
        FoodScanError.ServerNotReady -> context.getString(R.string.food_scanner_error_server)
        FoodScanError.Unauthorized -> context.getString(R.string.food_scanner_error_auth)
        FoodScanError.RateLimited -> context.getString(R.string.food_scanner_error_rate_limit)
        FoodScanError.DailyScanQuotaExceeded ->
            context.getString(R.string.food_scanner_error_quota)
        FoodScanError.ApiFailure -> context.getString(R.string.food_scanner_error_api)
        FoodScanError.InvalidResponse -> context.getString(R.string.food_scanner_error_invalid)
    }

    fun cameraPermissionDeniedMessage(): String =
        context.getString(R.string.food_scanner_error_camera_permission)
}
