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
import androidx.compose.runtime.mutableIntStateOf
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

private enum class NewPdiVehicleCategory(
    val label: String,
    val maxAcceptableOdoKm: Int,
    val inspectionGuidance: String,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (Bike / Scooter)",
        maxAcceptableOdoKm = 15,
        inspectionGuidance = "Inspect in natural daylight before Vahan registration: verify chassis/engine stamp, tyre DOT manufacture week/year, switchgear, fork seals, battery terminals & both keys.",
    ),
    CAR_SUV_EV(
        label = "Car / SUV / EV",
        maxAcceptableOdoKm = 50,
        inspectionGuidance = "Decode 17-character VIN manufacturing month/year before RTO allotment: check all 5 tyre DOT codes, uniform panel gaps, paint shade in sunlight, AC cooling & warning-light self-test.",
    ),
}

private data class NewPdiAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val passed: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewVehiclePdiInvoiceBottomSheet(
    vehicleTitle: String = "New Vehicle PDI & Invoice Auditor (BLR)",
    defaultExShowroomInr: Int = 1180000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var category by remember { mutableStateOf(NewPdiVehicleCategory.CAR_SUV_EV) }
    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var handlingAndForcedPackInput by remember { mutableStateOf("18500") }
    var dealerInsuranceMarkupInput by remember { mutableStateOf("14000") }
    var odometerKm by remember { mutableIntStateOf(14) }
    var inspectBeforeRtoRegistration by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                NewPdiAuditCheckItem(
                    id = "pdi_vin_dot_odo",
                    title = "Verify 17-Char VIN Month/Year, Tyre DOT Codes & Odometer (<50 km)",
                    detail = "Reject old stockyard units (>6 months) or mismatched spare-tyre DOT codes before registration",
                    passed = true,
                ),
                NewPdiAuditCheckItem(
                    id = "pdi_paint_glass_electronics",
                    title = "Daylight Paint/Panel Gap Check, All Glass Etchings, Lights, AC & Infotainment",
                    detail = "Test every window, seatbelt, camera/sensor & confirm warning lamps clear on ignition",
                    passed = true,
                ),
                NewPdiAuditCheckItem(
                    id = "pdi_invoice_form21_22_tcs",
                    title = "Audit Tax Invoice, Form 21, Form 22, 1% TCS Credit (If >₹10L) & Both Keys",
                    detail = "Strike off illegal handling fees & verify TCS reflects against your PAN in Form 26AS/AIS",
                    passed = false,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(30000)
    val handlingAndPackInr = (handlingAndForcedPackInput.toIntOrNull() ?: 18500).coerceAtLeast(0)
    val insuranceMarkupInr = (dealerInsuranceMarkupInput.toIntOrNull() ?: 14000).coerceAtLeast(0)

    val statutoryTcsInr = if (exShowroomInr > 1000000) {
        (exShowroomInr * 0.01).roundToInt()
    } else {
        0
    }
    val negotiableSavingsInr = handlingAndPackInr + insuranceMarkupInr
    val odoAcceptable = odometerKm <= category.maxAcceptableOdoKm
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
                        text = "New Vehicle PDI & Invoice Audit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$passedCount / ${checklist.size} Passed",
                    color = if (passedCount == checklist.size && odoAcceptable) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Pre-registration VIN/odometer audit, 1% TCS check & dealer fee trim:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NewPdiVehicleCategory.entries.forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text(item.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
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
                    value = handlingAndForcedPackInput,
                    onValueChange = { handlingAndForcedPackInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Handling/Pack (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(0.95f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = dealerInsuranceMarkupInput,
                    onValueChange = { dealerInsuranceMarkupInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Ins. Markup (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(0.95f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Odometer:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                listOf(8, 14, 38, 95).forEach { km ->
                    FilterChip(
                        selected = odometerKm == km,
                        onClick = { odometerKm = km },
                        label = { Text("$km km", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Physical PDI Completed Before Vahan RC Registration", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Never release full registration sign-off before inspecting assigned chassis", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = inspectBeforeRtoRegistration,
                    onCheckedChange = { inspectBeforeRtoRegistration = it },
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
                        label = "Recoverable Dealer Invoice Savings",
                        value = "₹${inrFormat.format(negotiableSavingsInr)} (Handling + Ins. Diff)",
                        valueColor = Gold,
                    )
                    PdiMetricRow(
                        label = "Statutory 1% TCS (>₹10L) & Odometer Gate",
                        value = "${if (statutoryTcsInr > 0) "TCS ₹${inrFormat.format(statutoryTcsInr)}" else "No TCS"} • ${if (odoAcceptable) "$odometerKm km OK" else "$odometerKm km Flag"}",
                        valueColor = if (odoAcceptable && inspectBeforeRtoRegistration) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = category.inspectionGuidance,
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
                        savingsFormatted = inrFormat.format(negotiableSavingsInr),
                        tcsFormatted = inrFormat.format(statutoryTcsInr),
                        odometerKm = odometerKm,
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
    savingsFormatted: String,
    tcsFormatted: String,
    odometerKm: Int,
) {
    val summary = """
        I WANT — New Vehicle PDI & Dealer Invoice Audit
        Vehicle: $vehicleTitle | Ex-Showroom: ₹$exShowroomFormatted | Odometer: $odometerKm km
        Recoverable Dealer Fee/Insurance Savings: ₹$savingsFormatted | 1% TCS Credit: ₹$tcsFormatted
        Rule: Complete daylight VIN, tyre DOT & paint inspection before Vahan RTO registration sign-off.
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
