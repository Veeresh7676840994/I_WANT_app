package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockClock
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

private enum class BookingVehicleSegment(
    val label: String,
    val standardTokenInr: Int,
    val refundTimelineDays: Int,
) {
    TWO_WHEELER("Scooter / Motorcycle (100cc–350cc)", 2000, 7),
    MASS_CAR("Hatchback / Compact SUV (Under ₹15L)", 11000, 10),
    PREMIUM_EV_SUV("Mid-Size SUV / EV (Above ₹15L)", 25000, 14),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingTokenProtectionSheet(
    vehicleTitle: String,
    dealershipName: String,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var segment by remember { mutableStateOf(BookingVehicleSegment.MASS_CAR) }
    var paidViaDigitalMode by remember { mutableStateOf(true) }
    var writtenRefundClauseSigned by remember { mutableStateOf(true) }

    val allowableDeductionInr = if (writtenRefundClauseSigned) 0 else 1000
    val guaranteedRefundInr = (segment.standardTokenInr - allowableDeductionInr).coerceAtLeast(0)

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
                Icon(Icons.Rounded.LockClock, contentDescription = null, tint = Gold)
                Text(
                    text = "Booking Token & Refund Shield",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle at $dealershipName • Verify booking amount & refund terms before paying:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BookingVehicleSegment.entries.forEach { option ->
                    FilterChip(
                        selected = segment == option,
                        onClick = { segment = option },
                        label = {
                            Text(
                                text = "${option.label} • ₹${inrFormat.format(option.standardTokenInr)}",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pay via UPI / Card / NEFT to Dealer A/C", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Avoid cash or personal executive UPI IDs for instant audit trail", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = paidViaDigitalMode,
                    onCheckedChange = { paidViaDigitalMode = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("\"100% Refundable Before Invoicing\" on Docket", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Written note on Order Booking Form (OBF) prevents ₹1,000+ cancellation cuts", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = writtenRefundClauseSigned,
                    onCheckedChange = { writtenRefundClauseSigned = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BookingSummaryRow("Standard OEM Booking Token", "₹${inrFormat.format(segment.standardTokenInr)}", Gold)
                    BookingSummaryRow("Guaranteed Pre-Invoice Refund", "₹${inrFormat.format(guaranteedRefundInr)}", Color(0xFF66BB6A))
                    BookingSummaryRow("Standard Bank Refund Window", "${segment.refundTimelineDays} Working Days", Color(0xFF90CAF9))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = if (paidViaDigitalMode && writtenRefundClauseSigned) {
                            "Safe to book: Demand GST receipt & Order Booking Form (OBF) number immediately."
                        } else {
                            "Warning: Pay only to the dealership's official company account with a written refund clause."
                        },
                        color = if (paidViaDigitalMode && writtenRefundClauseSigned) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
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

@Composable
private fun BookingSummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
