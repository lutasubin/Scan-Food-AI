package com.weappsinc.scanfood.feature.foodscanner.domain.model

data class FoodScanQuotaStatus(
    val scansToday: Int,
    val remaining: Int,
    val dailyLimit: Int,
)
