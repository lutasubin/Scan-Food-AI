package com.weappsinc.scanfood.core.locale

import java.util.Locale

class AppLanguageProvider {
    fun getLanguageCode(): String {
        val tag = Locale.getDefault().toLanguageTag()
        return tag.substringBefore('-').ifBlank { "vi" }
    }

    fun getTimezoneId(): String =
        java.util.TimeZone.getDefault().id
}
