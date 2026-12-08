package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import kotlin.math.roundToInt

private data class DealerAccessoryOption(
    val id: String,
    val name: String,
    val dealerPriceInr: Int,
    val outsidePriceInr: Int,
    val keepInQuote: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessoryAndResaleBottomSheet(
    exShowroomInr: Int,
    quotedAccessoriesInr: Int,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var items by remember {
        mutableStateOf(
            listOf(
                DealerAccessoryOption("acc_mats", "7D Floor Mats & Mud Flaps", 6500, 2200, true),
                DealerAccessoryOption("acc_teflon", "Teflon / Paint Sealant Coating", 5500, 2500, false),
                DealerAccessoryOption("acc_cam", "Reverse Camera / Dashcam Kit", 7500, 3500, false),
                DealerAccessoryOption("acc_cover", "Body Cover & Seat Covers", 8500, 4000, false),
            ),
        )
    }

    var resaleYears by remember { mutableIntStateOf(4) }
    val retainedFactor = when (resaleYears) {
        3 -> 0.60
        4 -> 0.54
        else -> 0.49
    }
    val estimatedResaleInr = (exShowroomInr * retainedFactor).roundToInt()
    val retainedDealerPackInr = items.filter { it.keepInQuote }.sumOf { it.dealerPriceInr }
    val savedByUnbundlingInr = (quotedAccessoriesInr - retainedDealerPackInr).coerceAtLeast(0)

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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = Gold)
                Text(
                    text = "Accessory Unbundler & Resale Estimator",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "Accessories are 100% optional at delivery. Keep only what you need:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Dealer: ₹${inrFormat.format(item.dealerPriceInr)} vs. Outside: ~₹${inrFormat.format(item.outsidePriceInr)}",
                            color = Color.Gray,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    Switch(
                        checked = item.keepInQuote,
                        onCheckedChange = { checked ->
                            items = items.map { if (it.id == item.id) it.copy(keepInQuote = checked) else it }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Trimmed Accessory Total", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                        Text("₹${inrFormat.format(retainedDealerPackInr)}", color = Gold, fontWeight = FontWeight.Bold)
                    }
                    if (savedByUnbundlingInr > 0) {
                        Text(
                            text = "Instant On-Road Savings: ₹${inrFormat.format(savedByUnbundlingInr)} saved by removing optional dealer markups.",
                            color = Color(0xFF66BB6A),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Projected Resale Value", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(3, 4, 5).forEach { yrs ->
                                FilterChip(
                                    selected = resaleYears == yrs,
                                    onClick = { resaleYears = yrs },
                                    label = { Text("${yrs}y") },
                                )
                            }
                        }
                    }

                    Text(
                        text = "Est. Resale After $resaleYears Years: ₹${inrFormat.format(estimatedResaleInr)} (~${(retainedFactor * 100).roundToInt()}% value retained)",
                        color = Color(0xFF90CAF9),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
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
