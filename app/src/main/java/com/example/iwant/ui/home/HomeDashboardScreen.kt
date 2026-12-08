package com.example.iwant.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iwant.SearchLogo
import com.example.iwant.ui.components.rememberMultimodalSearchController
import com.example.iwant.ui.localization.AppStrings
import com.example.iwant.ui.localization.LocalizedUiStrings
import com.example.iwant.ui.theme.DarkGrey
import com.example.iwant.ui.theme.Gold
import com.example.iwant.ui.theme.IWANTTheme
import com.example.iwant.ui.theme.White

data class CategoryItem(val id: String, val title: String)
data class OptionCardItem(val title: String, val category: String, val rating: String, val price: String)

@Composable
fun HomeDashboardScreen(
    modifier: Modifier = Modifier,
    onSearchSubmitted: (String) -> Unit = {},
    onOptionClick: () -> Unit = {},
    strings: LocalizedUiStrings = AppStrings.forCode("en"),
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedLocation by remember { mutableStateOf("Bengaluru, KA") }

    var showAiPreview by remember { mutableStateOf(false) }
    var aiPreviewQuery by remember { mutableStateOf("") }

    val multimodal = rememberMultimodalSearchController(
        onVoiceResult = { spoken ->
            searchQuery = spoken
            aiPreviewQuery = spoken
            showAiPreview = true
        },
        onCameraCaptured = {
            val visualQuery = searchQuery.trim().ifEmpty { "Bengaluru top product match" }
            searchQuery = visualQuery
            aiPreviewQuery = visualQuery
            showAiPreview = true
        },
    )

    val aiPreviewSuggestions = remember(aiPreviewQuery) {
        val q = aiPreviewQuery.trim().lowercase()
        when {
            q.contains("bike") || q.contains("scooter") -> listOf(
                "Honda SP 125 • ₹1,04,500 (or ₹499/day)",
                "Yamaha FZ-S V4 • ₹1,52,800 (or ₹699/day)",
                "Bajaj Platina 110 • ₹86,200 (High mileage commuter)",
            )
            q.contains("rent") || q.contains("house") || q.contains("bhk") -> listOf(
                "2 BHK Semi-Furnished • HSR Layout • ₹28,000/mo",
                "1 BHK Studio • Yelahanka • ₹14,500/mo",
                "3 BHK Gated Society • Whitefield • ₹42,000/mo",
            )
            q.contains("laptop") || q.contains("headphone") || q.contains("audio") -> listOf(
                "Apple MacBook Air M3 (16GB) • ₹1,09,900 (or ₹2,499/mo)",
                "Sony WH-1000XM5 • ₹26,990 (or ₹350/day)",
                "Bose QC Ultra • ₹31,900 (or ₹399/day)",
            )
            else -> listOf(
                "Honda SP 125 • ₹1,04,500 • Top Bengaluru Commuter",
                "2 BHK Flat HSR Layout • ₹28,000/mo • Verified Owner",
                "Sony WH-1000XM5 • ₹26,990 • Best Value Audio",
            )
        }
    }

    val categories = remember(strings) {
        listOf(
            CategoryItem("1", strings.chipAllOptions),
            CategoryItem("2", strings.chipAiDeals),
            CategoryItem("3", strings.chipTrending),
            CategoryItem("4", strings.catLaptops),
            CategoryItem("5", strings.catHomeServices),
            CategoryItem("6", strings.catTravel),
        )
    }
    var selectedCategory by remember { mutableStateOf("1") }

    val popularSearches = remember {
        listOf("Yamaha FZ-S V4", "2BHK Rent HSR Layout", "iPhone 15 Pro", "Electric Scooters")
    }

    val promotionalOffers = remember(strings) {
        listOf(strings.promoElectronicsDiscount, strings.promoZeroDownBike, "Flat ₹5,000 Travel Cashback")
    }

    val recentlyViewed = remember {
        listOf("Honda SP 125", "Noise Cancelling Headphones", "Kyoto Travel Package")
    }

    val mockOptions = remember {
        listOf(
            OptionCardItem("Yamaha FZ-S V4", "Motorcycles", "4.9 ★", "₹1,29,500"),
            OptionCardItem("Premium Noise-Cancelling Headphones", "Electronics", "4.8 ★", "₹24,999"),
            OptionCardItem("AI-Curated Travel Package to Kyoto", "Travel", "4.8 ★", "₹1,20,000"),
            OptionCardItem("On-Demand Concierge Service", "Services", "4.7 ★", "₹8,000/mo"),
        )
    }

    val scrollState = rememberScrollState()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Header with Logo and Location Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = strings.appName,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold,
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text = strings.exploreSubTagline,
                        fontSize = 11.sp,
                        color = White.copy(alpha = 0.6f),
                    )
                }

                TextButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = Gold,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = selectedLocation,
                        color = White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown",
                        tint = White,
                    )
                }
            }

            // Universal AI Search Box
            AiSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onSearchSubmitted = { onSearchSubmitted(searchQuery) },
                onMicClick = multimodal.launchMic,
                onCameraClick = multimodal.launchCamera,
                onAiChipClick = {
                    aiPreviewQuery = searchQuery.trim().ifEmpty { "Bengaluru top picks" }
                    showAiPreview = !showAiPreview
                },
                placeholderText = strings.exploreSearchPlaceholder,
            )

            if (showAiPreview) {
                AiRecommendationPreviewCard(
                    query = aiPreviewQuery,
                    suggestions = aiPreviewSuggestions,
                    onSelectSuggestion = { titleQuery -> onSearchSubmitted(titleQuery) },
                    onViewAllResults = { onSearchSubmitted(aiPreviewQuery) },
                    onDismiss = { showAiPreview = false },
                    strings = strings,
                )
            }

            // Explore Categories Grid (2-Column Black & Gold Cards)
            HomeExploreCategoriesGrid(
                onCategoryClick = { category ->
                    onSearchSubmitted(category.titleEn)
                }
            )

            // Category Shortcuts
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(categories) { category ->
                    val isSelected = category.id == selectedCategory
                    Surface(
                        onClick = { selectedCategory = category.id },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) Gold else DarkGrey,
                        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.3f)),
                    ) {
                        Text(
                            text = category.title,
                            color = if (isSelected) Color.Black else White,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            // Popular Searches
            SectionHeader(strings.sectionPopularSearches)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(popularSearches) { search ->
                    SuggestionChip(
                        onClick = { onSearchSubmitted(search) },
                        label = { Text(search, color = White, fontSize = 12.sp) },
                        colors = SuggestionChipDefaults.suggestionChipColors(containerColor = DarkGrey),
                        border = SuggestionChipDefaults.suggestionChipBorder(
                            enabled = true,
                            borderColor = Gold.copy(alpha = 0.3f),
                        ),
                    )
                }
            }

            // Promotional Offers
            SectionHeader(strings.sectionPromotionalOffers)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(promotionalOffers) { promo ->
                    Card(
                        modifier = Modifier
                            .width(260.dp)
                            .height(100.dp),
                        colors = CardDefaults.cardColors(containerColor = Gold),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = promo,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            )
                        }
                    }
                }
            }

            // Recommended For You Section
            SectionHeader(strings.sectionRecommendedForYou)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                mockOptions.forEach { option ->
                    OptionCard(
                        option = option,
                        onClick = { onSearchSubmitted(option.title) },
                    )
                }
            }

            // Recently Viewed Items
            SectionHeader("Recently Viewed")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(recentlyViewed) { item ->
                    Card(
                        modifier = Modifier
                            .width(160.dp)
                            .height(90.dp)
                            .clickable { onSearchSubmitted(item) },
                        colors = CardDefaults.cardColors(containerColor = DarkGrey),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, White.copy(alpha = 0.1f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            contentAlignment = Alignment.BottomStart,
                        ) {
                            Text(
                                text = item,
                                color = White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AiRecommendationPreviewCard(
    query: String,
    suggestions: List<String>,
    onSelectSuggestion: (String) -> Unit,
    onViewAllResults: () -> Unit,
    onDismiss: () -> Unit,
    strings: LocalizedUiStrings,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF1A1A1A),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${strings.aiAssistantTitle} • $query",
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                )
                TextButton(onClick = onDismiss, contentPadding = PaddingValues(0.dp)) {
                    Text("✕", color = Color.LightGray)
                }
            }
            suggestions.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF252525),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSuggestion(item.substringBefore("•").trim()) },
                ) {
                    Text(
                        text = item,
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }
            Button(
                onClick = onViewAllResults,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = Color.Black,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(strings.searchNow, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AiSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSearchSubmitted: () -> Unit = {},
    onMicClick: () -> Unit = {},
    onCameraClick: () -> Unit = {},
    onAiChipClick: () -> Unit = {},
    placeholderText: String = "Ask AI what you want...",
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholderText,
                color = White.copy(alpha = 0.4f),
                fontSize = 14.sp,
            )
        },
        leadingIcon = {
            SearchLogo(
                color = Gold,
                modifier = Modifier.size(24.dp),
            )
        },
        trailingIcon = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 4.dp),
            ) {
                IconButton(onClick = onMicClick) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Voice Search",
                        tint = Gold,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(onClick = onCameraClick) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Image Search",
                        tint = Gold,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Gold.copy(alpha = 0.2f))
                        .clickable { onAiChipClick() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "✦ AI",
                        color = Gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchSubmitted() }),
        textStyle = TextStyle(color = White, fontSize = 14.sp),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = DarkGrey,
            unfocusedContainerColor = DarkGrey,
            focusedBorderColor = Gold,
            unfocusedBorderColor = Gold.copy(alpha = 0.5f),
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        color = White,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier,
    )
}

@Composable
fun OptionCard(
    option: OptionCardItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkGrey),
        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.2f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = option.category.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gold,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = option.rating,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Gold,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = option.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = White,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = option.price,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Gold,
                ) {
                    Text(
                        text = "View Options",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun HomeDashboardScreenPreview() {
    IWANTTheme {
        HomeDashboardScreen()
    }
}
