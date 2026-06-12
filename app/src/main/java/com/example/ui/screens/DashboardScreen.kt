package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.FilterEntity
import com.example.ui.components.BannerCard
import com.example.ui.components.SimpleM3Card
import com.example.viewmodel.WaterViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: WaterViewModel,
    onNavigateToAnalysis: () -> Unit,
    onNavigateToPurifier: () -> Unit,
    onNavigateToROCalc: () -> Unit,
    onNavigateToKnowledge: () -> Unit
) {
    val analyses by viewModel.allAnalyses.collectAsState()
    val purifier by viewModel.activePurifier.collectAsState()
    val filters by viewModel.activeFilters.collectAsState()

    val latestAnalysis = analyses.firstOrNull()
    val score = latestAnalysis?.score ?: 100
    val status = latestAnalysis?.status ?: "سالم (تستی نشده)"
    val lastDateStr = latestAnalysis?.timestamp?.let {
        SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(it))
    } ?: "بدون پیشینه"

    // Dynamic Filter condition logic
    val now = System.currentTimeMillis()
    var badFiltersCount = 0
    var warnFiltersCount = 0
    filters.forEach { filter ->
        val installTime = filter.installDate
        val expectedLifeMs = filter.expectedLifetimeMonths * 30L * 24 * 3600 * 1000L
        val ageMs = now - installTime
        val remainingPct = ((expectedLifeMs - ageMs).toDouble() / expectedLifeMs * 100.0).coerceIn(0.0, 100.0)
        if (remainingPct <= 0.0) {
            badFiltersCount++
        } else if (remainingPct < 25.0) {
            warnFiltersCount++
        }
    }

    val filterAlertText = when {
        badFiltersCount > 0 -> "⚠️ منقضی‌شده: $badFiltersCount فیلتر نیاز به تعویض فوری دارد!"
        warnFiltersCount > 0 -> "⏳ آلارم: غشا یا فیلتر به تاریخ انقضا نزدیک است."
        filters.isEmpty() -> "دستگاهی ثبت نشده است."
        else -> "✅ خوب: تمامی پنج فیلتر تصفیه در وضعیت مطلوب قرار دارند."
    }

    val filterAlertColor = when {
        badFiltersCount > 0 -> Color(0xFFEF4444)
        warnFiltersCount > 0 -> Color(0xFFF59E0B)
        else -> Color(0xFF10B981)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Top Brand (Sleek Interface Style)
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Brand Logo Container
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.tertiary, // Light Accent tint
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary, // Sleek Deep Blue
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        
                        Column {
                            Text(
                                text = "دکتر آب",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "مشاور سلامت آب خانواده".uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    // User Profile Button
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "پروفایل کاربری",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 1. Water Health Dashboard Overview Card
            item {
                if (latestAnalysis != null) {
                    BannerCard(
                        title = "نتایج پایش کیفیت آب",
                        subtitle = "تاریخ آخرین تحلیل: $lastDateStr",
                        score = score,
                        status = status,
                        onClick = onNavigateToAnalysis
                    )
                } else {
                    // Empty analytical state banner
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        onClick = onNavigateToAnalysis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("empty_analysis_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "کیفیت آب خانه شما چقدر است؟",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "تاکنون هیچ آزمایشی وارد نشده است. پارامترهای آزمایش آب منزل خود را ثبت کنید تا کیفیت را برایتان تحلیل و امتیازدهی کنیم.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                textAlign = TextAlign.Right
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onNavigateToAnalysis,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("اولین تحلیل آزمایش آب", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // 2. Water Purifier Card
            item {
                SimpleM3Card(
                    onClick = onNavigateToPurifier,
                    modifier = Modifier.testTag("purifier_status_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.SettingsSuggest,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "وضعیت دستگاه تصفیه آب",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = purifier?.name ?: "در حال اتصال به حافظه...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "برند فعال: " + (purifier?.brand ?: "-"),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = filterAlertColor.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(color = filterAlertColor, shape = RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = filterAlertText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = filterAlertColor
                            )
                        }
                    }
                }
            }

            // 3. Quick Actions Header
            item {
                Text(
                    text = "دسترسی‌های سریع",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // 4. Grid of Quick Actions (Sleek Theme customized grid)
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QuickActionItem(
                            title = "تحلیل آزمایش آب",
                            subtitle = "ثبت شاخص‌های شیمیایی آب شرب",
                            icon = Icons.Default.Science,
                            containerColor = Color(0xFFE8F1FF), // Sleek accent container
                            iconTint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_navigate_analysis"),
                            onClick = onNavigateToAnalysis
                        )

                        QuickActionItem(
                            title = "سلامت فیلترها",
                            subtitle = "زمانبندی و تعویض مرحله‌ای فیلترها",
                            icon = Icons.Default.FilterList,
                            containerColor = Color(0xFFF2F4F7), // Sleek neutral container
                            iconTint = Color(0xFF44474E),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_navigate_purifier"),
                            onClick = onNavigateToPurifier
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QuickActionItem(
                            title = "راندمان رانش RO",
                            subtitle = "بررسی درصد نمک‌زدایی فیلتر ممبران",
                            icon = Icons.Default.Percent,
                            containerColor = Color(0xFFF2F4F7), // Sleek neutral container
                            iconTint = Color(0xFF44474E),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_navigate_ro_calc"),
                            onClick = onNavigateToROCalc
                        )

                        QuickActionItem(
                            title = "دانشنامه دکتر آب",
                            subtitle = "مفاهیم علمی آب، نیترات و کلر به زبان ساده",
                            icon = Icons.Default.LibraryBooks,
                            containerColor = Color(0xFFF2F4F7), // Sleek neutral container
                            iconTint = Color(0xFF44474E),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_navigate_knowledge"),
                            onClick = onNavigateToKnowledge
                        )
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
fun QuickActionItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp), // Sleek Theme uses high rounded corners 24.dp
        colors = CardDefaults.cardColors(containerColor = containerColor, contentColor = contentColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
        modifier = modifier
            .height(130.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White, shape = RoundedCornerShape(20.dp)) // White round container from Sleek HTML
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = contentColor.copy(alpha = 0.7f),
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
