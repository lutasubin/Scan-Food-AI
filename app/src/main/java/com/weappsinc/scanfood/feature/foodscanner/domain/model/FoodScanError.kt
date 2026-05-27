package com.weappsinc.scanfood.feature.foodscanner.domain.model

enum class FoodScanError {
    NoInternet,
    MissingApiKey,
    ServerNotReady,
    Unauthorized,
    RateLimited,
    DailyScanQuotaExceeded,
    ApiFailure,
    InvalidResponse,
}
