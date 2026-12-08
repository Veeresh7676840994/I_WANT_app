package com.example.iwant.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

enum class PrimaryTab(
    val route: String,
    val label: String,
) {
    HOME("home", "Home"),
    EXPLORE("explore", "Explore"),
    SAVED("saved", "Saved"),
    ENQUIRIES("enquiries", "Enquiries"),
    PROFILE("profile", "Profile"),
}

enum class SideMenuDestination(
    val route: String,
    val label: String,
) {
    MEMBERSHIP("membership", "Membership"),
    REWARDS("rewards", "Rewards & Points"),
    PRICE_ALERTS("price_alerts", "Price Alerts"),
    RECENTLY_VIEWED("recently_viewed", "Recently Viewed"),
    REVIEWS("reviews", "Reviews"),
    HELP_SUPPORT("help_support", "Help & Support"),
    PRIVACY_SETTINGS("privacy_settings", "Privacy Settings"),
    LANGUAGE_CURRENCY("language_currency", "Language & Currency"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigationShell(
    currentTitle: String,
    selectedTab: PrimaryTab,
    onSelectTab: (PrimaryTab) -> Unit,
    onSelectSideMenu: (SideMenuDestination) -> Unit,
    modifier: Modifier = Modifier,
    menuIcon: ImageVector? = null,
    tabIconProvider: (PrimaryTab) -> ImageVector? = { null },
    content: @Composable (PaddingValues) -> Unit,
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        modifier = modifier,
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "I WANT",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "One Search. Every Option. The Best Choice.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    PrimaryTab.entries.forEach { tab ->
                        NavigationDrawerItem(
                            label = { Text(tab.label) },
                            selected = selectedTab == tab,
                            onClick = {
                                scope.launch { drawerState.close() }
                                onSelectTab(tab)
                            },
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    SideMenuDestination.entries.forEach { destination ->
                        NavigationDrawerItem(
                            label = { Text(destination.label) },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                onSelectSideMenu(destination)
                            },
                        )
                    }
                }
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = currentTitle) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            if (menuIcon != null) {
                                Icon(imageVector = menuIcon, contentDescription = "Open menu")
                            } else {
                                Text("Menu", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    },
                )
            },
            bottomBar = {
                NavigationBar {
                    PrimaryTab.entries.forEach { tab ->
                        val icon = tabIconProvider(tab)
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { onSelectTab(tab) },
                            label = { Text(tab.label) },
                            icon = {
                                icon?.let {
                                    Icon(imageVector = it, contentDescription = tab.label)
                                }
                            },
                        )
                    }
                }
            },
        ) { innerPadding ->
            content(innerPadding)
        }
    }
}
