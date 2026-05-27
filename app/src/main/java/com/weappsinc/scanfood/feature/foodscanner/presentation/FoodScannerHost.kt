package com.weappsinc.scanfood.feature.foodscanner.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.weappsinc.scanfood.feature.foodscanner.presentation.analyzing.AnalyzingScreen
import com.weappsinc.scanfood.feature.foodscanner.presentation.camera.CameraScreen
import com.weappsinc.scanfood.feature.foodscanner.presentation.intent.FoodScannerIntent
import com.weappsinc.scanfood.feature.foodscanner.presentation.picker.PickerScreen
import com.weappsinc.scanfood.feature.foodscanner.presentation.preview.PreviewScreen
import com.weappsinc.scanfood.feature.foodscanner.presentation.result.ResultScreen
import com.weappsinc.scanfood.feature.foodscanner.presentation.state.FoodAnalysisUiState
import com.weappsinc.scanfood.feature.foodscanner.presentation.state.FoodScannerPhase
import com.weappsinc.scanfood.ui.theme.FoodScannerTokens

@Composable
fun FoodScannerHost(
    uiState: FoodAnalysisUiState,
    onIntent: (FoodScannerIntent) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FoodScannerTokens.ScreenBackground),
    ) {
        when (uiState.phase) {
            FoodScannerPhase.Picker -> {
                PickerScreen(
                    scansRemaining = uiState.scansRemainingToday,
                    onCameraClick = { onIntent(FoodScannerIntent.SelectCamera) },
                    onGalleryClick = { onIntent(FoodScannerIntent.SelectGallery) },
                )
            }
            FoodScannerPhase.Camera -> {
                CameraScreen(
                    onPhotoCaptured = { onIntent(FoodScannerIntent.PhotoCaptured(it)) },
                    onBack = { onIntent(FoodScannerIntent.Back) },
                )
            }
            FoodScannerPhase.Preview -> {
                val uri = uiState.previewImageUri
                if (uri != null) {
                    PreviewScreen(
                        imageUri = uri,
                        onStartAnalysis = { onIntent(FoodScannerIntent.StartAnalysis) },
                        onBack = { onIntent(FoodScannerIntent.Back) },
                    )
                }
            }
            FoodScannerPhase.Analyzing -> {
                val uri = uiState.previewImageUri
                if (uri != null) {
                    AnalyzingScreen(imageUri = uri)
                }
            }
            FoodScannerPhase.Result -> {
                val uri = uiState.previewImageUri
                val analysis = uiState.analysis
                if (uri != null && analysis != null) {
                    ResultScreen(
                        imageUri = uri,
                        analysis = analysis,
                        onClose = { onIntent(FoodScannerIntent.CloseResult) },
                    )
                }
            }
        }

        uiState.inlineError?.let { message ->
            Text(
                text = message,
                color = FoodScannerTokens.ReduceRed,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp),
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
