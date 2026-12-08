package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.data.DealershipQuoteItem
import com.example.iwant.data.SampleDealershipQuotes
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteComparisonMatrixBottomSheet(
    quotes: List<DealershipQuoteItem> = SampleDealershipQuotes.defaultBengaluruQuotes(),
    onDismiss: () -> Unit,
    onSelectBestQuote: (DealershipQuoteItem) -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    val sortedQuotes = remember(quotes) { quotes.sortedBy { it.finalOnRoadInr } }
    val lowestQuote = sortedQuotes.firstOrNull()
    val highestOnRoad = sortedQuotes.maxOfOrNull { it.finalOnRoadInr } ?: 0
    val maxSavingsSpread = (highestOnRoad - (lowestQuote?.finalOnRoadInr ?: 0)).coerceAtLeast(0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.AutoMirrored.Rounded.CompareArrows, contentDescription = null, tint = Gold)
                Text(
                    text = "Side-by-Side Quote Matrix",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (lowestQuote != null && maxSavingsSpread > 0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1B2E1E),
                    border = BorderStroke(1.dp, Color(0xFF66BB6A)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Best Offer: ${lowestQuote.dealershipName} (${lowestQuote.area}) at ₹${inrFormat.format(lowestQuote.finalOnRoadInr)} — saves up to ₹${inrFormat.format(maxSavingsSpread)} vs. highest quote.",
                        color = Color(0xFFA5D6A7),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                sortedQuotes.forEach { quote ->
                    val isLowest = quote.id == lowestQuote?.id
                    val netInsurance = (quote.insuranceInr - quote.insuranceDiscountInr).coerceAtLeast(0)

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            width = if (isLowest) 1.5.dp else 1.dp,
                            color = if (isLowest) Color(0xFF66BB6A) else Gold.copy(alpha = 0.45f),
                        ),
                        modifier = Modifier.width(230.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = quote.dealershipName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f),
                                )
                                if (isLowest) {
                                    Text(
                                        text = "LOWEST",
                                        color = Color(0xFF66BB6A),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }

                            Text(
                                text = "${quote.area} • ${quote.deliveryDays}d Delivery",
                                color = Color.Gray,
                                style = MaterialTheme.typography.labelSmall,
                            )

                            Text(
                                text = "₹${inrFormat.format(quote.finalOnRoadInr)}",
                                color = Gold,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )

                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                            MatrixMetricRow("Ex-Showroom", "₹${inrFormat.format(quote.exShowroomInr)}")
                            MatrixMetricRow("RTO & Tax", "₹${inrFormat.format(quote.rtoAndRegistrationInr)}")
                            MatrixMetricRow("Insurance (Net)", "₹${inrFormat.format(netInsurance)}")
                            MatrixMetricRow("Accessories", "₹${inrFormat.format(quote.accessoriesBundleInr)}")
                            MatrixMetricRow("Cash Discount", "-₹${inrFormat.format(quote.cashDiscountInr)}", Color(0xFF66BB6A))

                            Button(
                                onClick = { onSelectBestQuote(quote) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isLowest) Color(0xFF66BB6A) else Gold,
                                    contentColor = if (isLowest) Color.White else Color.Black,
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                            ) {
                                Text(
                                    text = if (isLowest) "Select Best Quote" else "Pick This Quote",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 16.dp),
            ) {
                Text("Close Matrix", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MatrixMetricRow(
    label: String,
    value: String,
    valueColor: Color = Color.LightGray,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
        Text(
            text = value,
            color = valueColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
