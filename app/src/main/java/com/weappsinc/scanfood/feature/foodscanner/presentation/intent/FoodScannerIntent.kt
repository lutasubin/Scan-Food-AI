package com.weappsinc.scanfood.feature.foodscanner.presentation.intent

sealed interface FoodScannerIntent {
    data object SelectCamera : FoodScannerIntent
    data object SelectGallery : FoodScannerIntent
    data object CameraPermissionGranted : FoodScannerIntent
    data object CameraPermissionDenied : FoodScannerIntent
    data class ImagePicked(val imageUri: String) : FoodScannerIntent
    data class PhotoCaptured(val imageUri: String) : FoodScannerIntent
    data object StartAnalysis : FoodScannerIntent
    data object Back : FoodScannerIntent
    data object CloseResult : FoodScannerIntent
    data object DismissError : FoodScannerIntent
}
