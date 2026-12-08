package com.example.iwant.ui.saved

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iwant.ui.theme.Black
import com.example.iwant.ui.theme.DarkGrey
import com.example.iwant.ui.theme.Gold
import com.example.iwant.ui.theme.IWANTTheme
import com.example.iwant.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedItemsScreen(
    modifier: Modifier = Modifier,
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Products", "Businesses", "Comparisons", "Searches")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Black),
    ) {
        TopAppBar(
            title = { Text("Saved Items", color = White, fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Black),
        )

        SecondaryScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = Black,
            contentColor = Gold,
            edgePadding = 16.dp,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedTabIndex, matchContentSize = false),
                    color = Gold,
                )
            },
            divider = { HorizontalDivider(color = DarkGrey) },
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            color = if (selectedTabIndex == index) Gold else White.copy(alpha = 0.6f),
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            val mockSavedItems = listOf("Yamaha FZ-S V4", "Honda SP 125", "TVS Raider 125")

            items(mockSavedItems) { itemName ->
                SavedItemCard(title = itemName)
            }
        }
    }
}

@Composable
fun SavedItemCard(
    title: String,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkGrey),
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(Black, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text("IMG", color = White.copy(alpha = 0.3f), fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Saved 2 days ago",
                    color = White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                )
            }

            Row {
                IconButton(onClick = { /* Price Alert */ }) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Price Alert",
                        tint = Gold,
                    )
                }
                IconButton(onClick = { /* Remove Saved */ }) {
                    Icon(
                        imageVector = Icons.Default.BookmarkRemove,
                        contentDescription = "Remove",
                        tint = White.copy(alpha = 0.5f),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun SavedItemsScreenPreview() {
    IWANTTheme {
        SavedItemsScreen()
    }
}
