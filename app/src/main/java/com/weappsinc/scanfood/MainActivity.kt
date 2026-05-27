package com.weappsinc.scanfood

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.weappsinc.scanfood.feature.foodscanner.presentation.FoodScannerRoute
import com.weappsinc.scanfood.ui.theme.Scan_foodTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Scan_foodTheme {
                FoodScannerRoute()
            }
        }
    }
}
