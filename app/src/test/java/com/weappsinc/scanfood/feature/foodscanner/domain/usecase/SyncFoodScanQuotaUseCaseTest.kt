package com.weappsinc.scanfood.feature.foodscanner.domain.usecase

import android.graphics.Bitmap
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanError
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanQuotaStatus
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodScanResult
import com.weappsinc.scanfood.feature.foodscanner.domain.repository.FoodScanRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncFoodScanQuotaUseCaseTest {

    @Test
    fun invoke_returnsQuotaFromRepository() = runTest {
        val status = FoodScanQuotaStatus(scansToday = 2, remaining = 3, dailyLimit = 5)
        val repo = FakeRepo(quotaResult = FoodScanResult.Success(status))
        val useCase = SyncFoodScanQuotaUseCase(repo)

        val result = useCase()
        assertTrue(result is FoodScanResult.Success)
        assertEquals(status, (result as FoodScanResult.Success).data)
    }

    private class FakeRepo(
        private val quotaResult: FoodScanResult<FoodScanQuotaStatus>,
    ) : FoodScanRepository {
        override suspend fun analyzeFoodImage(bitmap: Bitmap) =
            FoodScanResult.Error(FoodScanError.ApiFailure)

        override suspend fun syncQuota() = quotaResult
    }
}
