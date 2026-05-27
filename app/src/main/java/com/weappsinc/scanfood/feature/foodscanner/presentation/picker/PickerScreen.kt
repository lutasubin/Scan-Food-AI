package com.weappsinc.scanfood.feature.foodscanner.presentation.picker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weappsinc.scanfood.R
import com.weappsinc.scanfood.ui.theme.FoodScannerDimens
import com.weappsinc.scanfood.ui.theme.FoodScannerTokens

@Composable
fun PickerScreen(
    scansRemaining: Int?,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(FoodScannerDimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.food_scanner_picker_title),
            color = FoodScannerTokens.TitleText,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        scansRemaining?.let { remaining ->
            Text(
                text = stringResource(R.string.food_scanner_scans_remaining, remaining),
                color = FoodScannerTokens.BodyText,
                fontSize = 14.sp,
            )
        }
        Spacer(modifier = Modifier.height(40.dp))
        Button(
            onClick = onCameraClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(FoodScannerDimens.ButtonHeight),
            shape = RoundedCornerShape(percent = 50),
            colors = ButtonDefaults.buttonColors(
                containerColor = FoodScannerTokens.PrimaryBlue,
            ),
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Text(
                text = stringResource(R.string.food_scanner_use_camera),
                modifier = Modifier.padding(start = 8.dp),
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onGalleryClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(FoodScannerDimens.ButtonHeight),
            shape = RoundedCornerShape(percent = 50),
        ) {
            Icon(
                Icons.Default.PhotoLibrary,
                contentDescription = null,
                tint = FoodScannerTokens.PrimaryBlue,
            )
            Text(
                text = stringResource(R.string.food_scanner_pick_gallery),
                modifier = Modifier.padding(start = 8.dp),
                color = FoodScannerTokens.PrimaryBlue,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
