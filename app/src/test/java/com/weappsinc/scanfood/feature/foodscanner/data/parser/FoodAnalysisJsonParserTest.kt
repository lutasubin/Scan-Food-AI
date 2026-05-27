package com.weappsinc.scanfood.feature.foodscanner.data.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FoodAnalysisJsonParserTest {

    private val parser = FoodAnalysisJsonParser()

    @Test
    fun parse_plainJson_success() {
        val raw = """
            {
              "food_name": "Phở bò",
              "calories": 450,
              "protein": 28,
              "carbs": 55,
              "fat": 12,
              "summary": "Giàu carb",
              "increase_tips": ["Thêm rau"],
              "reduce_tips": ["Ít nước dùng"]
            }
        """.trimIndent()

        val result = parser.parse(raw)
        assertNotNull(result)
        assertEquals("Phở bò", result!!.foodName)
        assertEquals(450, result.calories)
        assertEquals(listOf("Thêm rau"), result.increaseTips)
    }

    @Test
    fun parse_fencedJson_success() {
        val raw = """
            ```json
            {"food_name":"Salad","calories":120,"protein":4,"carbs":10,"fat":6,
            "summary":"Nhẹ","increase_tips":[],"reduce_tips":[]}
            ```
        """.trimIndent()
        assertNotNull(parser.parse(raw))
    }

    @Test
    fun parse_edgeWrapperNutrition_success() {
        val raw = """
            {"ok":true,"nutrition":{"food_name":"Cơm","calories":300,"protein":6,
            "carbs":60,"fat":2,"summary":"OK","increase_tips":["Rau"],
            "reduce_tips":[]}}
        """.trimIndent()
        assertEquals("Cơm", parser.parse(raw)?.foodName)
    }

    @Test
    fun parse_invalid_returnsNull() {
        assertNull(parser.parse("{}"))
    }
}
