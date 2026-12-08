package com.example.iwant.ui.comparison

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import com.example.iwant.data.SearchListingItem
import com.example.iwant.ui.components.VariantAdvisorBottomSheet
import com.example.iwant.ui.localization.AppStrings
import com.example.iwant.ui.localization.LocalizedUiStrings
import com.example.iwant.ui.theme.DarkGrey
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparisonScreen(
    items: List<SearchListingItem> = emptyList(),
    modifier: Modifier = Modifier,
    onRemoveItem: (String) -> Unit = {},
    onBack: () -> Unit = {},
    strings: LocalizedUiStrings = AppStrings.forCode("en"),
) {
    var showTrimAdvisor by remember { mutableStateOf(false) }
    val allSpecKeys = items.flatMap { it.specs.keys }.distinct()
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${strings.compareOptionsTitle} (${items.size})", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    TextButton(onClick = { showTrimAdvisor = true }) {
                        Text("Trim Advisor", color = Gold, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0B0B0B)),
            )
        },
        containerColor = Color(0xFF0B0B0B),
        modifier = modifier,
    ) { padding ->
        if (items.size < 2) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Select at least 2 items to compare prices and specs.", color = Color.LightGray)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .horizontalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkGrey,
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f)),
                        modifier = Modifier.width(220.dp),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(item.title, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("${strings.buyPriceLabel}: ₹${formatter.format(item.purchasePriceInr)}", color = Gold, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = item.rentPriceInr?.let { "${strings.rentRateLabel}: ₹${formatter.format(it)}${item.rentUnit}" } ?: "${strings.rentRateLabel}: Not available",
                                color = Color.LightGray,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text("${strings.vendorLabel}: ${item.vendorName}", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                            HorizontalDivider(color = Color.DarkGray)
                            allSpecKeys.forEach { key ->
                                val value = item.specs[key] ?: "Not available"
                                Text("$key: $value", color = Color.White, style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(Modifier.height(4.dp))
                            OutlinedButton(onClick = { onRemoveItem(item.id) }, modifier = Modifier.fillMaxWidth()) {
                                Text(strings.removeLabel, color = Color(0xFFFF8A80))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTrimAdvisor) {
        VariantAdvisorBottomSheet(
            onDismiss = { showTrimAdvisor = false },
            onSelectTrimToQuote = { _ ->
                showTrimAdvisor = false
            },
        )
    }
}
