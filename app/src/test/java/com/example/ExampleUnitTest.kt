package com.example

import com.example.util.WaterEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun test_ideal_water_parameters_gives_high_score() {
        val eval = WaterEvaluator.evaluate(
            ph = 7.2,
            tds = 100.0,
            hardness = 120.0,
            nitrate = 8.0,
            fluoride = 0.8,
            chlorine = 0.4,
            iron = 0.05
        )

        // Ideal water conditions must grade as "عالی" or "خوب" with score > 85
        assertTrue("امتیاز آزمایش ایده‌آل باید بالا باشد: ${eval.score}", eval.score >= 85)
        assertEquals("عالی", eval.status)
    }

    @Test
    fun test_high_nitrate_severely_degrades_score() {
        // High nitrate is dangerous for infants (>50 mg/L)
        val eval = WaterEvaluator.evaluate(
            ph = 7.0,
            tds = 150.0,
            hardness = 150.0,
            nitrate = 55.0, // High/Hazardous
            fluoride = 0.8,
            chlorine = 0.5,
            iron = 0.1
        )

        assertTrue("وجود نیترات بالا باید امتیاز را شدیداً سرکوب کند: ${eval.score}", eval.score < 60)
        assertTrue(eval.interpretations.any { it.contains("نیترات") })
    }

    @Test
    fun test_extreme_levels_status_evaluation() {
        val eval = WaterEvaluator.evaluate(
            ph = 9.5,      // Alkaline
            tds = 1200.0,  // Extreme TDS
            hardness = 550.0, // Very Hard
            nitrate = 90.0,   // Critical Nitrate
            fluoride = 4.0,   // Critical Fluoride
            chlorine = 2.5,   // Heavy chlorine
            iron = 1.2        // Reddish iron mud
        )

        assertEquals("نامناسب", eval.status)
        assertTrue("امتیاز باید کمتر از ۳۰ باشد", eval.score < 30)
    }
}
