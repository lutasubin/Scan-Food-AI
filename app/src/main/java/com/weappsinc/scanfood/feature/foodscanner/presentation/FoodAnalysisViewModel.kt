package com.weappsinc.scanfood.feature.foodscanner.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanResult
import com.weappsinc.scanfood.feature.foodscanner.domain.usecase.AnalyzeFoodFromUriUseCase
import com.weappsinc.scanfood.feature.foodscanner.domain.usecase.SyncFoodScanQuotaUseCase
import com.weappsinc.scanfood.feature.foodscanner.presentation.effect.FoodScannerEffect
import com.weappsinc.scanfood.feature.foodscanner.presentation.intent.FoodScannerIntent
import com.weappsinc.scanfood.feature.foodscanner.presentation.mapper.FoodScannerErrorMapper
import com.weappsinc.scanfood.feature.foodscanner.presentation.state.FoodAnalysisUiState
import com.weappsinc.scanfood.feature.foodscanner.presentation.state.FoodScannerPhase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FoodAnalysisViewModel(
    private val analyzeFoodFromUri: AnalyzeFoodFromUriUseCase,
    private val syncFoodScanQuota: SyncFoodScanQuotaUseCase,
    private val errorMapper: FoodScannerErrorMapper,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        FoodAnalysisUiState(phase = FoodScannerPhase.Picker),
    )
    val uiState: StateFlow<FoodAnalysisUiState> = _uiState.asStateFlow()

    private val _effects = Channel<FoodScannerEffect>(Channel.BUFFERED)
    val effects: Flow<FoodScannerEffect> = _effects.receiveAsFlow()

    init {
        refreshQuota()
    }

    private fun refreshQuota() {
        viewModelScope.launch {
            when (val result = syncFoodScanQuota()) {
                is FoodScanResult.Success ->
                    _uiState.update { it.copy(scansRemainingToday = result.data.remaining) }
                is FoodScanResult.Error -> Unit
            }
        }
    }

    fun onIntent(intent: FoodScannerIntent) {
        when (intent) {
            FoodScannerIntent.SelectCamera -> emitEffect(FoodScannerEffect.RequestCameraPermission)
            FoodScannerIntent.SelectGallery -> emitEffect(FoodScannerEffect.LaunchImagePicker)
            FoodScannerIntent.CameraPermissionGranted ->
                _uiState.update { it.copy(phase = FoodScannerPhase.Camera, inlineError = null) }
            FoodScannerIntent.CameraPermissionDenied ->
                emitEffect(FoodScannerEffect.ShowMessage(errorMapper.cameraPermissionDeniedMessage()))
            is FoodScannerIntent.ImagePicked -> onImageReady(intent.imageUri)
            is FoodScannerIntent.PhotoCaptured -> onImageReady(intent.imageUri)
            FoodScannerIntent.StartAnalysis -> startAnalysis()
            FoodScannerIntent.Back -> onBackStep()
            FoodScannerIntent.CloseResult -> goToPicker()
            FoodScannerIntent.DismissError -> _uiState.update { it.copy(inlineError = null) }
        }
    }

    private fun onImageReady(uri: String) {
        _uiState.update {
            it.copy(
                phase = FoodScannerPhase.Preview,
                previewImageUri = uri,
                analysis = null,
                inlineError = null,
            )
        }
    }

    private fun startAnalysis() {
        val uri = _uiState.value.previewImageUri ?: return
        _uiState.update {
            it.copy(phase = FoodScannerPhase.Analyzing, inlineError = null)
        }
        viewModelScope.launch {
            when (val result = analyzeFoodFromUri(uri)) {
                is FoodScanResult.Success -> {
                    when (val quota = syncFoodScanQuota()) {
                        is FoodScanResult.Success ->
                            _uiState.update { it.copy(scansRemainingToday = quota.data.remaining) }
                        is FoodScanResult.Error -> Unit
                    }
                    _uiState.update {
                        it.copy(
                            phase = FoodScannerPhase.Result,
                            analysis = result.data,
                            inlineError = null,
                        )
                    }
                }
                is FoodScanResult.Error -> {
                    val message = errorMapper.toMessage(result.error)
                    _uiState.update {
                        it.copy(phase = FoodScannerPhase.Preview, inlineError = message)
                    }
                    emitEffect(FoodScannerEffect.ShowMessage(message))
                }
            }
        }
    }

    private fun onBackStep() {
        when (_uiState.value.phase) {
            FoodScannerPhase.Camera, FoodScannerPhase.Preview -> goToPicker()
            FoodScannerPhase.Analyzing, FoodScannerPhase.Result, FoodScannerPhase.Picker -> Unit
        }
    }

    private fun goToPicker() {
        _uiState.value = FoodAnalysisUiState(
            phase = FoodScannerPhase.Picker,
            scansRemainingToday = _uiState.value.scansRemainingToday,
        )
    }

    private fun emitEffect(effect: FoodScannerEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
