package com.weappsinc.scanfood.feature.foodscanner.domain.usecase

import android.graphics.Bitmap
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodAnalysis
import io.mockk.mockk
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanError
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanResult
import com.weappsinc.scanfood.feature.foodscanner.domain.repository.FoodScanRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyzeFoodImageUseCaseTest {

    @Test
    fun invoke_delegatesToRepository() = runTest {
        val expected = FoodAnalysis(
            foodName = "Test",
            calories = 100,
            protein = 1.0,
            carbs = 2.0,
            fat = 3.0,
            summary = "s",
            increaseTips = emptyList(),
            reduceTips = emptyList(),
        )
        val repo = FakeFoodScanRepository(analyzeResult = FoodScanResult.Success(expected))
        val useCase = AnalyzeFoodImageUseCase(repo)
        val bitmap = mockk<Bitmap>(relaxed = true)
        val result = useCase(bitmap)
        assertTrue(result is FoodScanResult.Success)
        assertEquals(expected, (result as FoodScanResult.Success).data)
        assertEquals(1, repo.analyzeCalls)
    }

    @Test
    fun invoke_propagatesError() = runTest {
        val repo = FakeFoodScanRepository(
            analyzeResult = FoodScanResult.Error(FoodScanError.DailyScanQuotaExceeded),
        )
        val useCase = AnalyzeFoodImageUseCase(repo)
        val result = useCase(mockk<Bitmap>(relaxed = true))
        assertTrue(result is FoodScanResult.Error)
        assertEquals(
            FoodScanError.DailyScanQuotaExceeded,
            (result as FoodScanResult.Error).error,
        )
    }

    private class FakeFoodScanRepository(
        private val analyzeResult: FoodScanResult<FoodAnalysis>,
    ) : FoodScanRepository {
        var analyzeCalls = 0

        override suspend fun analyzeFoodImage(bitmap: Bitmap): FoodScanResult<FoodAnalysis> {
            analyzeCalls++
            return analyzeResult
        }

        override suspend fun syncQuota() = FoodScanResult.Error(FoodScanError.ApiFailure)
    }
}
