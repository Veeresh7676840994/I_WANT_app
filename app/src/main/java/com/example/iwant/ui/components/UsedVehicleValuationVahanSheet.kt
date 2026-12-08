package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PriceCheck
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

private enum class UsedValuationVehicleCategory(
    val label: String,
    val defaultExShowroomInr: String,
    val expectedAnnualKm: Int,
) {
    TWO_WHEELER("Used Two-Wheeler", "105000", 8500),
    PRIVATE_CAR_LMV("Used Car / SUV", "980000", 11500),
}

private enum class VahanOwnerSerialTier(
    val label: String,
    val valuationMultiplier: Double,
    val ownerGuidance: String,
) {
    FIRST_OWNER_VERIFIED(
        label = "1st Owner (Verified on Vahan)",
        valuationMultiplier = 1.00,
        ownerGuidance = "Single-owner vehicles with continuous OEM service bills command 5%–15% higher resale value; confirm Owner Serial = 1 directly on Vahan rather than relying on verbal claims.",
    ),
    SECOND_OWNER(
        label = "2nd Owner (Serial 2 on Vahan)",
        valuationMultiplier = 0.91,
        ownerGuidance = "Apply an ~8%–10% multi-owner adjustment against 1st-owner quotes and inspect both transfer dates and service intervals for gaps.",
    ),
    THIRD_PLUS_OWNER(
        label = "3rd+ Owner (Serial ≥ 3 on Vahan)",
        valuationMultiplier = 0.82,
        ownerGuidance = "Three or more owners within a short span warrants an ~15%–20% discount and a thorough check for commercial history, accident repairs, or repeated flip transfers.",
    ),
}

