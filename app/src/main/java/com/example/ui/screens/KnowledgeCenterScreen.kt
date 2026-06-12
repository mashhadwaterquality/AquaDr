package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import com.example.data.model.KnowledgeArticle
import com.example.data.model.KnowledgeData
import com.example.ui.components.RTLTopBar
import com.example.ui.components.SimpleM3Card
import com.example.viewmodel.WaterViewModel

@Composable
fun KnowledgeCenterScreen(
    viewModel: WaterViewModel,
    onBackClick: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val favorites by viewModel.favoriteArticles.collectAsState()

    var expandedArticleId by remember { mutableStateOf<String?>(null) }

    // Map categories in Persian
    val categories = listOf("همه", "مفاهیم پایه", "سلامت خانواده", "تجهیزات تصفیه", "⭐️ نشان شده‌ها")

    // Filtered articles based on search & category
    val filteredArticles = remember(searchQuery, selectedCategory, favorites) {
        KnowledgeData.articles.filter { article ->
            val matchesSearch = article.title.contains(searchQuery, ignoreCase = true) ||
                    article.summary.contains(searchQuery, ignoreCase = true) ||
                    article.content.contains(searchQuery, ignoreCase = true)

            val matchesCategory = when (selectedCategory) {
                "همه" -> true
                "⭐️ نشان شده‌ها" -> favorites.any { it.articleId == article.id }
                else -> article.category == selectedCategory
            }

            matchesSearch && matchesCategory
        }
    }

    Scaffold(
        topBar = {
            RTLTopBar(
                title = "دانشنامه‌ی سلامت آب",
                subtitle = "دانستنی‌های پایه‌ای کانی‌ها و استانداردهای بهداشت آب",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Search Input Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = { Text("مثلاً: نیترات چیست؟ ...", fontSize = 13.sp) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "پاک کردن")
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_articles_input")
                )
            }

            // Category Filter pills row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.updateSelectedCategory(category) },
                        label = { Text(category, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("category_pill_$category")
                    )
                }
            }

            // List of articles
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(modifier = Modifier.height(6.dp)) }

                if (filteredArticles.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "مقاله‌ای مطابق با جست‌وجوی شما یافت نشد.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filteredArticles, key = { it.id }) { article ->
                        val isFav = favorites.any { it.articleId == article.id }
                        val isExpanded = expandedArticleId == article.id

                        val leadingIcon = when (article.iconName) {
                            "grain" -> Icons.Default.Grain
                            "science" -> Icons.Default.Science
                            "warning" -> Icons.Default.Warning
                            "medical_services" -> Icons.Default.MedicalServices
                            "water_drop" -> Icons.Default.WaterDrop
                            "settings_suggest" -> Icons.Default.SettingsSuggest
                            else -> Icons.Default.Schedule
                        }

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            tonalElevation = 1.dp,
                            border = if (isExpanded) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedArticleId = if (isExpanded) null else article.id }
                                .testTag("article_item_${article.id}")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Illustration placeholder icon
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                    ) {
                                        Icon(
                                            imageVector = leadingIcon,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = article.title,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${article.category} | مطالعه: ${article.readingTime}",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
                                        )
                                    }

                                    IconButton(
                                        onClick = { viewModel.toggleFavoriteArticle(article.id) },
                                        modifier = Modifier.testTag("btn_favorite_article_${article.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                            contentDescription = "نشان کردن مقاله",
                                            tint = if (isFav) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = article.summary,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )

                                AnimatedVisibility(
                                    visible = isExpanded,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column(modifier = Modifier.padding(top = 16.dp)) {
                                        HorizontalDivider()
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = article.content,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                                            lineHeight = 22.sp,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}
