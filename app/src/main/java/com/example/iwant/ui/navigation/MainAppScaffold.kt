package com.example.iwant.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.iwant.data.SearchCatalogRepository
import com.example.iwant.ui.comparison.ComparisonScreen
import com.example.iwant.ui.details.ProductDetailsScreen
import com.example.iwant.ui.enquiries.EnquiriesScreen
import com.example.iwant.ui.home.HomeDashboardScreen
import com.example.iwant.ui.localization.AppStrings
import com.example.iwant.ui.saved.SavedAndAlertsScreen
import com.example.iwant.ui.saved.SavedEntry
import com.example.iwant.ui.screens.HelpAndSupportScreen
import com.example.iwant.ui.screens.HomeScreen
import com.example.iwant.ui.screens.ProfileScreen
import com.example.iwant.ui.search.SearchResultsScreen
import com.example.iwant.ui.theme.Black
import com.example.iwant.ui.theme.DarkGrey
import com.example.iwant.ui.theme.Gold
import com.example.iwant.ui.theme.IWANTTheme
import com.example.iwant.ui.theme.White

data class NavItem(val id: String, val label: String, val activeIcon: ImageVector, val inactiveIcon: ImageVector)

enum class ScreenState {
    MAIN_TAB,
    SEARCH_RESULTS,
    PRODUCT_DETAILS,
    COMPARISON,
    HELP_SUPPORT,
}

@Composable
fun MainAppScaffold(
    rootNavController: NavHostController? = null,
) {
    var currentRoute by remember { mutableStateOf("Home") }
    var currentScreenState by remember { mutableStateOf(ScreenState.MAIN_TAB) }
    var activeSearchQuery by remember { mutableStateOf("bike") }

    var savedIds by remember { mutableStateOf(setOf<String>()) }
    var compareIds by remember { mutableStateOf(setOf<String>()) }
    var selectedLanguage by remember { mutableStateOf("en") }
    var selectedCurrency by remember { mutableStateOf("INR (₹)") }

    val strings = remember(selectedLanguage) { AppStrings.forCode(selectedLanguage) }

    fun toggleSaved(id: String) {
        savedIds = if (savedIds.contains(id)) savedIds - id else savedIds + id
    }

    fun toggleCompare(id: String) {
        compareIds = when {
            compareIds.contains(id) -> compareIds - id
            compareIds.size >= 4 -> compareIds
            else -> compareIds + id
        }
    }

    val navItems = listOf(
        NavItem("Home", strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
        NavItem("Explore", strings.navExplore, Icons.Filled.Explore, Icons.Outlined.Explore),
        NavItem("Saved", "${strings.navSaved} (${savedIds.size})", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
        NavItem("Enquiries", strings.navEnquiries, Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Outlined.Chat),
        NavItem("Profile", strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person),
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Black,
                contentColor = White,
            ) {
                navItems.forEach { item ->
                    val isSelected = (currentRoute == item.id) && (currentScreenState == ScreenState.MAIN_TAB)
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            currentRoute = item.id
                            currentScreenState = ScreenState.MAIN_TAB
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) item.activeIcon else item.inactiveIcon,
                                contentDescription = item.label,
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontSize = 11.sp,
                                maxLines = 1,
                                softWrap = false,
                                color = if (isSelected) Gold else White.copy(alpha = 0.5f),
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Gold,
                            unselectedIconColor = White.copy(alpha = 0.5f),
                            indicatorColor = DarkGrey,
                        ),
                    )
                }
            }
        },
        containerColor = Black,
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (currentScreenState) {
                ScreenState.SEARCH_RESULTS -> {
                    SearchResultsScreen(
                        searchQuery = activeSearchQuery,
                        savedIds = savedIds,
                        compareIds = compareIds,
                        onToggleSave = ::toggleSaved,
                        onToggleCompare = ::toggleCompare,
                        onOpenComparison = { currentScreenState = ScreenState.COMPARISON },
                        onBackClick = { currentScreenState = ScreenState.MAIN_TAB },
                        strings = strings,
                    )
                }

                ScreenState.PRODUCT_DETAILS -> {
                    ProductDetailsScreen(
                        onBackClick = { currentScreenState = ScreenState.SEARCH_RESULTS },
                        onCompareClick = { currentScreenState = ScreenState.COMPARISON },
                    ) {
                        currentRoute = "Enquiries"
                        currentScreenState = ScreenState.MAIN_TAB
                    }
                }

                ScreenState.COMPARISON -> {
                    val comparedItems = remember(compareIds) {
                        SearchCatalogRepository.allItems().filter { compareIds.contains(it.id) }
                    }
                    ComparisonScreen(
                        items = comparedItems,
                        onRemoveItem = ::toggleCompare,
                        onBack = { currentScreenState = ScreenState.SEARCH_RESULTS },
                        strings = strings,
                    )
                }

                ScreenState.HELP_SUPPORT -> {
                    HelpAndSupportScreen(
                        onBack = { currentScreenState = ScreenState.MAIN_TAB },
                        strings = strings,
                    )
                }

                ScreenState.MAIN_TAB -> {
                    when (currentRoute) {
                        "Home" -> HomeScreen(
                            onExecuteSearch = { query ->
                                activeSearchQuery = query.ifEmpty { "Explore Trending Options" }
                                currentScreenState = ScreenState.SEARCH_RESULTS
                            },
                            strings = strings,
                        )

                        "Explore" -> HomeDashboardScreen(
                            onSearchSubmitted = { query ->
                                activeSearchQuery = query.ifEmpty { "Explore Trending Options" }
                                currentScreenState = ScreenState.SEARCH_RESULTS
                            },
                            strings = strings,
                        )

                        "Saved" -> {
                            val savedEntries = remember(savedIds) {
                                SearchCatalogRepository.allItems()
                                    .filter { savedIds.contains(it.id) }
                                    .map { SavedEntry(it.id, it.title, it.category, it.vendorName) }
                            }
                            SavedAndAlertsScreen(
                                savedItems = savedEntries,
                                priceAlerts = emptyList(),
                                onRemoveSavedItem = ::toggleSaved,
                                onCreatePriceAlert = { _, _ -> },
                                onTogglePriceAlert = { _, _ -> },
                                onDeletePriceAlert = { },
                                strings = strings,
                            )
                        }

                        "Enquiries" -> EnquiriesScreen(
                            onEnquiryClick = {
                                currentScreenState = ScreenState.PRODUCT_DETAILS
                            },
                            strings = strings,
                        )

                        "Profile" -> ProfileScreen(
                            selectedLanguage = selectedLanguage,
                            onLanguageChange = { selectedLanguage = it },
                            selectedCurrency = selectedCurrency,
                            onCurrencyChange = { selectedCurrency = it },
                            onOpenHelpAndSupport = { currentScreenState = ScreenState.HELP_SUPPORT },
                            onOpenSettings = { currentScreenState = ScreenState.HELP_SUPPORT },
                            onLogOut = { currentRoute = "Home" },
                            strings = strings,
                        )

                        else -> CenterTextPlaceholder(currentRoute)
                    }
                }
            }
        }
    }
}

@Composable
fun CenterTextPlaceholder(route: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "$route Screen Coming Soon", color = Gold)
    }
}

@Preview
@Composable
fun MainAppScaffoldPreview() {
    IWANTTheme {
        MainAppScaffold()
    }
}
