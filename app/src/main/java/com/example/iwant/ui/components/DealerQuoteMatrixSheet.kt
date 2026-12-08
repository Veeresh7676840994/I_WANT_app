package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

private data class DealerQuoteOption(
    val id: String,
    val dealershipName: String,
    val area: String,
    val exShowroom: Int,
    val rtoAndTax: Int,
    val insurance: Int,
    val accessories: Int,
    val discountOrBonus: Int,
    val deliveryEta: String,
    val insuranceNote: String,
    val accessoryNote: String,
) {
    val finalOnRoad: Int
        get() = (exShowroom + rtoAndTax + insurance + accessories - discountOrBonus).coerceAtLeast(0)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealerQuoteMatrixBottomSheet(
    vehicleLabel: String = "Maruti Suzuki Swift ZXi • Pearl Arctic White",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var selectedFilter by remember { mutableStateOf("All Quotes") }
    var bookedDealerId by remember { mutableStateOf<String?>(null) }
    var actionStatus by remember { mutableStateOf<String?>(null) }
    var showDeliveryHandover by remember { mutableStateOf(false) }

    val quotes = remember {
        listOf(
            DealerQuoteOption(
                id = "dlr_surakshaa",
                dealershipName = "Surakshaa Motors",
                area = "HSR Layout • Bengaluru",
                exShowroom = 849000,
                rtoAndTax = 128500,
                insurance = 30500,
                accessories = 14500,
                discountOrBonus = 15000,
                deliveryEta = "5 Days",
                insuranceNote = "Zero-Dep + Return-to-Invoice",
                accessoryNote = "Floor mats, mud flaps & rain visor",
            ),
            DealerQuoteOption(
                id = "dlr_kalyani",
                dealershipName = "Kalyani Nexa / Arena Hub",
                area = "Indiranagar • Bengaluru",
                exShowroom = 849000,
                rtoAndTax = 128500,
                insurance = 24800,
                accessories = 18000,
                discountOrBonus = 22000,
                deliveryEta = "3 Days",
                insuranceNote = "Insurance discount applied (-₹5,700)",
                accessoryNote = "Seat covers + kit included",
            ),
            DealerQuoteOption(
                id = "dlr_pratham",
                dealershipName = "Pratham Motors",
                area = "Whitefield • Bengaluru",
                exShowroom = 849000,
                rtoAndTax = 128500,
                insurance = 31200,
                accessories = 9500,
                discountOrBonus = 18000,
                deliveryEta = "7 Days",
                insuranceNote = "Comprehensive + Roadside Assist",
                accessoryNote = "Accessories discount (-₹5,000)",
            ),
        )
    }

    val visibleQuotes = remember(selectedFilter, quotes) {
        when (selectedFilter) {
            "Lowest On-Road" -> quotes.sortedBy { it.finalOnRoad }
            "Fastest Delivery" -> quotes.sortedBy { it.deliveryEta }
            else -> quotes
        }
    }

    val lowestPrice = remember(quotes) { quotes.minOfOrNull { it.finalOnRoad } ?: 0 }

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
                    Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = Gold)
                    Text(
                        text = "Showroom Quote Matrix",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                Text(
                    text = "${quotes.size} DEALERS",
                    color = Color(0xFF66BB6A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            Text(
                text = "Exact Spec: $vehicleLabel",
                color = Color.LightGray,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("All Quotes", "Lowest On-Road", "Fastest Delivery").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, maxLines = 1, softWrap = false, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            if (actionStatus != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF1A2A1D),
                    border = BorderStroke(1.dp, Color(0xFF66BB6A)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF66BB6A), modifier = Modifier.size(16.dp))
                        Text(
                            text = actionStatus!!,
                            color = Color(0xFF66BB6A),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(visibleQuotes, key = { it.id }) { quote ->
                    val isLowest = quote.finalOnRoad == lowestPrice
                    val isSelected = bookedDealerId == quote.id

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            width = if (isSelected || isLowest) 1.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFF66BB6A) else if (isLowest) Gold else Gold.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = quote.dealershipName,
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${quote.area} • Delivery: ${quote.deliveryEta}",
                                        color = Color.LightGray,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }

                                Text(
                                    text = formatInr(quote.finalOnRoad),
                                    color = if (isLowest) Gold else Color(0xFF66BB6A),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }

                            QuoteBreakdownLine("Ex-Showroom", formatInr(quote.exShowroom))
                            QuoteBreakdownLine("RTO & Road Tax", formatInr(quote.rtoAndTax))
                            QuoteBreakdownLine("Insurance (${quote.insuranceNote})", formatInr(quote.insurance))
                            QuoteBreakdownLine("Accessories (${quote.accessoryNote})", formatInr(quote.accessories))
                            QuoteBreakdownLine("Dealer Discount / Offer", "-${formatInr(quote.discountOrBonus)}", valueColor = Color(0xFF66BB6A))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        bookedDealerId = quote.id
                                        actionStatus = "Test drive requested with ${quote.dealershipName} (${quote.deliveryEta} delivery)."
                                    },
                                    border = BorderStroke(1.dp, Gold),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = "Test Drive",
                                        color = Gold,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }

                                Button(
                                    onClick = {
                                        bookedDealerId = quote.id
                                        actionStatus = "Quote locked for ${quote.dealershipName} (${formatInr(quote.finalOnRoad)}). Showroom delivery & cake-cutting preserved."
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = if (isSelected) "Locked" else "Lock Quote",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (bookedDealerId != null) {
                Button(
                    onClick = { showDeliveryHandover = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF66BB6A), contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Open Showroom Delivery & Cake-Cutting Pass", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }

            OutlinedButton(
                onClick = {
                    val comparisonText = buildString {
                        appendLine("I WANT — Showroom Quote Comparison: $vehicleLabel")
                        visibleQuotes.forEach { q ->
                            appendLine(
                                "• ${q.dealershipName} (${q.area}): Final On-Road ${formatInr(q.finalOnRoad)} | " +
                                    "Ex-Showroom ${formatInr(q.exShowroom)}, RTO ${formatInr(q.rtoAndTax)}, " +
                                    "Ins ${formatInr(q.insurance)}, Acc ${formatInr(q.accessories)}, Disc -${formatInr(q.discountOrBonus)} | " +
                                    "ETA ${q.deliveryEta}",
                            )
                        }
                    }
                    shareQuoteMatrix(context, comparisonText)
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Quote Matrix", color = Gold, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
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

    if (showDeliveryHandover) {
        val activeQuote = quotes.firstOrNull { it.id == bookedDealerId } ?: quotes.first()
        ShowroomDeliveryHandoverBottomSheet(
            dealershipName = "${activeQuote.dealershipName} • ${activeQuote.area}",
            vehicleLabel = vehicleLabel,
            lockedOnRoadPrice = formatInr(activeQuote.finalOnRoad),
            onDismiss = { showDeliveryHandover = false },
        )
    }
}

@Composable
private fun QuoteBreakdownLine(
    label: String,
    formattedAmount: String,
    valueColor: Color = Color.White,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = Color.LightGray,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        )
        Text(
            text = formattedAmount,
            color = valueColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
        )
    }
}

private fun formatInr(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}

private fun shareQuoteMatrix(context: Context, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "I WANT — Showroom Quote Comparison")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Quote Comparison via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
