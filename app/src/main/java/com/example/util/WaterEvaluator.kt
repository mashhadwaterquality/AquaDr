package com.example.util

import com.example.data.entity.WaterAnalysisEntity

object WaterEvaluator {

    data class EvaluationResult(
        val score: Int,
        val status: String, // 'عالی', 'خوب', 'قابل قبول', 'نیاز به بررسی', 'نامناسب'
        val statusColorStr: String, // Hex string for convenience
        val interpretations: List<String>,
        val recommendations: List<String>
    )

    fun evaluate(
        ph: Double,
        tds: Double,
        hardness: Double,
        nitrate: Double,
        fluoride: Double,
        chlorine: Double,
        iron: Double
    ): EvaluationResult {
        // --- Weighted Scoring System ---
        // Weights:
        // Nitrate: 5, Fluoride: 4, TDS: 3, pH: 3, Hardness: 2, Chlorine: 2, Iron: 2
        // Total Weights = 21

        val phScore = evaluatePh(ph)
        val tdsScore = evaluateTds(tds)
        val hardnessScore = evaluateHardness(hardness)
        val nitrateScore = evaluateNitrate(nitrate)
        val fluorideScore = evaluateFluoride(fluoride)
        val chlorineScore = evaluateChlorine(chlorine)
        val ironScore = evaluateIron(iron)

        val totalWeightedScore = (
            (phScore * 3) +
            (tdsScore * 3) +
            (hardnessScore * 2) +
            (nitrateScore * 5) +
            (fluorideScore * 4) +
            (chlorineScore * 2) +
            (ironScore * 2)
        )
        val finalScore = (totalWeightedScore / 21.0).toInt().coerceIn(0, 100)

        // Status Level based on Score
        val status = when {
            finalScore >= 90 -> "عالی"
            finalScore >= 75 -> "خوب"
            finalScore >= 60 -> "قابل قبول"
            finalScore >= 40 -> "نیاز به بررسی"
            else -> "نامناسب"
        }

        val statusColorStr = when {
            finalScore >= 90 -> "#10B981" // Green
            finalScore >= 75 -> "#3B82F6" // Blue
            finalScore >= 60 -> "#F59E0B" // Amber
            finalScore >= 40 -> "#EF4444" // Red orange
            else -> "#DC2626" // Red
        }

        // --- Generate Persian Interpretations & Plain Explanations ---
        val interpretations = mutableListOf<String>()
        val recommendations = mutableListOf<String>()

        // 1. pH Interpretation
        if (ph < 6.5) {
            interpretations.add("آب اسیدی است (pH کمتر از ۶.۵). این امر می‌تواند باعث خوردگی لوله‌های فلزی و ایجاد طعم نامطلوب فلزی در آب شود.")
            recommendations.add("استفاده از فیلترهای بالا برنده pH (مانند فیلتر مینرال) در دستگاه تصفیه آب پیشنهاد می‌شود.")
        } else if (ph > 8.5) {
            interpretations.add("آب بیش از حد قلیایی است (pH بیشتر از ۸.۵). این حالت با ایجاد حس لیزی یا طعم صابونی در دهان همراه است.")
            recommendations.add("بررسی دوره‌ای سلامت آب کماکان توصیه می‌شود.")
        } else {
            interpretations.add("میزان اسیدیته (pH) آب کاملا متوازن و در محدوده استاندارد سلامت (۶.۵ تا ۸.۵) قرار دارد.")
        }

        // 2. TDS Interpretation
        if (tds < 50) {
            interpretations.add("میزان کل مواد جامد محلول (TDS) بسیار کم است (کمتر از ۵۰ میلی‌گرم در لیتر). این آب عاری از هرگونه املاح مفید معدنی بوده و ممکن است طعم تلخی داشته باشد.")
            recommendations.add("پیشنهاد می‌شود از فیلترهای معدنی‌ساز (Mineral / Post Carbon) برای بازگرداندن املاح استفاده کنید.")
        } else if (tds in 50.0..150.0) {
            interpretations.add("میزان سختی کل و TDS آب ایده‌آل‌ترین حالت برای شرب خانگی است (بین ۵۰ تا ۱۵۰). طعم آب بسیار گواراست.")
        } else if (tds in 150.1..350.0) {
            interpretations.add("میزان تداخلات املاح سبک آب در محدوده معمولی و معقول است.")
        } else if (tds in 350.1..500.0) {
            interpretations.add("میزان املاح محلول (TDS) نسبتاً بالاست. اگرچه غیربهداشتی نیست، اما ممکن است طعم متفاوتی پدید آورد.")
            recommendations.add("نصب یک دستگاه تصفیه آب با تکنولوژی اسمز معکوس (RO) به بهبود طعم و کیفیت کمک شایانی می‌کند.")
        } else {
            interpretations.add("املاح کل محلول (TDS) بالاتر از محدوده توصیه شده است (بیش از ۵۰۰). این امر طعم سنگینی ایجاد کرده و رسوب شدیدی به همراه دارد.")
            recommendations.add("استفاده از تصفیه آب اسمز معکوس در این شرایط کاملا ضروری است.")
        }

        // 3. Hardness Interpretation
        if (hardness < 60) {
            interpretations.add("آب بسیار سبک و نرم است. این حالت خطری برای سلامتی ندارد اما فاقد کلسیم و منیزیم کافی است.")
        } else if (hardness in 100.0..200.0) {
            interpretations.add("سختی آب در محدوده بهینه (۱۰۰ تا ۲۰۰) قرار دارد که کلسیم و منیزیم مناسبی را بدون ایجاد رسوب تامین می‌کند.")
        } else if (hardness > 300) {
            interpretations.add("سختی آب بالاست (بیش از ۳۰۰) که باعث ایجاد رسوب در کتری، پکیج و ظروف می‌شود و ممکن است پوست را خشک کند.")
            recommendations.add("شست‌وشوی دوره‌ای سماور و کتری یا استفاده از تصفیه آب سختی‌گیر رزینی توصیه می‌شود.")
        }

        // 4. Nitrate (Critical parameter)
        if (nitrate >= 50) {
            interpretations.add("هشدار جدی: میزان نیترات آب بالاتر از حد مجاز ۵۰ میلی‌گرم بر لیتر است! این امر برای زنان باردار و سندروم نوزاد کبود (بلو بیبی) به شدت خطرناک است.")
            recommendations.add("برای مصارف آشامیدنی از آب بطری استفاده کنید یا به سرعت دستگاه ممبران اسمز معکوس (RO) خود را تعویض/نصب کنید.")
        } else if (nitrate >= 30) {
            interpretations.add("میزان نیترات در مرزهای هشدار قرار دارد (بیش از ۳۰ میلی‌گرم). پایش مکرر توصیه می‌شود.")
            recommendations.add("بررسی عملکرد فیلتر ممبران دستگاه تصفیه آب خانگی الزامی است.")
        } else {
            interpretations.add("میزان نیترات آب در حد ایمن و بسیار عالی قرار دارد.")
        }

        // 5. Fluoride
        if (fluoride >= 1.5) {
            interpretations.add("میزان فلوراید آب بالاست (بیش از ۱.۵ میلی‌گرم بر لیتر). مصرف مداوم آن ممکن است باعث ایجاد لکه‌های سفید روی دوقلوهای دندانی کودکان شود.")
            recommendations.add("استفاده از سیستم فیلتراسیون کلوخه الیافی آلومینا پدید شستشو را ترمیم یا کاهش می‌دهد.")
        } else if (fluoride < 0.5) {
            interpretations.add("میزان فلوراید آب بسیار ناچیز است؛ این امر ممکن است ریسک پوسیدگی دندان را در کودکان افزایش دهد.")
            recommendations.add("توصیه می‌شود سلامت بهداشت دهان و دندان را با مسواک فلورایده جبران کنید.")
        } else {
            interpretations.add("فلوراید آب کاملاً متناسب و مطلوب است.")
        }

        // 6. Chlorine
        if (chlorine > 0.8) {
            interpretations.add("کلر باقی‌مانده در آب زیاد است (بیش از ۰.۸). این موضوع طعم و بوی نامطبوع شدیدی شبیه به استخر پدید می‌آورد و پوست را تحریک می‌کند.")
            recommendations.add("استفاده از فیلترهای کربن فعال پیشرفته برای حذف کامل طعم و بوی کلر توصیه می‌شود.")
        } else if (chlorine < 0.2) {
            interpretations.add("کلر آزاد در آب بسیار ناچیز است (کمتر از ۰.۲). این امر خطر رشد باکتری و آلودگی‌های ثانویه میکروبی را به همراه دارد.")
            recommendations.add("مطمئن شوید آب لوله‌کشی تصفیه‌شده شهری است و راکد نمانده باشد.")
        } else {
            interpretations.add("کلر آب به اندازه بهینه جهت پیشگیری از آلودگی باکتریایی شهری تنظیم شده است.")
        }

        // 7. Iron
        if (iron >= 0.3) {
            interpretations.add("میزان آهن بالاست (بیش از ۰.۳). این وضعیت باعث تغییر رنگ آب به زرد-نارنجی، تغییر طعم چای و ایجاد لک قرمز بر تجهیزات سرویس بهداشتی می‌شود.")
            recommendations.add("استفاده از فیلترهای الیافی با منافذ دقیق‌تر یا فیلترهای تصفیه اختصاصی آهن پیشنهاد می‌شود.")
        } else {
            interpretations.add("میزان آهن محلول آب در استاندارد معقول و ناچیز قرار دارد.")
        }

        // General recommendations:
        if (finalScore < 75) {
            recommendations.add("تکرار آزمایش مجدد آب طی ۳ تا ۶ ماه آینده جهت بررسی ثبات شاخص‌ها.")
        }
        if (recommendations.isEmpty()) {
            recommendations.add("کیفیت آب مصرفی منزل شما در وضعیت ایده‌آل است؛ به همین روال ادامه دهید و در صورت امکان هر ۶ ماه یک‌بار پایش مجدد انجام دهید.")
        }

        return EvaluationResult(
            score = finalScore,
            status = status,
            statusColorStr = statusColorStr,
            interpretations = interpretations.take(5), // Limit to top 5 main point summaries
            recommendations = recommendations.take(4) // Limit recommendations
        )
    }

