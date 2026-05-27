package com.weappsinc.scanfood

import android.app.Application
import com.weappsinc.scanfood.core.di.AiFoodModule

class ScanFoodApplication : Application() {

    lateinit var aiFoodModule: AiFoodModule
        private set

    override fun onCreate() {
        super.onCreate()
        aiFoodModule = AiFoodModule(this)
    }
}
