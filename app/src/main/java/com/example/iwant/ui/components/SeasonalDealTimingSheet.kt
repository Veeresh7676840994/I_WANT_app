package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private enum class BuyingUrgency(val label: String, val tip: String) {
    IMMEDIATE_COMMUTE("Need Within 7 Days", "Prioritize ready-stock VIN & lock today's quote before stock shifts."),
    FLEXIBLE_MONTH("Flexible This Month", "Compare end-of-month showroom billing targets across 3–4 dealers."),
    NEXT_QUARTER("Can Wait 1–2 Months", "Watch price-drop alerts for year-end or model-year scheme shifts."),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeasonalDealTimingBottomSheet(
    vehicleTitle: String,
    currentOnRoadInr: Int,
    currentDiscountInr: Int,
    onDismiss: () -> Unit,
    onLockCurrentDeal: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var urgency by remember { mutableStateOf(BuyingUrgency.FLEXIBLE_MONTH) }
    val estimatedExtraSchemeInr = when (urgency) {
        BuyingUrgency.IMMEDIATE_COMMUTE -> 0
        BuyingUrgency.FLEXIBLE_MONTH -> (currentOnRoadInr * 0.015).roundToInt().coerceAtMost(25000)
        BuyingUrgency.NEXT_QUARTER -> (currentOnRoadInr * 0.025).roundToInt().coerceAtMost(40000)
    }
    val projectedTargetOnRoadInr = (currentOnRoadInr - estimatedExtraSchemeInr).coerceAtLeast(0)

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
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = Gold)
                Text(
                    text = "Deal Timing & Scheme Window",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Active Quote Discount: ₹${inrFormat.format(currentDiscountInr)}",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BuyingUrgency.entries.forEach { option ->
                    FilterChip(
                        selected = urgency == option,
                        onClick = { urgency = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TimingSummaryRow("Current On-Road Quote", "₹${inrFormat.format(currentOnRoadInr)}", Color.White)
                    TimingSummaryRow(
                        label = "Est. Additional Window Upside",
                        value = if (estimatedExtraSchemeInr > 0) "-₹${inrFormat.format(estimatedExtraSchemeInr)}" else "₹0 (Book Ready VIN)",
                        valueColor = Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    TimingSummaryRow("Potential Target On-Road", "₹${inrFormat.format(projectedTargetOnRoadInr)}", Gold)
                    Text(
                        text = urgency.tip,
                        color = Color(0xFF90CAF9),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, Color.Gray),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Keep Watching", color = Color.White)
                }
                Button(
                    onClick = onLockCurrentDeal,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Lock This Quote", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TimingSummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
