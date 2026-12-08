package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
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
import com.example.iwant.ui.theme.Gold

data class DealershipTrustProfile(
    val id: String,
    val dealershipName: String,
    val area: String,
    val rating: Double,
    val completedDeliveries: Int,
    val priceHonestyPercent: Int,
    val avgRtoHandoverDays: Int,
    val recentBuyerHighlight: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealershipScorecardBottomSheet(
    onDismiss: () -> Unit,
) {
    val profiles = remember {
        listOf(
            DealershipTrustProfile(
                id = "dp_1",
                dealershipName = "Pratham Motors",
                area = "Koramangala, Bengaluru",
                rating = 4.8,
                completedDeliveries = 142,
                priceHonestyPercent = 99,
                avgRtoHandoverDays = 4,
                recentBuyerHighlight = "Zero hidden handling fee; honored locked Price-Lock Pass to the exact rupee.",
            ),
            DealershipTrustProfile(
                id = "dp_2",
                dealershipName = "Surakshaa Motors",
                area = "HSR Layout, Bengaluru",
                rating = 4.6,
                completedDeliveries = 98,
                priceHonestyPercent = 96,
                avgRtoHandoverDays = 5,
                recentBuyerHighlight = "Allowed outside Zero-Dep insurance match without delaying delivery.",
            ),
            DealershipTrustProfile(
                id = "dp_3",
                dealershipName = "Kalyani Motors",
                area = "Whitefield, Bengaluru",
                rating = 4.5,
                completedDeliveries = 115,
                priceHonestyPercent = 94,
                avgRtoHandoverDays = 6,
                recentBuyerHighlight = "Smooth home test drive and clean PDI bay inspection.",
            ),
        )
    }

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color(0xFF66BB6A))
                Text(
                    text = "Verified Bengaluru Showroom Scorecards",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "Audited on quote accuracy, zero-forced accessories, and KA RTO registration turnaround.",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(profiles, key = { it.id }) { dealer ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dealer.dealershipName,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "${dealer.area} • ${dealer.completedDeliveries} I WANT Deliveries",
                                        color = Color.Gray,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Gold.copy(alpha = 0.16f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = Gold,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = dealer.rating.toString(),
                                            color = Gold,
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Quote Honesty: ${dealer.priceHonestyPercent}%",
                                    color = Color(0xFF66BB6A),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Avg KA Plate/RTO: ${dealer.avgRtoHandoverDays} Days",
                                    color = Color(0xFF90CAF9),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            Text(
                                text = "\"${dealer.recentBuyerHighlight}\"",
                                color = Color.LightGray,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }
}
