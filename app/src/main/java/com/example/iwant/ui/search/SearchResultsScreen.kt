package com.example.iwant.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.iwant.data.ListingIntent
import com.example.iwant.data.SearchCatalogRepository
import com.example.iwant.data.SearchListingItem
import com.example.iwant.data.SortTab
import com.example.iwant.data.ViewMode
import com.example.iwant.ui.localization.AppStrings
import com.example.iwant.ui.localization.LocalizedUiStrings
import com.example.iwant.ui.theme.DarkGrey
import com.example.iwant.ui.theme.Gold
import com.example.iwant.ui.theme.IWANTTheme
import com.example.iwant.ui.theme.White
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultsScreen(
    searchQuery: String,
    savedIds: Set<String> = emptySet(),
    compareIds: Set<String> = emptySet(),
    onToggleSave: (String) -> Unit = {},
    onToggleCompare: (String) -> Unit = {},
    onOpenComparison: () -> Unit = {},
    onBackClick: () -> Unit = {},
    strings: LocalizedUiStrings = AppStrings.forCode("en"),
) {
    var intent by remember { mutableStateOf(ListingIntent.ALL) }
    var viewMode by remember { mutableStateOf(ViewMode.SMART) }
    var sortTab by remember { mutableStateOf(SortTab.BEST_OVERALL) }
    var maxBudgetInr by remember { mutableStateOf<Int?>(null) }

    val results = remember(searchQuery, intent, sortTab, maxBudgetInr) {
        SearchCatalogRepository.search(searchQuery, intent, sortTab, maxBudgetInr)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.searchResults, color = White) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = White)
                    }
                },
                actions = {
                    if (compareIds.size >= 2) {
                        TextButton(onClick = onOpenComparison) {
                            Text("${strings.compareLabel} (${compareIds.size})", color = Gold, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0B0B0B)),
            )
        },
        containerColor = Color(0xFF0B0B0B),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DarkGrey,
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(strings.aiAssistantTitle, color = Gold, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("You searched for: \"$searchQuery\".", color = White)
                    Text(
                        text = when (intent) {
                            ListingIntent.ALL -> "Are you looking to rent or purchase?"
                            ListingIntent.RENT -> "Showing rental options with daily rates in INR."
                            ListingIntent.PURCHASE -> "Showing purchase options with verified prices in INR."
                        },
                        color = White,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = intent == ListingIntent.RENT,
                            onClick = {
                                intent = if (intent == ListingIntent.RENT) ListingIntent.ALL else ListingIntent.RENT
                            },
                            label = { Text(strings.rentLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Gold,
                                selectedLabelColor = Color.Black,
                                labelColor = White,
                            ),
                        )
                        FilterChip(
                            selected = intent == ListingIntent.PURCHASE,
                            onClick = {
                                intent = if (intent == ListingIntent.PURCHASE) ListingIntent.ALL else ListingIntent.PURCHASE
                            },
                            label = { Text(strings.purchaseLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Gold,
                                selectedLabelColor = Color.Black,
                                labelColor = White,
                            ),
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ViewMode.entries.forEach { mode ->
                    val label = when (mode) {
                        ViewMode.SMART -> strings.viewSmart
                        ViewMode.LIST -> strings.viewList
                        ViewMode.GRID -> strings.viewGrid
                    }
                    FilterChip(
                        selected = viewMode == mode,
                        onClick = { viewMode = mode },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Gold,
                            selectedLabelColor = Color.Black,
                            labelColor = White,
                        ),
                    )
                }
            }

            val sortTabTitles = listOf(strings.tabBestOverall, strings.tabLowestPrice, strings.tabBestValue)
            SecondaryTabRow(
                selectedTabIndex = sortTab.ordinal,
                containerColor = Color.Transparent,
                contentColor = Gold,
            ) {
                sortTabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = sortTab.ordinal == index,
                        onClick = { sortTab = SortTab.entries[index] },
                        text = {
                            Text(
                                title,
                                color = if (sortTab.ordinal == index) Gold else Color.LightGray,
                                maxLines = 1,
                            )
                        },
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        intent = when (intent) {
                            ListingIntent.ALL -> ListingIntent.PURCHASE
                            ListingIntent.PURCHASE -> ListingIntent.RENT
                            ListingIntent.RENT -> ListingIntent.ALL
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(
                        text = when (intent) {
                            ListingIntent.ALL -> "Mode: All (Tap for Buy/Rent)"
                            ListingIntent.PURCHASE -> "Mode: Purchase"
                            ListingIntent.RENT -> "Mode: Rent"
                        },
                        color = White,
                    )
                }
                OutlinedButton(
                    onClick = {
                        maxBudgetInr = when (maxBudgetInr) {
                            null -> if (intent == ListingIntent.RENT) 650 else 150000
                            else -> null
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(
                        text = if (maxBudgetInr == null) "Budget: Any" else "Under ₹${formatInr(maxBudgetInr!!)}",
                        color = White,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No matching listings found. Try clearing filters.", color = Color.LightGray)
                }
            } else if (viewMode == ViewMode.GRID) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(results, key = { it.id }) { item ->
                        ListingResultCard(
                            item = item,
                            intent = intent,
                            isSaved = savedIds.contains(item.id),
                            isCompared = compareIds.contains(item.id),
                            onCompareClick = { onToggleCompare(item.id) },
                            onSaveClick = { onToggleSave(item.id) },
                            strings = strings,
                        )
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(results, key = { it.id }) { item ->
                        ListingResultCard(
                            item = item,
                            intent = intent,
                            isSaved = savedIds.contains(item.id),
                            isCompared = compareIds.contains(item.id),
                            onCompareClick = { onToggleCompare(item.id) },
                            onSaveClick = { onToggleSave(item.id) },
                            strings = strings,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ListingResultCard(
    item: SearchListingItem,
    intent: ListingIntent,
    isSaved: Boolean,
    isCompared: Boolean,
    onCompareClick: () -> Unit,
    onSaveClick: () -> Unit,
    strings: LocalizedUiStrings = AppStrings.forCode("en"),
) {
    val displayPrice = if ((intent == ListingIntent.RENT) && (item.rentPriceInr != null)) {
        "₹${formatInr(item.rentPriceInr)}${item.rentUnit}"
    } else {
        "₹${formatInr(item.purchasePriceInr)}"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkGrey,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    item.title,
                    color = White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text(displayPrice, color = Gold, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Text("${item.vendorName} • ${item.updatedAgo}", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onCompareClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCompared) Color(0xFF2E7D32) else Gold,
                        contentColor = if (isCompared) White else Color.Black,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (isCompared) strings.addedDoneLabel else strings.compareLabel, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSaveClick,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        if (isSaved) strings.savedDoneLabel else strings.saveLabel,
                        color = if (isSaved) Gold else White,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private fun formatInr(amount: Int): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")).format(amount)

@Preview
@Composable
fun SearchResultsScreenPreview() {
    IWANTTheme {
        SearchResultsScreen(searchQuery = "bike")
    }
}
