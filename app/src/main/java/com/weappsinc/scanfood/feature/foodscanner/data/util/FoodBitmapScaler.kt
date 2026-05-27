package com.weappsinc.scanfood.feature.foodscanner.data.util

import android.graphics.Bitmap
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object FoodBitmapScaler {
    private const val MAX_EDGE_PX = 1280
    const val JPEG_QUALITY = 80

    fun scaleForScan(source: Bitmap): Bitmap {
        val maxEdge = max(source.width, source.height)
        if (maxEdge <= MAX_EDGE_PX) return source
        val scale = MAX_EDGE_PX.toFloat() / maxEdge
        val w = (source.width * scale).roundToInt().coerceAtLeast(1)
        val h = (source.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, w, h, true)
    }

    fun toJpegBase64(bitmap: Bitmap, recycleAfter: Boolean = false): String {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)
        if (recycleAfter && !bitmap.isRecycled) {
            bitmap.recycle()
        }
        return android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.NO_WRAP)
    }
}
