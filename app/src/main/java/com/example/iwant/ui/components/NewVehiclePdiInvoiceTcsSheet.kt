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
import androidx.compose.material.icons.rounded.FactCheck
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
import kotlin.math.roundToInt

private enum class NewDeliveryVehicleSegment(
    val label: String,
    val defaultExShowroomInr: String,
    val maxAcceptablePdiOdoKm: Int,
    val segmentPdiNote: String,
) {
    TWO_WHEELER(
        label = "New Two-Wheeler (Bike / Scooter)",
        defaultExShowroomInr = "118000",
        maxAcceptablePdiOdoKm = 25,
        segmentPdiNote = "Verify VIN manufacturing month/year on frame neck, check fork seals, disc rotors, switchgear, battery resting voltage & ensure zero dealer handling fee.",
    ),
    PRIVATE_CAR_SUV(
        label = "New Car / SUV (LMV)",
        defaultExShowroomInr = "1280000",
        maxAcceptablePdiOdoKm = 75,
        segmentPdiNote = "Inspect VIN manufacture code, window glass Etching dates, tyre DOT 4-digit week/year, uniform panel gaps, underbody/sill scrapes & all ADAS/infotainment sensors BEFORE Form 20.",
    ),
}

private data class TcsPdiAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewVehiclePdiInvoiceTcsBottomSheet(
    vehicleTitle: String = "New Vehicle PDI, Invoice & TCS Guard",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleSegment by remember { mutableStateOf(NewDeliveryVehicleSegment.PRIVATE_CAR_SUV) }
    var exShowroomInput by remember { mutableStateOf(vehicleSegment.defaultExShowroomInr) }
    var dealerHandlingInput by remember { mutableStateOf("6500") }
    var insuranceQuoteDeltaInput by remember { mutableStateOf("14000") }
    var pdiOdometerKmInput by remember { mutableStateOf("28") }
    var holdForm20UntilPdiPass by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                TcsPdiAuditCheckItem(
                    id = "pdi_vin_glass_tyre_odo",
                    title = "Decode Chassis VIN Month/Year, Match Tyre DOT Codes & Confirm Low PDI Odometer",
                    detail = "Reject display/demo units or vehicles with mismatched glass/tyre dates unless discounted in writing",
                    verified = true,
                ),
                TcsPdiAuditCheckItem(
                    id = "pdi_strip_handling_and_ins_match",
                    title = "Remove Illegal Dealer Handling/Logistics Fee & Match External Insurance Quote",
                    detail = "Transport/handling charges above ex-showroom + statutory RTO/FASTag/HSRP fees are unauthorized",
                    verified = true,
                ),
                TcsPdiAuditCheckItem(
                    id = "pdi_tcs_pan_form26as_gate",
                    title = "Verify Buyer PAN on Tax Invoice so 1% TCS (>₹10L) Credits to Form 26AS / AIS",
                    detail = "1% TCS is an adjustable income-tax credit—not a sunk expense—when linked to your PAN",
                    verified = false,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: 1280000).coerceAtLeast(35000)
    val dealerHandlingFeeInr = (dealerHandlingInput.toIntOrNull() ?: 6500).coerceAtLeast(0)
    val insuranceMarkupDeltaInr = (insuranceQuoteDeltaInput.toIntOrNull() ?: 14000).coerceAtLeast(0)
    val pdiOdometerKm = (pdiOdometerKmInput.toIntOrNull() ?: 28).coerceAtLeast(0)

    val tcsApplicable = exShowroomInr > 1000000
    val recoverableTcsCreditInr = if (tcsApplicable) (exShowroomInr * 0.01).roundToInt() else 0
    val immediateQuoteSavingsInr = dealerHandlingFeeInr + insuranceMarkupDeltaInr
    val odometerWithinLimit = pdiOdometerKm <= vehicleSegment.maxAcceptablePdiOdoKm
    val verifiedCount = checklist.count { it.verified }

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
                    Icon(Icons.Rounded.FactCheck, contentDescription = null, tint = Gold)
                    Text(
                        text = "New Vehicle PDI & Invoice Audit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (holdForm20UntilPdiPass && odometerWithinLimit) "PDI GATE OK" else "INSPECT FIRST",
                    color = if (holdForm20UntilPdiPass && odometerWithinLimit) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Pre-Form 20 yard PDI, dealer fee strip & 1% TCS (>₹10L) credit audit:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NewDeliveryVehicleSegment.entries.forEach { segment ->
                    FilterChip(
                        selected = vehicleSegment == segment,
                        onClick = {
                            vehicleSegment = segment
                            exShowroomInput = segment.defaultExShowroomInr
                        },
                        label = { Text(segment.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = exShowroomInput,
                    onValueChange = { exShowroomInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Ex-Showroom (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = pdiOdometerKmInput,
                    onValueChange = { pdiOdometerKmInput = it.filter(Char::isDigit).take(4) },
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
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dealerHandlingInput,
                    onValueChange = { dealerHandlingInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Handling Fee (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = insuranceQuoteDeltaInput,
                    onValueChange = { insuranceQuoteDeltaInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Ins. Markup (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hold Form 20 RTO Registration Until Physical Yard PDI Passes", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Once Form 20 & KA tax are paid on Vahan, chassis number cannot be swapped", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = holdForm20UntilPdiPass,
                    onCheckedChange = { holdForm20UntilPdiPass = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 155.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.verified) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.verified,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(verified = checked) else it }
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
                        label = "Proforma Fee Strip + Claimable 1% TCS Credit",
                        value = "Save ₹${inrFormat.format(immediateQuoteSavingsInr)} • TCS Credit ₹${inrFormat.format(recoverableTcsCreditInr)}",
                        valueColor = Gold,
                    )
                    PdiMetricRow(
                        label = "PDI Odometer Gate (≤${vehicleSegment.maxAcceptablePdiOdoKm} km) & Checklist",
                        value = "${inrFormat.format(pdiOdometerKm)} km (${if (odometerWithinLimit) "Normal Transit" else "Flag High Odo"}) • $verifiedCount/${checklist.size}",
                        valueColor = if (odometerWithinLimit && holdForm20UntilPdiPass) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = vehicleSegment.segmentPdiNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    sharePdiInvoiceAudit(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        exShowroomFormatted = inrFormat.format(exShowroomInr),
                        quoteSavingsFormatted = inrFormat.format(immediateQuoteSavingsInr),
                        tcsCreditFormatted = inrFormat.format(recoverableTcsCreditInr),
                        pdiOdoKm = pdiOdometerKm,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share PDI & Invoice Audit", color = Gold, fontWeight = FontWeight.Bold)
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

private fun sharePdiInvoiceAudit(
    context: Context,
    vehicleTitle: String,
    exShowroomFormatted: String,
    quoteSavingsFormatted: String,
    tcsCreditFormatted: String,
    pdiOdoKm: Int,
) {
    val summary = """
        I WANT — New Vehicle PDI, Dealer Invoice & 1% TCS Audit
        Vehicle: $vehicleTitle | Ex-Showroom: ₹$exShowroomFormatted | PDI Odometer: $pdiOdoKm km
        Immediate Quote Savings (Handling + Insurance Match): ₹$quoteSavingsFormatted | Claimable 1% TCS Credit: ₹$tcsCreditFormatted
        Checklist: Complete physical yard PDI & VIN/DOT check BEFORE signing Form 20 RTO registration.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share PDI & Invoice Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
