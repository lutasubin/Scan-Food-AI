package com.weappsinc.scanfood.feature.foodscanner.presentation.state

import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodAnalysis

data class FoodAnalysisUiState(
    val phase: FoodScannerPhase = FoodScannerPhase.Picker,
    val previewImageUri: String? = null,
    val analysis: FoodAnalysis? = null,
    val scansRemainingToday: Int? = null,
    val inlineError: String? = null,
)
