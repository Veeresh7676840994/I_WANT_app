package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

private data class ShowroomAccessoryItem(
    val id: String,
    val name: String,
    val showroomPriceInr: Int,
    val fairMarketPriceInr: Int,
    val isEssential: Boolean,
    val keepInQuote: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessoryUnbundlerBottomSheet(
    vehicleTitle: String,
    quotedAccessoriesTotalInr: Int,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var items by remember {
        mutableStateOf(
            listOf(
                ShowroomAccessoryItem(
                    id = "acc_mats",
                    name = "7D Molded Floor & Boot Mats",
                    showroomPriceInr = 6500,
                    fairMarketPriceInr = 2800,
                    isEssential = true,
                    keepInQuote = true,
                ),
                ShowroomAccessoryItem(
                    id = "acc_mud",
                    name = "OEM Mud Flaps & Scuff Plates",
                    showroomPriceInr = 3200,
                    fairMarketPriceInr = 1400,
                    isEssential = true,
                    keepInQuote = true,
                ),
                ShowroomAccessoryItem(
                    id = "acc_teflon",
                    name = "Teflon / Ceramic Paint Coating",
                    showroomPriceInr = 8500,
                    fairMarketPriceInr = 2500,
                    isEssential = false,
                    keepInQuote = false,
                ),
                ShowroomAccessoryItem(
                    id = "acc_rust",
                    name = "Underbody Anti-Rust Treatment",
                    showroomPriceInr = 4800,
                    fairMarketPriceInr = 2200,
                    isEssential = false,
                    keepInQuote = false,
                ),
                ShowroomAccessoryItem(
                    id = "acc_chrome",
                    name = "Exterior Chrome Garnish Pack",
                    showroomPriceInr = 5500,
                    fairMarketPriceInr = 2100,
                    isEssential = false,
                    keepInQuote = false,
                ),
            ),
        )
    }

    val keptShowroomTotalInr = items.filter { it.keepInQuote }.sumOf { it.showroomPriceInr }
    val fairBenchmarkTotalInr = items.filter { it.keepInQuote }.sumOf { it.fairMarketPriceInr }
    val directQuoteCutInr = (quotedAccessoriesTotalInr - keptShowroomTotalInr).coerceAtLeast(0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Build, contentDescription = null, tint = Gold)
                Text(
                    text = "Accessory Kit Unbundler & Audit",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Toggle off inflated dealer add-ons (showrooms cannot legally force accessories):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            LazyColumn(
                modifier = Modifier.heightIn(max = 270.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.keepInQuote) Gold.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.keepInQuote,
                                onCheckedChange = { checked ->
                                    items = items.map { if (it.id == item.id) it.copy(keepInQuote = checked) else it }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Dealer: ₹${inrFormat.format(item.showroomPriceInr)} • Fair OEM/Market: ₹${inrFormat.format(item.fairMarketPriceInr)}",
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    UnbundleSummaryRow("Original Quoted Pack", "₹${inrFormat.format(quotedAccessoriesTotalInr)}", Color.White)
                    UnbundleSummaryRow("Selected Items (Dealer Rate)", "₹${inrFormat.format(keptShowroomTotalInr)}", Gold)
                    UnbundleSummaryRow("Same Items Outside Showroom", "₹${inrFormat.format(fairBenchmarkTotalInr)}", Color(0xFF90CAF9))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    UnbundleSummaryRow("Immediate Quote Reduction", "-₹${inrFormat.format(directQuoteCutInr)}", Color(0xFF66BB6A))
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun UnbundleSummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
