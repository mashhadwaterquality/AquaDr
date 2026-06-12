package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ROCalculationEntity
import com.example.ui.components.MetricBadge
import com.example.ui.components.RTLTopBar
import com.example.ui.components.SimpleM3Card
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import com.example.viewmodel.WaterViewModel
import java.util.*

@Composable
fun ROCalculatorScreen(
    viewModel: WaterViewModel,
    onBackClick: () -> Unit
) {
    val calculations by viewModel.allRoCalculations.collectAsState()

    var feedTdsStr by remember { mutableStateOf("350") }
    var productTdsStr by remember { mutableStateOf("25") }

    var latestCalculationResult by remember { mutableStateOf<ROCalculationEntity?>(null) }
    var hasError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            RTLTopBar(
                title = "محاسبه‌ی راندمان ممبران (RO)",
                subtitle = "سنجش قدرت تصفیه و حذف نمک‌های کانی فیلتر مرحله چهارم",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Description and Info
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "سنجش سلامت ممبران در خانه",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "با استفاده از یک قلم ارزان یا دماسنج پرتابل TDS‌متر، میزان سختی آب لوله‌کشی (قبل تصفیه) و آب خروجی شیر فیلتردار (بعد تصفیه) را اندازه گرفته و وارد کنید تا قدرت فیلتراسیون دستگاه مشخص شود:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 2. Interactive Calculator inputs
            item {
                SimpleM3Card {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "سختی آب لوله‌کشی ورودی شهری (Feed TDS)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "سختی پیش از ورود به دستگاه تصفیه آب (مثلاً ۳۰۰ تا ۵۰۰)",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            OutlinedTextField(
                                value = feedTdsStr,
                                onValueChange = { feedTdsStr = it },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Right),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_feed_tds"),
                                suffix = { Text("mg/L", fontSize = 10.sp) },
                                shape = RoundedCornerShape(10.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "سختی آب آشامیدنی نهایی خروجی (Product TDS)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "سختی آب خارج شده از شیر آب باریک فلزی (نرمال: زیر ۵۰)",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            OutlinedTextField(
                                value = productTdsStr,
                                onValueChange = { productTdsStr = it },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Right),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_product_tds"),
                                suffix = { Text("mg/L", fontSize = 10.sp) },
                                shape = RoundedCornerShape(10.dp)
                            )
                        }

                        if (hasError) {
                            Text(
                                text = "لطفا ارقام ورودی را درست وارد کنید. مقدار سختی تصفیه نشده باید بیشتر از آب تصفیه شده باشد!",
                                color = Color(0xFFEF4444),
                                fontSize = 11.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Button(
                            onClick = {
                                val feed = feedTdsStr.toDoubleOrNull() ?: 0.0
                                val prod = productTdsStr.toDoubleOrNull() ?: 0.0

                                if (feed > 0 && feed >= prod) {
                                    hasError = false
                                    val rejection = ((feed - prod) / feed) * 100.0
                                    val cond = when {
                                        rejection >= 95.0 -> "عالی"
                                        rejection >= 90.0 -> "خوب"
                                        rejection >= 80.0 -> "متوسط"
                                        else -> "ضعیف"
                                    }
                                    viewModel.calculateAndSaveRO(feed, prod)
                                    latestCalculationResult = ROCalculationEntity(
                                        feedTds = feed,
                                        productTds = prod,
                                        rejectionPercentage = rejection,
                                        condition = cond,
                                        timestamp = System.currentTimeMillis()
                                    )
                                } else {
                                    hasError = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_calculate_ro"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("محاسبه‌ی سلامت و نمک‌زدایی", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 3. Dynamic Interactive Results Indicator Card
            item {
                val calc = latestCalculationResult ?: calculations.firstOrNull()
                if (calc != null) {
                    val rejectionPctInt = calc.rejectionPercentage.toInt()
                    val plainExplanation = when (calc.condition) {
                        "عالی" -> "کارتریج ممبران شما در عالی‌ترین سطح عملکرد فیزیکی قرار دارد و سختی کل را به بهترین شکل ممکن تعدیل کرده است."
                        "خوب" -> "عملکرد تصفیه طبیعی و سالم است. ممبران شما کماکان کیفیت آب کلاسی برای شرب خانواده پدید می‌آورد."
                        "متوسط" -> "غشا ممبران تا حدودی کارایی خود را از دست داده است؛ هنوز قابل استفاده است ولی روند کاهشی را زیر نظر داشته باشید."
                        else -> "هشدار: راندمان نمک‌زدایی غشا به شدت سقوط کرده است! بدین ترتیب ممبران سوراخ یا مستهلک شده و نیترات و سختی را فیلتر نمی‌کند. تعویض فوری نمایید."
                    }

                    SimpleM3Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.testTag("calc_result_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "آخرین نتیجه ارزیابی راندمان:",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.82f)
                                    )
                                    Text(
                                        text = "راندمان فیلتراسیون ممبران",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }

                                MetricBadge(status = calc.condition)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "$rejectionPctInt%",
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "حذف مواد و سختی‌های کل",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "معنی این گزارش به زبان ساده:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = plainExplanation,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // 4. Calculations log title
            item {
                Text(
                    text = "تاریخچه‌ی ارزیابی‌های راندمان",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (calculations.isEmpty()) {
                item {
                    Text(
                        text = "هیچ گزارش و ارزیابی ممبرانی ذخیره نشده است.",
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                }
            } else {
                items(calculations, key = { it.id }) { item ->
                    val dateFormatted = JalaliCalendar.format(item.timestamp, includeTime = true)

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = dateFormatted,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "ورودی: ${item.feedTds.toInt()} PPM | خروجی: ${item.productTds.toInt()} PPM".toPersianDigits(),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "${item.rejectionPercentage.toInt()}٪ حذف".toPersianDigits(),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                MetricBadge(status = item.condition)

                                IconButton(
                                    onClick = { viewModel.deleteCalculation(item) },
                                    modifier = Modifier.testTag("btn_delete_calc_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "حذف ارزیابی",
                                        tint = Color(0xFFEF4444).copy(alpha = 0.8f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
