package com.weappsinc.scanfood.feature.foodscanner.domain.model

data class FoodAnalysis(
    val foodName: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val summary: String,
    val increaseTips: List<String>,
    val reduceTips: List<String>,
)
