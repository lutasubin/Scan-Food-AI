package com.weappsinc.scanfood.feature.foodscanner.data.util

import android.content.Context
import androidx.core.content.FileProvider
import java.io.File

object FoodScanCaptureStore {
    fun createCaptureFile(context: Context): File {
        val dir = File(context.cacheDir, "food_scan").apply { mkdirs() }
        return File(dir, "capture_${System.currentTimeMillis()}.jpg")
    }

    fun toShareableUri(context: Context, file: File): String {
        val authority = "${context.packageName}.fileprovider"
        return FileProvider.getUriForFile(context, authority, file).toString()
    }
}
