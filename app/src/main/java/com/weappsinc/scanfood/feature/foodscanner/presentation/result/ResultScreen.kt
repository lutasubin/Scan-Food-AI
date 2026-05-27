package com.weappsinc.scanfood.feature.foodscanner.presentation.result

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.weappsinc.scanfood.R
import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodAnalysis
import com.weappsinc.scanfood.ui.theme.FoodScannerDimens
import com.weappsinc.scanfood.ui.theme.FoodScannerTokens

@Composable
fun ResultScreen(
    imageUri: String,
    analysis: FoodAnalysis,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = FoodScannerDimens.ScreenPadding),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.food_scanner_meal_nutrition),
                color = FoodScannerTokens.TitleText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.food_scanner_close),
                    tint = FoodScannerTokens.TitleText,
                )
            }
        }
        AsyncImage(
            model = imageUri,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(FoodScannerDimens.ImageRadius)),
            contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = analysis.foodName,
                color = FoodScannerTokens.TitleText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            CaloriesBadge(calories = analysis.calories)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = analysis.summary,
            color = FoodScannerTokens.BodyText,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MacroCard(
                label = stringResource(R.string.food_scanner_protein),
                value = "${analysis.protein.toInt()}g",
                accent = FoodScannerTokens.ProteinAccent,
                background = FoodScannerTokens.ProteinBg,
                modifier = Modifier.weight(1f),
            )
            MacroCard(
                label = stringResource(R.string.food_scanner_carbs),
                value = "${analysis.carbs.toInt()}g",
                accent = FoodScannerTokens.CarbsAccent,
                background = FoodScannerTokens.CarbsBg,
                modifier = Modifier.weight(1f),
            )
            MacroCard(
                label = stringResource(R.string.food_scanner_fat),
                value = "${analysis.fat.toInt()}g",
                accent = FoodScannerTokens.FatAccent,
                background = FoodScannerTokens.FatBg,
                modifier = Modifier.weight(1f),
            )
        }
        if (analysis.increaseTips.isNotEmpty() || analysis.reduceTips.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            StrategyCard(analysis = analysis)
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun CaloriesBadge(calories: Int) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = FoodScannerTokens.CardBackground,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.food_scanner_kcal),
                color = FoodScannerTokens.BodyText,
                fontSize = 11.sp,
            )
            Text(
                text = calories.toString(),
                color = FoodScannerTokens.CaloriesAccent,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun MacroCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    background: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .height(FoodScannerDimens.MacroCardHeight)
            .clip(RoundedCornerShape(FoodScannerDimens.CardRadius))
            .background(background)
            .padding(12.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = label, color = FoodScannerTokens.BodyText, fontSize = 12.sp)
        Text(
            text = value,
            color = accent,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun StrategyCard(analysis: FoodAnalysis) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, FoodScannerTokens.ScreenBackground, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = FoodScannerTokens.CardBackground,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.food_scanner_weight_strategy),
                color = FoodScannerTokens.TitleText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
            analysis.increaseTips.firstOrNull()?.let { tip ->
                Spacer(modifier = Modifier.height(12.dp))
                TipRow(
                    text = tip,
                    color = FoodScannerTokens.IncreaseGreen,
                    icon = Icons.Default.TrendingUp,
                )
            }
            analysis.reduceTips.firstOrNull()?.let { tip ->
                Spacer(modifier = Modifier.height(10.dp))
                TipRow(
                    text = tip,
                    color = FoodScannerTokens.ReduceRed,
                    icon = Icons.Default.TrendingDown,
                )
            }
        }
    }
}

@Composable
private fun TipRow(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = text,
            color = color,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}
