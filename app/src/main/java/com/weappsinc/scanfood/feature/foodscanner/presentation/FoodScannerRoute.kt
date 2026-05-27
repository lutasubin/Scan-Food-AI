package com.weappsinc.scanfood.feature.foodscanner.presentation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.weappsinc.scanfood.ScanFoodApplication
import com.weappsinc.scanfood.core.presentation.collectUiState
import com.weappsinc.scanfood.feature.foodscanner.presentation.effect.FoodScannerEffect
import com.weappsinc.scanfood.feature.foodscanner.presentation.intent.FoodScannerIntent

@Composable
fun FoodScannerRoute(
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val context = LocalContext.current
    val app = context.applicationContext as ScanFoodApplication
    val viewModel: FoodAnalysisViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                app.aiFoodModule.foodAnalysisViewModel() as T
        },
    )
    val uiState = viewModel.uiState.collectUiState()

    val imagePicker = rememberLauncherForActivityResult(
        contract = PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.onIntent(FoodScannerIntent.ImagePicked(uri.toString()))
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.onIntent(FoodScannerIntent.CameraPermissionGranted)
        } else {
            viewModel.onIntent(FoodScannerIntent.CameraPermissionDenied)
        }
    }

    androidx.compose.runtime.LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is FoodScannerEffect.ShowMessage ->
                    snackbarHostState.showSnackbar(effect.message)
                FoodScannerEffect.LaunchImagePicker ->
                    imagePicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                FoodScannerEffect.RequestCameraPermission -> {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        viewModel.onIntent(FoodScannerIntent.CameraPermissionGranted)
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
            }
        }
    }

    FoodScannerHost(
        uiState = uiState.value,
        onIntent = viewModel::onIntent,
        snackbarHostState = snackbarHostState,
    )
}
