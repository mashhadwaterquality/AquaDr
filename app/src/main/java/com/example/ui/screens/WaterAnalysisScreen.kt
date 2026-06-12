package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.data.entity.WaterAnalysisEntity
import com.example.ui.components.MetricBadge
import com.example.ui.components.RTLTopBar
import com.example.ui.components.SimpleM3Card
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import com.example.viewmodel.WaterViewModel
import java.util.*

@Composable
fun WaterAnalysisScreen(
    viewModel: WaterViewModel,
    onBackClick: () -> Unit
) {
    val analyses by viewModel.allAnalyses.collectAsState()

    // Form inputs state
    var phStr by remember { mutableStateOf("7.2") }
    var tdsStr by remember { mutableStateOf("120") }
    var hardnessStr by remember { mutableStateOf("150") }
    var nitrateStr by remember { mutableStateOf("15") }
    var fluorideStr by remember { mutableStateOf("0.8") }
    var chlorineStr by remember { mutableStateOf("0.4") }
    var ironStr by remember { mutableStateOf("0.1") }

    var expandedAnalysisId by remember { mutableStateOf<Long?>(null) }
    var showSuccessToast by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            RTLTopBar(
                title = "تحلیل آزمایش آب منزل",
                subtitle = "محاسبه امتیاز سلامت و آنالیز شیمیایی املاح",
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
            // Section 1: Data Entry Form header
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "ثبت ارقام آزمایشگاهی",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "مقادیر قید شده در برگه آزمایش آب منزل خود را به‌طور تقریبی وارد کنید تا میزان سلامت آن را بسنجیم:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Data input field nodes
            item {
                SimpleM3Card {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ParameterInputField(
                            label = "میزان اسیدیته (pH)",
                            hint = "محدوده بهینه: ۶.۵ تا ۸.۵",
                            value = phStr,
                            onValueChange = { phStr = it },
                            testTag = "input_ph"
                        )

                        ParameterInputField(
                            label = "کل املاح محلول (TDS)",
                            hint = "حد بهینه: ۵۰ تا ۱۵۰ میلی‌گرم بر لیتر",
                            value = tdsStr,
                            onValueChange = { tdsStr = it },
                            testTag = "input_tds"
                        )

                        ParameterInputField(
                            label = "سختی کل (Total Hardness)",
                            hint = "غلظت کلسیم و منیزیم - نرمال: ۱۰۰ تا ۲۰۰",
                            value = hardnessStr,
                            onValueChange = { hardnessStr = it },
                            testTag = "input_hardness"
                        )

                        ParameterInputField(
                            label = "نیترات (Nitrate)",
                            hint = "مهم‌ترین عامل سلامت! حد مجاز: زیر ۵۰ میلی‌گرم",
                            value = nitrateStr,
                            onValueChange = { nitrateStr = it },
                            testTag = "input_nitrate"
                        )

                        ParameterInputField(
                            label = "فلوراید (Fluoride)",
                            hint = "سلامت بهداشت دهان - حد مجاز: زیر ۱.۵ میلی‌گرم",
                            value = fluorideStr,
                            onValueChange = { fluorideStr = it },
                            testTag = "input_fluoride"
                        )

                        ParameterInputField(
                            label = "کلر باقی‌مانده (Residual Chlorine)",
                            hint = "حد بهینه ضدعفونی: ۰.۲ تا ۰.۸ میلی‌گرم",
                            value = chlorineStr,
                            onValueChange = { chlorineStr = it },
                            testTag = "input_chlorine"
                        )

                        ParameterInputField(
                            label = "آهن موجود (Iron)",
                            hint = "محدوده استاندارد: کمتر از ۰.۳ میلی‌گرم",
                            value = ironStr,
                            onValueChange = { ironStr = it },
                            testTag = "input_iron"
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                val ph = phStr.toDoubleOrNull() ?: 7.2
                                val tds = tdsStr.toDoubleOrNull() ?: 120.0
                                val hardness = hardnessStr.toDoubleOrNull() ?: 150.0
                                val nitrate = nitrateStr.toDoubleOrNull() ?: 15.0
                                val fluoride = fluorideStr.toDoubleOrNull() ?: 0.8
                                val chlorine = chlorineStr.toDoubleOrNull() ?: 0.4
                                val iron = ironStr.toDoubleOrNull() ?: 0.1

                                viewModel.saveWaterAnalysis(ph, tds, hardness, nitrate, fluoride, chlorine, iron)
                                showSuccessToast = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_save_analysis"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "تحلیل آزمایش و ذخیره نتایج",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Notice Banner dynamically showing save result
            if (showSuccessToast) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "آزمایش با موفقیت تحلیل و ثبت شد!",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            IconButton(onClick = { showSuccessToast = false }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "بستن", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Section 2: Historic Analysis title
            item {
                Text(
                    text = "سابقه‌ی تحلیل‌های آب",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "برای نمایش جزئیات، تفاسیر ساده فدراسیون سلامت مربوط به هر آزمایش، روی ردیف کلیک کنید:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (analyses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "پیشینه‌ای یافت نشد.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(analyses, key = { it.id }) { item ->
                    val dateFormatted = JalaliCalendar.format(item.timestamp, includeTime = true)
                    val isExpanded = expandedAnalysisId == item.id

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        tonalElevation = 1.dp,
                        border = if (isExpanded) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedAnalysisId = if (isExpanded) null else item.id
                            }
                            .testTag("analysis_history_item_${item.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = dateFormatted,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "شاخص TDS: ${item.tds} | نیترات: ${item.nitrate}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MetricBadge(status = item.status)
                                    
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(18.dp)
                                            )
                                    ) {
                                        Text(
                                            text = item.score.toString(),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier.padding(top = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HorizontalDivider()

                                    Text(
                                        text = "تحلیل پارامترها به زبان ساده:",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Text(
                                        text = item.interpretation,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 18.sp
                                    )

                                    // Raw figures log summary inside details to keep families fully informed
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "جزییات شیمیایی کالیبره شده:",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(text = "pH: ${item.ph}", fontSize = 11.sp)
                                                Text(text = "سختی کل: ${item.hardness} mg/L", fontSize = 11.sp)
                                                Text(text = "آهن: ${item.iron} mg/L", fontSize = 11.sp)
                                            }
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(text = "فلوراید: ${item.fluoride} mg/L", fontSize = 11.sp)
                                                Text(text = "کلر باقیمانده: ${item.chlorine} mg/L", fontSize = 11.sp)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    OutlinedButton(
                                        onClick = { viewModel.deleteAnalysis(item) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .align(Alignment.End)
                                            .testTag("btn_delete_analysis_${item.id}")
                                    ) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("حذف این گزارش", fontSize = 11.sp)
                                    }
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

@Composable
fun ParameterInputField(
    label: String,
    hint: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String
) {
    Column {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = hint,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier.padding(bottom = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Right),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            shape = RoundedCornerShape(10.dp)
        )
    }
}
