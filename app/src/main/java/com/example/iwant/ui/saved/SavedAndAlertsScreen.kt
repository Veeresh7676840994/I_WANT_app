package com.example.iwant.ui.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.components.PriceAlertWatchlistSection
import com.example.iwant.ui.localization.AppStrings
import com.example.iwant.ui.localization.LocalizedUiStrings

enum class SavedSectionTab {
    SAVED,
    PRICE_ALERTS,
}

data class SavedEntry(
    val id: String,
    val title: String,
    val entryType: String,
    val subtitle: String? = null,
)

data class PriceAlertRule(
    val id: String,
    val itemTitle: String,
    val targetPriceInr: Double,
    val currentPriceInr: Double?,
    val enabled: Boolean,
)

@Composable
fun SavedAndAlertsScreen(
    savedItems: List<SavedEntry>,
    priceAlerts: List<PriceAlertRule>,
    onRemoveSavedItem: (String) -> Unit,
    onCreatePriceAlert: (itemTitle: String, targetPriceInr: Double) -> Unit,
    onTogglePriceAlert: (alertId: String, enabled: Boolean) -> Unit,
    onDeletePriceAlert: (alertId: String) -> Unit,
    modifier: Modifier = Modifier,
    strings: LocalizedUiStrings = AppStrings.forCode("en"),
) {
    var selectedTab by remember { mutableStateOf(SavedSectionTab.SAVED) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(strings.savedAndAlertsTitle, style = MaterialTheme.typography.headlineSmall)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedTab == SavedSectionTab.SAVED,
                onClick = { selectedTab = SavedSectionTab.SAVED },
                label = { Text(strings.tabSavedItems) },
            )
            FilterChip(
                selected = selectedTab == SavedSectionTab.PRICE_ALERTS,
                onClick = { selectedTab = SavedSectionTab.PRICE_ALERTS },
                label = { Text(strings.tabPriceAlerts) },
            )
        }

        when (selectedTab) {
            SavedSectionTab.SAVED -> {
                if (savedItems.isEmpty()) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = strings.noSavedItems,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(savedItems, key = { it.id }) { item ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = item.entryType.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        item.subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
                                            Text(
                                                text = sub,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                                    OutlinedButton(onClick = { onRemoveSavedItem(item.id) }) {
                                        Text(strings.removeLabel)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SavedSectionTab.PRICE_ALERTS -> {
                PriceAlertWatchlistSection()
            }
        }
    }
}
