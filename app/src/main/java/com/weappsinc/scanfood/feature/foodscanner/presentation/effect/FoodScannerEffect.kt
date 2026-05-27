package com.weappsinc.scanfood.feature.foodscanner.presentation.effect

sealed interface FoodScannerEffect {
    data class ShowMessage(val message: String) : FoodScannerEffect
    data object LaunchImagePicker : FoodScannerEffect
    data object RequestCameraPermission : FoodScannerEffect
}
