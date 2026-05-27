package com.weappsinc.scanfood.feature.foodscanner.data.parser

import com.weappsinc.scanfood.feature.foodscanner.domain.model.FoodAnalysis
import org.json.JSONArray
import org.json.JSONObject

class FoodAnalysisJsonParser {

    fun parse(raw: String): FoodAnalysis? {
        val jsonText = unwrapJsonText(raw) ?: return null
        val root = runCatching { JSONObject(jsonText) }.getOrNull() ?: return null

        val nutrition = when {
            root.has("nutrition") -> root.optJSONObject("nutrition")
            root.has("food_name") || root.has("foodName") -> root
            else -> extractFromGemini(root)
        } ?: return null

        return parseNutritionObject(nutrition)
    }

    private fun extractFromGemini(root: JSONObject): JSONObject? {
        val candidates = root.optJSONArray("candidates") ?: return null
        if (candidates.length() == 0) return null
        val parts = candidates.getJSONObject(0)
            .optJSONObject("content")
            ?.optJSONArray("parts") ?: return null
        if (parts.length() == 0) return null
        val text = parts.getJSONObject(0).optString("text")
        if (text.isBlank()) return null
        val inner = unwrapJsonText(text) ?: return null
        return runCatching { JSONObject(inner) }.getOrNull()
    }

    private fun parseNutritionObject(obj: JSONObject): FoodAnalysis? {
        val foodName = obj.optStringAny("food_name", "foodName") ?: return null
        val calories = obj.optNumberAny("calories")?.toInt() ?: return null
        val protein = obj.optNumberAny("protein") ?: return null
        val carbs = obj.optNumberAny("carbs") ?: return null
        val fat = obj.optNumberAny("fat") ?: return null
        val summary = obj.optStringAny("summary") ?: return null
        val increase = obj.optStringListAny("increase_tips", "increaseTips") ?: return null
        val reduce = obj.optStringListAny("reduce_tips", "reduceTips") ?: return null

        return FoodAnalysis(
            foodName = foodName,
            calories = calories,
            protein = protein,
            carbs = carbs,
            fat = fat,
            summary = summary,
            increaseTips = increase,
            reduceTips = reduce,
        )
    }

    private fun unwrapJsonText(raw: String): String? {
        var text = raw.trim()
        if (text.startsWith("```")) {
            text = text.removePrefix("```json").removePrefix("```").trim()
            if (text.endsWith("```")) {
                text = text.removeSuffix("```").trim()
            }
        }
        return text.ifBlank { null }
    }

    private fun JSONObject.optStringAny(vararg keys: String): String? {
        for (key in keys) {
            if (has(key) && !isNull(key)) {
                val v = optString(key)
                if (v.isNotBlank()) return v
            }
        }
        return null
    }

    private fun JSONObject.optNumberAny(vararg keys: String): Double? {
        for (key in keys) {
            if (!has(key) || isNull(key)) continue
            return when (val v = opt(key)) {
                is Number -> v.toDouble()
                is String -> v.toDoubleOrNull()
                else -> null
            }
        }
        return null
    }

    private fun JSONObject.optStringListAny(vararg keys: String): List<String>? {
        for (key in keys) {
            if (!has(key) || isNull(key)) continue
            val arr = optJSONArray(key) ?: continue
            return (0 until arr.length()).mapNotNull { i ->
                arr.optString(i).takeIf { it.isNotBlank() }
            }
        }
        return null
    }
}