    private fun evaluatePh(v: Double): Int = when {
        v in 6.8..7.8 -> 100
        v in 6.5..8.5 -> 80
        v in 6.0..9.0 -> 50
        else -> 20
    }

    private fun evaluateTds(v: Double): Int = when {
        v in 50.0..150.0 -> 100
        v in 150.0..300.0 -> 85
        v in 300.0..500.0 -> 65
        v < 50.0 -> 60
        v in 500.0..1000.0 -> 40
        else -> 10
    }

    private fun evaluateHardness(v: Double): Int = when {
        v in 100.0..180.0 -> 100
        v in 180.0..300.0 -> 80
        v < 100.0 -> 70
        v in 300.0..500.0 -> 50
        else -> 20
    }

    private fun evaluateNitrate(v: Double): Int = when {
        v < 10.0 -> 100
        v < 30.0 -> 85
        v < 50.0 -> 60
        else -> 5 // High nitrate drops score heavily
    }

    private fun evaluateFluoride(v: Double): Int = when {
        v in 0.7..1.2 -> 100
        v in 0.5..1.5 -> 80
        v < 0.5 -> 60
        else -> 30
    }

    private fun evaluateChlorine(v: Double): Int = when {
        v in 0.2..0.8 -> 100
        v in 0.1..1.0 -> 80
        else -> 40
    }

    private fun evaluateIron(v: Double): Int = when {
        v < 0.1 -> 100
        v < 0.3 -> 85
        else -> 35
    }
}
