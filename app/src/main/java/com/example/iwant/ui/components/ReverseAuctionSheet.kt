package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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

data class LiveDealerBid(
    val id: String,
    val dealershipName: String,
    val area: String,
    val bidOnRoadInr: Int,
    val freebiesIncluded: String,
    val deliveryDays: Int,
    val validUntilLabel: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReverseAuctionBottomSheet(
    vehicleTitle: String = "Maruti Suzuki Swift ZXi+ AMT • Metallic Black",
    initialTargetInr: Int = 975000,
    onDismiss: () -> Unit,
    onAcceptWinningBid: (LiveDealerBid) -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var targetPriceInput by remember { mutableStateOf(initialTargetInr.toString()) }
    var broadcastLive by remember { mutableStateOf(true) }

    var bids by remember {
        mutableStateOf(
            listOf(
                LiveDealerBid(
                    id = "bid_1",
                    dealershipName = "Pratham Motors",
                    area = "Koramangala",
                    bidOnRoadInr = 976500,
                    freebiesIncluded = "Zero-Dep Insurance + 7D Mats + Mud Flaps",
                    deliveryDays = 3,
                    validUntilLabel = "Expires in 6 hrs",
                ),
                LiveDealerBid(
                    id = "bid_2",
                    dealershipName = "Surakshaa Motors",
                    area = "HSR Layout",
                    bidOnRoadInr = 979000,
                    freebiesIncluded = "₹18,000 Cash Discount + Fastag",
                    deliveryDays = 4,
                    validUntilLabel = "Expires in 12 hrs",
                ),
                LiveDealerBid(
                    id = "bid_3",
                    dealershipName = "Kalyani Motors",
                    area = "Whitefield",
                    bidOnRoadInr = 982500,
                    freebiesIncluded = "5-Yr Extended Warranty + Basic Kit",
                    deliveryDays = 5,
                    validUntilLabel = "Expires in 24 hrs",
                ),
            ),
        )
    }

    val lowestBidInr = bids.minOfOrNull { it.bidOnRoadInr } ?: initialTargetInr

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Gavel, contentDescription = null, tint = Gold)
                Text(
                    text = "Live Multi-Dealer Reverse Auction",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Dealers compete to beat your target on-road price.",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = targetPriceInput,
                    onValueChange = { targetPriceInput = it.filter(Char::isDigit) },
                    label = { Text("Your Target On-Road (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )

                Button(
                    onClick = {
                        broadcastLive = true
                        val target = targetPriceInput.toIntOrNull() ?: initialTargetInr
                        val counterBid = (target + 1000).coerceAtLeast(850000)
                        bids = listOf(
                            LiveDealerBid(
                                id = "bid_${System.currentTimeMillis()}",
                                dealershipName = "Bimal Auto Agency",
                                area = "Indiranagar",
                                bidOnRoadInr = counterBid,
                                freebiesIncluded = "Matched Target + Free 7D Mats & Fastag",
                                deliveryDays = 3,
                                validUntilLabel = "Live Counter-Bid • 4 hrs left",
                            ),
                        ) + bids
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Broadcast", fontWeight = FontWeight.Bold)
                }
            }

            if (broadcastLive) {
                Text(
                    text = "Lowest Live Bid: ₹${inrFormat.format(lowestBidInr)} (${bids.size} Bengaluru Dealers Competing)",
                    color = Color(0xFF66BB6A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(bids.sortedBy { it.bidOnRoadInr }, key = { it.id }) { bid ->
                    val isLowest = bid.bidOnRoadInr == lowestBidInr
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(1.dp, if (isLowest) Color(0xFF66BB6A) else Gold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${bid.dealershipName} (${bid.area})",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                if (isLowest) {
                                    Text(
                                        text = "LOWEST BID",
                                        color = Color(0xFF66BB6A),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }

                            Text(
                                text = "₹${inrFormat.format(bid.bidOnRoadInr)} On-Road • ${bid.deliveryDays}d Delivery",
                                color = Gold,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(bid.freebiesIncluded, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(bid.validUntilLabel, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                                Button(
                                    onClick = { onAcceptWinningBid(bid) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                ) {
                                    Text("Lock Winning Bid", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
