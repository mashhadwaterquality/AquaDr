package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.FilterEntity
import com.example.data.entity.MaintenanceRecordEntity
import com.example.ui.components.RTLTopBar
import com.example.ui.components.SimpleM3Card
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import com.example.viewmodel.WaterViewModel
import java.util.*

@Composable
fun PurifierScreen(
    viewModel: WaterViewModel,
    onBackClick: () -> Unit
) {
    val purifier by viewModel.activePurifier.collectAsState()
    val filters by viewModel.activeFilters.collectAsState()
    val maintenanceRecords by viewModel.allMaintenanceRecords.collectAsState()

    var showEditPurifierDialog by remember { mutableStateOf(false) }
    var purifierName by remember { mutableStateOf("") }
    var purifierBrand by remember { mutableStateOf("") }

    // Sync input fields when active purifier loads
    LaunchedEffect(purifier) {
        purifier?.let {
            purifierName = it.name
            purifierBrand = it.brand
        }
    }

    Scaffold(
        topBar = {
            RTLTopBar(
                title = "مدیریت دستگاه تصفیه آب",
                subtitle = "کنترل زمانبندی تعویض فیلترها و پیشینه سرویس",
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
            // 1. Machine registration Overview
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SimpleM3Card(
                    modifier = Modifier.testTag("purifier_info_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Kitchen,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "تصفیه آب فعال شما",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            IconButton(
                                onClick = { showEditPurifierDialog = true },
                                modifier = Modifier.testTag("btn_edit_purifier")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "ویرایش دستگاه",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = purifier?.name ?: "در حال بارگزاری...",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "برند فعال: ${purifier?.brand ?: "-"}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )

                        purifier?.installDate?.let { dateMs ->
                            val sFmt = JalaliCalendar.format(dateMs, includeTime = false)
                            Text(
                                text = "تاریخ نصب کل دستگاه: $sFmt",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // 2. Head section of Filter stages
            item {
                Text(
                    text = "وضعیت طول‌عمر فیلترها",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "به محض خرید و فیزیکی عوض کردن فیلتر تصفیه آب، کلید «تعویض شد» را لمس کنید تا مهلت زمانی آن ریست شود:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 3. Dynamic Filter Stage Progress Bars
            if (filters.isEmpty()) {
                item {
                    Text(
                        text = "فیلتری برای ردیابی یافت نشد.",
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                items(filters, key = { it.id }) { filter ->
                    // Calculate remaining life percentage
                    val now = System.currentTimeMillis()
                    val expectedLifeMs = filter.expectedLifetimeMonths * 30L * 24 * 3600 * 1000L
                    val ageMs = now - filter.installDate
                    val remainingMs = expectedLifeMs - ageMs
                    val remainingPct = (remainingMs.toDouble() / expectedLifeMs * 100.0).coerceIn(0.0, 100.0)
                    val remainingDays = (remainingMs / (24 * 3600 * 1000L)).coerceAtLeast(0L)

                    val statusLabel = when {
                        remainingPct <= 0.0 -> "تعویض فوری (Replace Now)"
                        remainingPct < 25.0 -> "نزدیک انقضا (Near Expiry)"
                        else -> "سالم و فعال (Good)"
                    }

                    val statusColor = when {
                        remainingPct <= 0.0 -> Color(0xFFEF4444) // Red
                        remainingPct < 25.0 -> Color(0xFFF59E0B) // Amber
                        else -> Color(0xFF10B981) // Green
                    }

                    val installDateFormatted = JalaliCalendar.format(filter.installDate, includeTime = false)

                    SimpleM3Card(
                        modifier = Modifier.testTag("filter_card_${filter.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = filter.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "طول عمر فرضی: ${filter.expectedLifetimeMonths} ماه | نصب: $installDateFormatted",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    color = statusColor.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = statusLabel,
                                        color = statusColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Progress Indicator
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                LinearProgressIndicator(
                                    progress = { (remainingPct / 100.0).toFloat() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .testTag("filter_progress_${filter.id}"),
                                    color = statusColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "${remainingPct.toInt()}%",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = statusColor
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (remainingPct <= 0) "عمر فیلتر به پایان رسیده است!" else "تقریباً $remainingDays روز تا زمان تعویض فیلتر",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (remainingPct <= 0) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Button(
                                    onClick = { viewModel.replaceFilter(filter) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                    modifier = Modifier
                                        .height(32.dp)
                                        .testTag("btn_reset_filter_${filter.id}")
                                ) {
                                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تعویض شد", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // 4. Section Maintenance Log Title
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "تاریخچه‌ی تعویض فیلتر و سرویس در منزل",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "سابقه‌ی تمام دفعاتی که کلید تعویض شد را لمس کرده‌اید برای پایش‌های فنی در آینده ذخیره شده است:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (maintenanceRecords.isEmpty()) {
                item {
                    Text(
                        text = "هیچ گزارش سرویسی ثبت نشده است.",
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                }
            } else {
                items(maintenanceRecords) { record ->
                    val recordDate = JalaliCalendar.format(record.maintenanceDate, includeTime = true)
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AssignmentTurnedIn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = record.filterName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "اقدام: ${record.actionType}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = recordDate,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Modal Dialog to edit active purifier details
    if (showEditPurifierDialog) {
        AlertDialog(
            onDismissRequest = { showEditPurifierDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        if (purifierName.isNotBlank() && purifierBrand.isNotBlank()) {
                            viewModel.registerNewPurifier(purifierName, purifierBrand, System.currentTimeMillis())
                            showEditPurifierDialog = false
                        }
                    },
                    modifier = Modifier.testTag("dialog_confirm_edit")
                ) {
                    Text("ثبت و بازنشانی فیلترها")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditPurifierDialog = false }) {
                    Text("انصراف")
                }
            },
            title = {
                Text(
                    text = "ثبت دستگاه تصفیه آب خانگی شما",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "با پر کردن اطلاعات زیر، پکیج فیلتراسیون ۵ مرحله‌ای اسمز معکوس (RO) برای شما فعال و زمان‌بندی خواهد شد:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Right
                    )

                    OutlinedTextField(
                        value = purifierName,
                        onValueChange = { purifierName = it },
                        label = { Text("نام دستگاه تصفیه آب") },
                        placeholder = { Text("مثلاً: تصفیه آب آشپزخانه منزل") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_input_name"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = purifierBrand,
                        onValueChange = { purifierBrand = it },
                        label = { Text("نام برند یا کارخانه") },
                        placeholder = { Text("مثلاً: Aqua Classic") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_input_brand"),
                        singleLine = true
                    )
                }
            }
        )
    }
}