private data class UsedValuationAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsedVehicleValuationVahanBottomSheet(
    vehicleTitle: String = "Used Vehicle Valuation & Vahan Audit",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleCategory by remember { mutableStateOf(UsedValuationVehicleCategory.PRIVATE_CAR_LMV) }
    var ownerSerial by remember { mutableStateOf(VahanOwnerSerialTier.FIRST_OWNER_VERIFIED) }
    var originalExShowroomInput by remember { mutableStateOf(vehicleCategory.defaultExShowroomInr) }
    var vehicleAgeYears by remember { mutableIntStateOf(4) }
    var odometerKmInput by remember { mutableStateOf("42000") }
    var vahanStatusClean by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                UsedValuationAuditCheckItem(
                    id = "used_vahan_status_owner",
                    title = "Verify Vahan RC Status (ACTIVE, Not Blacklisted/Suspended) & True Owner Serial",
                    detail = "Run Vahan / mParivahan check BEFORE paying any token advance to rule out theft, court or tax holds",
                    verified = true,
                ),
                UsedValuationAuditCheckItem(
                    id = "used_chassis_engine_stamp",
                    title = "Match Physical Stamped Chassis & Engine Numbers With RC & Vahan in Daylight",
                    detail = "Guards against cloned plates or tampered chassis plates; confirm hypothecation is cleared or NOC ready",
                    verified = true,
                ),
                UsedValuationAuditCheckItem(
                    id = "used_odo_ncb_flood_check",
                    title = "Cross-Check Odometer vs. Service Invoices, Past Insurance NCB & Flood/Paint Marks",
                    detail = "Sudden NCB reset to 0% hints at past Own-Damage claims; check seat rails & seatbelt roots for silt",
                    verified = false,
                ),
            ),
        )
    }

    val exShowroomInr = (originalExShowroomInput.toIntOrNull() ?: 980000).coerceAtLeast(25000)
    val odometerKm = (odometerKmInput.toIntOrNull() ?: 42000).coerceAtLeast(0)

    val ageRetentionFactor = when (vehicleAgeYears) {
        1 -> 0.80
        2 -> 0.71
        3 -> 0.63
        4 -> 0.55
        5 -> 0.48
        6 -> 0.42
        7 -> 0.37
        8 -> 0.33
        else -> 0.27
    }
    val expectedKmForAge = vehicleAgeYears * vehicleCategory.expectedAnnualKm
    val excessKm = (odometerKm - expectedKmForAge).coerceAtLeast(0)
    val highMileagePenaltyFactor = (1.0 - ((excessKm / 10000.0) * 0.025)).coerceIn(0.82, 1.0)

    val fairMarketMidInr = (exShowroomInr * ageRetentionFactor * ownerSerial.valuationMultiplier * highMileagePenaltyFactor).roundToInt()
    val fairRangeLowInr = (fairMarketMidInr * 0.94).roundToInt()
    val fairRangeHighInr = (fairMarketMidInr * 1.05).roundToInt()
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
                    Icon(Icons.Rounded.PriceCheck, contentDescription = null, tint = Gold)
                    Text(
                        text = "Used Valuation & Vahan Audit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (vahanStatusClean) "VAHAN ACTIVE" else "HOLD TOKEN",
                    color = if (vahanStatusClean) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Fair market band, owner serial impact & Vahan blacklist pre-check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UsedValuationVehicleCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = vehicleCategory == cat,
                        onClick = {
                            vehicleCategory = cat
                            originalExShowroomInput = cat.defaultExShowroomInr
                        },
                        label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                VahanOwnerSerialTier.entries.forEach { tier ->
                    FilterChip(
                        selected = ownerSerial == tier,
                        onClick = { ownerSerial = tier },
                        label = { Text(tier.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = originalExShowroomInput,
                    onValueChange = { originalExShowroomInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Orig. Ex-Showroom (₹)") },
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
                    value = odometerKmInput,
                    onValueChange = { odometerKmInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Odometer (km)") },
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
                Text("Age:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                listOf(2, 4, 6, 8, 10).forEach { yrs ->
                    FilterChip(
                        selected = vehicleAgeYears == yrs,
                        onClick = { vehicleAgeYears = yrs },
                        label = { Text("${yrs}y", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vahan RC Verified ACTIVE (No Blacklist, Court Hold or Unpaid Dues)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Never pay a token deposit before confirming Vahan RC status & chassis stamp", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = vahanStatusClean,
                    onCheckedChange = { vahanStatusClean = it },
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
                    UsedValuationMetricRow(
                        label = "Fair Bengaluru Market Band ($vehicleAgeYears Yr • ${inrFormat.format(odometerKm)} km)",
                        value = "₹${inrFormat.format(fairRangeLowInr)} – ₹${inrFormat.format(fairRangeHighInr)}",
                        valueColor = Gold,
                    )
                    UsedValuationMetricRow(
                        label = "Pre-Token Vahan & Physical Audit Gate",
                        value = if (vahanStatusClean) {
                            "Clear to Negotiate ($verifiedCount/${checklist.size} checks verified)"
                        } else {
                            "Do Not Pay Advance Until Vahan Flags Clear"
                        },
                        valueColor = if (vahanStatusClean) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = ownerSerial.ownerGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { openVahanKnowYourVehiclePortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Vahan RC Check", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareUsedValuationAudit(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            ageYears = vehicleAgeYears,
                            odometerFormatted = inrFormat.format(odometerKm),
                            lowRangeFormatted = inrFormat.format(fairRangeLowInr),
                            highRangeFormatted = inrFormat.format(fairRangeHighInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Valuation", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun UsedValuationMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openVahanKnowYourVehiclePortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/nrservices/faces/user/citizen/citizenlogin.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareUsedValuationAudit(
    context: Context,
    vehicleTitle: String,
    ageYears: Int,
    odometerFormatted: String,
    lowRangeFormatted: String,
    highRangeFormatted: String,
) {
    val summary = """
        I WANT — Used Vehicle Valuation & Vahan Blacklist Audit
        Vehicle: $vehicleTitle | Age: $ageYears Yrs | Odometer: $odometerFormatted km
        Fair Bengaluru Market Band: ₹$lowRangeFormatted – ₹$highRangeFormatted
        Checklist: Verify Vahan RC ACTIVE status & owner serial, match physical chassis stamp, check hypothecation & NCB history.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Used Vehicle Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
