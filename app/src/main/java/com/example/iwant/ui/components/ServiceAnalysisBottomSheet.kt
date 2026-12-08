package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.iwant.model.CatalogListingItem
import com.example.iwant.model.IWantPrimaryCategory
import com.example.iwant.ui.theme.Gold

private data class ServiceMetricRow(
    val id: String,
    val metricLabel: String,
    val metricValue: String,
    val detailNote: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceAnalysisBottomSheet(
    item: CatalogListingItem,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    val metrics = remember(item.id) {
        when (item.category) {
            IWantPrimaryCategory.BIKES_CARS_VEHICLES -> listOf(
                ServiceMetricRow(
                    id = "srv_interval",
                    metricLabel = "Scheduled Service & Oil Interval",
                    metricValue = "First 3 Free • Every 5,000–10,000 km",
                    detailNote = "Engine oil, filter, brake pads & multi-point inspection at authorized Bengaluru service bays.",
                ),
                ServiceMetricRow(
                    id = "srv_annual_cost",
                    metricLabel = "Estimated Annual Maintenance",
                    metricValue = "₹1,900 – ₹4,800 / yr",
                    detailNote = "Includes routine consumables; excludes accidental body work covered under zero-dep insurance.",
                ),
                ServiceMetricRow(
                    id = "srv_warranty",
                    metricLabel = "Standard + Extended Warranty",
                    metricValue = "3 to 5 Years Engine & Gearbox",
                    detailNote = "Keep digital service invoices in Ownership Vault to preserve resale value and warranty claims.",
                ),
            )

            IWantPrimaryCategory.ELECTRONICS_GADGETS -> listOf(
                ServiceMetricRow(
                    id = "srv_elec_center",
                    metricLabel = "Authorized Service & Spare Support",
                    metricValue = "Bengaluru Hub (< 3 km)",
                    detailNote = "Original battery, display, and charger replacement availability with GST service invoice.",
                ),
                ServiceMetricRow(
                    id = "srv_elec_warranty",
                    metricLabel = "Brand Warranty & Replacement",
                    metricValue = "6–12 Months Brand Coverage",
                    detailNote = "Same warranty across Flipkart and nearby verified retail partners with valid tax invoice.",
                ),
            )

            IWantPrimaryCategory.TRAVELS_AND_STAYS -> listOf(
                ServiceMetricRow(
                    id = "srv_trv_fare",
                    metricLabel = "App Direct Fare Advantage",
                    metricValue = "Lower Fare via I WANT",
                    detailNote = "E app use maddidre kadime brutte — compares Budget Train, AC Train, Bus, Car, Bike & Flight without hidden convenience fees.",
                ),
                ServiceMetricRow(
                    id = "srv_trv_stay",
                    metricLabel = "Stay Hygiene & Beach Proximity Check",
                    metricValue = "Verified Check-In & Cancellation",
                    detailNote = "Confirms walking distance to beach/transit, 24x7 power backup, and flexible check-in.",
                ),
            )

            IWantPrimaryCategory.RENT_HOUSE_PROPERTY_LAND -> listOf(
                ServiceMetricRow(
                    id = "srv_prop_rate",
                    metricLabel = "2BHK Benchmark & Zone Value",
                    metricValue = "City vs. Outskirts / Village Audited",
                    detailNote = "Checks per-sq.ft rate, water source (Cauvery/Borewell), and monthly maintenance charges.",
                ),
                ServiceMetricRow(
                    id = "srv_prop_transit",
                    metricLabel = "Connectivity Score",
                    metricValue = "Main Road • Metro • Bus Stop",
                    detailNote = "Measures last-mile commute distance to nearest Namma Metro station, BMTC stop, and arterial road.",
                ),
            )

            else -> listOf(
                ServiceMetricRow(
                    id = "srv_gen_sla",
                    metricLabel = "Fulfillment & Rework Guarantee",
                    metricValue = "Verified Vendor SLA",
                    detailNote = item.serviceAnalysisSummary,
                ),
                ServiceMetricRow(
                    id = "srv_gen_billing",
                    metricLabel = "Transparent Billing & Support",
                    metricValue = "No Hidden Visit Charges",
                    detailNote = "Itemized digital quote locked before dispatch with local Bengaluru support.",
                ),
            )
        }
    }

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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Build, contentDescription = null, tint = Gold)
                    Text(
                        text = "Service Analysis",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                Text(
                    text = item.priceText,
                    color = Color(0xFF66BB6A),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            Text(
                text = item.title,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Color(0xFF66BB6A).copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Color(0xFF66BB6A), modifier = Modifier.size(18.dp))
                    Text(
                        text = item.serviceAnalysisSummary,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(metrics, key = { it.id }) { row ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = row.metricLabel,
                                color = Gold,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = row.metricValue,
                                color = Color(0xFF90CAF9),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = row.detailNote,
                                color = Color.LightGray,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    val report = buildString {
                        appendLine("I WANT — Service Analysis: ${item.title} (${item.priceText})")
                        appendLine("Source: ${item.sourceOrLocation}")
                        appendLine("Summary: ${item.serviceAnalysisSummary}")
                        appendLine()
                        metrics.forEach { m ->
                            appendLine("• ${m.metricLabel}: ${m.metricValue} — ${m.detailNote}")
                        }
                    }
                    shareServiceAnalysis(context, item.title, report)
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Service Analysis", color = Gold, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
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

private fun shareServiceAnalysis(context: Context, title: String, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "I WANT — Service Analysis ($title)")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Service Analysis via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
