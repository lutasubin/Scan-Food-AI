package com.weappsinc.scanfood.core.device

import android.content.Context
import android.provider.Settings
import java.security.MessageDigest

class DeviceFingerprintProvider(
    private val context: Context,
) {
    fun getFingerprint(): String {
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID,
        ) ?: "unknown"
        val seed = "scan_food_v1:$androidId:${context.packageName}"
        val digest = MessageDigest.getInstance("SHA-256").digest(seed.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
