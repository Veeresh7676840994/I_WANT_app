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
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

private enum class PdiVehicleCategory(
    val label: String,
    val pdiGuidance: String,
) {
    TWO_WHEELER_PDI(
        label = "Two-Wheeler PDI (Bike / Scooter)",
        pdiGuidance = "Inspect in daylight before Form 20 registration: verify VIN/engine stamping, tyre DOT week/year, switchgear, fork seals, battery voltage, 2 keys & toolkit.",
    ),
    CAR_SUV_PDI(
        label = "Car / SUV PDI (LMV)",
        pdiGuidance = "Inspect in daylight before RTO registration: check VIN manufacturing month, panel gaps & paint uniformity, glass date codes, tyre DOT codes, AC/infotainment & underbody.",
    ),
}

private data class PdiGuardCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val passed: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreDeliveryInspectionGuardBottomSheet(
    vehicleTitle: String = "PDI & Dealer Invoice Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var category by remember { mutableStateOf(PdiVehicleCategory.CAR_SUV_PDI) }
    var odometerDeliveryKmInput by remember { mutableStateOf("28") }
    var dealerInsuranceQuoteInput by remember { mutableStateOf("54000") }
    var outsideInsuranceQuoteInput by remember { mutableStateOf("36500") }
    var handlingOrAccessoryPaddingInput by remember { mutableStateOf("14500") }
    var holdRegistrationUntilPdi by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                PdiGuardCheckItem(
                    id = "pdi_vin_dot_odo",
                    title = "Decode VIN Manufacturing Month, Tyre DOT Date & Delivery Odometer",
                    detail = "Confirm tyres & battery match vehicle build period and odometer is within normal transit range",
                    passed = true,
                ),
                PdiGuardCheckItem(
                    id = "pdi_paint_glass_elec",
                    title = "Daylight Paint/Panel Gap Check, Glass Codes, Lights, AC & Infotainment",
                    detail = "Spot transit repaints, mismatched glass dates, warning lamps, or fluid leaks before sign-off",
                    passed = true,
                ),
                PdiGuardCheckItem(
                    id = "pdi_docs_kit_invoice",
                    title = "Verify Form 21/22, Tax Receipt, HSRP Fitment, Spare Key & Itemized Bill",
                    detail = "Remove unapproved handling fees, bloated dealer insurance & forced accessory packs",
                    passed = false,
                ),
            ),
        )
    }

    val deliveryOdoKm = (odometerDeliveryKmInput.toIntOrNull() ?: 28).coerceAtLeast(0)
    val dealerInsInr = (dealerInsuranceQuoteInput.toIntOrNull() ?: 54000).coerceAtLeast(0)
    val outsideInsInr = (outsideInsuranceQuoteInput.toIntOrNull() ?: 36500).coerceAtLeast(0)
    val paddingInr = (handlingOrAccessoryPaddingInput.toIntOrNull() ?: 14500).coerceAtLeast(0)

    val insuranceDeltaInr = (dealerInsInr - outsideInsInr).coerceAtLeast(0)
    val totalNegotiableSavingsInr = insuranceDeltaInr + paddingInr
    val highOdoFlag = deliveryOdoKm > 80
    val passedCount = checklist.count { it.passed }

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
                ) {
                    Icon(Icons.AutoMirrored.Rounded.FactCheck, contentDescription = null, tint = Gold)
                    Text(
                        text = "PDI & Dealer Invoice Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$passedCount / ${checklist.size} Passed",
                    color = if (passedCount == checklist.size) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Pre-registration physical audit & on-road quote savings check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PdiVehicleCategory.entries.forEach { option ->
                    FilterChip(
                        selected = category == option,
                        onClick = { category = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = odometerDeliveryKmInput,
                    onValueChange = { odometerDeliveryKmInput = it.filter(Char::isDigit).take(4) },
                    label = { Text("PDI Odo (km)") },
                    singleLine = true,
                    modifier = Modifier.weight(0.9f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = dealerInsuranceQuoteInput,
                    onValueChange = { dealerInsuranceQuoteInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("Dealer Ins (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.05f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = outsideInsuranceQuoteInput,
                    onValueChange = { outsideInsuranceQuoteInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("Direct Ins (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.05f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            OutlinedTextField(
                value = handlingOrAccessoryPaddingInput,
                onValueChange = { handlingOrAccessoryPaddingInput = it.filter(Char::isDigit).take(6) },
                label = { Text("Handling / Logistics / Unwanted Accessory Charges (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hold RTO Registration Until Physical PDI Passes", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Never allow Vahan registration on a unit you haven't physically inspected", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = holdRegistrationUntilPdi,
                    onCheckedChange = { holdRegistrationUntilPdi = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 160.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.passed) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.passed,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(passed = checked) else it }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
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
                    PdiMetricRow(
                        label = "Negotiable On-Road Quote Savings",
                        value = "₹${inrFormat.format(totalNegotiableSavingsInr)} (Ins: ₹${inrFormat.format(insuranceDeltaInr)} + Fees: ₹${inrFormat.format(paddingInr)})",
                        valueColor = Color(0xFF66BB6A),
                    )
                    PdiMetricRow(
                        label = "Delivery Odometer & Registration Gate",
                        value = if (highOdoFlag) {
                            "${deliveryOdoKm} km — Question High Pre-Delivery Run"
                        } else {
                            "${deliveryOdoKm} km Normal • ${if (holdRegistrationUntilPdi) "PDI-Before-RTO Locked" else "Confirm PDI First"}"
                        },
                        valueColor = if (highOdoFlag) Color(0xFFFFB74D) else Gold,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = category.pdiGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    sharePdiAuditSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        odoKm = deliveryOdoKm,
                        savingsFormatted = inrFormat.format(totalNegotiableSavingsInr),
                        passedCount = passedCount,
                        totalCount = checklist.size,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share PDI & Quote Audit", color = Gold, fontWeight = FontWeight.Bold)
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
private fun PdiMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun sharePdiAuditSummary(
    context: Context,
    vehicleTitle: String,
    odoKm: Int,
    savingsFormatted: String,
    passedCount: Int,
    totalCount: Int,
) {
    val summary = """
        I WANT — Pre-Delivery Inspection (PDI) & Invoice Audit
        Vehicle: $vehicleTitle | Delivery Odometer: $odoKm km | Checks Passed: $passedCount/$totalCount
        Potential On-Road Quote Savings (Insurance Delta + Extra Charges): ₹$savingsFormatted
        Rule: Complete physical PDI in daylight before authorizing Vahan RTO registration.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share PDI Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
