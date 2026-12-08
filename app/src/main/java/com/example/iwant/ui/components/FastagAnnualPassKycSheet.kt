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
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Toll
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

private enum class FastagVehicleEligibility(
    val label: String,
    val eligibleForAnnualPass: Boolean,
    val eligibilityGuidance: String,
) {
    PRIVATE_CAR_JEEP_VAN(
        label = "Private Non-Commercial Car / Jeep / Van (Eligible)",
        eligibleForAnnualPass = true,
        eligibilityGuidance = "Eligible for the FY 2026-27 NHAI Annual Pass at ₹3,075 (12 months or 200 NH/NE crossings, whichever is earlier); each unidirectional plaza crossing counts as 1 trip (closed-loop entry+exit = 1 trip).",
    ),
    COMMERCIAL_OR_CHASSIS_ONLY(
        label = "Commercial Vehicle / Chassis-Only Tag (Ineligible)",
        eligibleForAnnualPass = false,
        eligibilityGuidance = "Commercial yellow-board vehicles, chassis-only tags (missing permanent VRN) & blacklisted tags are ineligible; use standard wallet auto-recharge and update VRN with your issuer bank.",
    ),
    TWO_WHEELER_NH_EXEMPT(
        label = "Two-Wheeler (National Highway Toll-Exempt)",
        eligibleForAnnualPass = false,
        eligibilityGuidance = "Two-wheelers are exempt from National Highway user fees (₹0) and do not require FASTag or an Annual Toll Pass; check local concessionaire rules on select private corridors.",
    ),
}

private data class AnnualPassFastagCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FastagAnnualPassKycBottomSheet(
    vehicleTitle: String = "FASTag KYV & Annual Pass Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    val annualPassFeeInr = 3075 // FY 2026-27 NHAI Annual Toll Pass rate
    val maxPassCrossings = 200

    var vehicleEligibility by remember { mutableStateOf(FastagVehicleEligibility.PRIVATE_CAR_JEEP_VAN) }
    var annualNhCrossingsInput by remember { mutableStateOf("90") }
    var avgTollPerCrossingInput by remember { mutableStateOf("95") }
    var vrnAndWindshieldVerified by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                AnnualPassFastagCheckItem(
                    id = "ft_vrn_windshield_kyv",
                    title = "Confirm Permanent VRN Mapping, Bank KYC & Windshield Affixation",
                    detail = "Hand-held tags, chassis-only tags & blacklisted tags fail Annual Pass checks & incur 2x cash penalty",
                    verified = true,
                ),
                AnnualPassFastagCheckItem(
                    id = "ft_nh_vs_sh_wallet",
                    title = "Keep Positive Regular Wallet Balance for State Highways (SH) & NICE Road",
                    detail = "Annual Pass covers NHAI NH/NE plazas only; SH plazas & parking deduct normal wallet balance",
                    verified = true,
                ),
                AnnualPassFastagCheckItem(
                    id = "ft_close_on_resale",
                    title = "Deactivate & Close FASTag Before Selling Vehicle (Pass Is Non-Transferable)",
                    detail = "Annual Pass is permanently locked to the original VRN and cannot be transferred to another car",
                    verified = false,
                ),
            ),
        )
    }

    val annualCrossings = (annualNhCrossingsInput.toIntOrNull() ?: 90).coerceIn(0, 600)
    val avgTollInr = (avgTollPerCrossingInput.toIntOrNull() ?: 95).coerceIn(10, 1000)

    val regularPayAsYouGoSpendInr = annualCrossings * avgTollInr
    val coveredPassCrossings = annualCrossings.coerceAtMost(maxPassCrossings)
    val overflowCrossings = (annualCrossings - maxPassCrossings).coerceAtLeast(0)
    val effectiveAnnualPassCostInr = annualPassFeeInr + (overflowCrossings * avgTollInr)
    val netAnnualSavingsInr = if (vehicleEligibility.eligibleForAnnualPass) {
        regularPayAsYouGoSpendInr - effectiveAnnualPassCostInr
    } else {
        0
    }
    val breakEvenCrossings = ((annualPassFeeInr.toDouble() / avgTollInr.toDouble())).roundToInt().coerceAtLeast(1)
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
                    Icon(Icons.Rounded.Toll, contentDescription = null, tint = Gold)
                    Text(
                        text = "FASTag & Annual Pass Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (vehicleEligibility.eligibleForAnnualPass && netAnnualSavingsInr > 0) {
                        "SAVE ₹${inrFormat.format(netAnnualSavingsInr)}"
                    } else if (vehicleEligibility.eligibleForAnnualPass) {
                        "PAY-PER-TRIP"
                    } else {
                        "STANDARD TAG"
                    },
                    color = if (vehicleEligibility.eligibleForAnnualPass && netAnnualSavingsInr > 0) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • NHAI ₹3,075 Annual Pass (200 crossings / 1 yr) break-even & KYV check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FastagVehicleEligibility.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleEligibility == option,
                        onClick = { vehicleEligibility = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            if (vehicleEligibility.eligibleForAnnualPass) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = annualNhCrossingsInput,
                        onValueChange = { annualNhCrossingsInput = it.filter(Char::isDigit).take(4) },
                        label = { Text("NH Crossings / Yr") },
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
                        value = avgTollPerCrossingInput,
                        onValueChange = { avgTollPerCrossingInput = it.filter(Char::isDigit).take(4) },
                        label = { Text("Avg Toll / Trip (₹)") },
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
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Active VRN-Linked FASTag Affixed on Windscreen (No Blacklist)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Activate Annual Pass strictly via official Rajmargyatra app or NHAI portal", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = vrnAndWindshieldVerified,
                    onCheckedChange = { vrnAndWindshieldVerified = it },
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
                    FastagMetricRow(
                        label = "Annual Pass (₹3,075 / 200 Trips) vs. Regular Toll",
                        value = if (vehicleEligibility.eligibleForAnnualPass) {
                            "₹${inrFormat.format(effectiveAnnualPassCostInr)} Pass vs. ₹${inrFormat.format(regularPayAsYouGoSpendInr)} Regular"
                        } else if (vehicleEligibility == FastagVehicleEligibility.TWO_WHEELER_NH_EXEMPT) {
                            "₹0 NH Toll (Two-Wheeler Exempt)"
                        } else {
                            "Ineligible for Annual Pass — Regular Wallet"
                        },
                        valueColor = Gold,
                    )
                    FastagMetricRow(
                        label = "Break-Even Threshold & Tag Readiness",
                        value = if (vehicleEligibility.eligibleForAnnualPass) {
                            "Break-Even: $breakEvenCrossings Trips ($coveredPassCrossings/200 used) • $verifiedCount/${checklist.size}"
                        } else {
                            "$verifiedCount/${checklist.size} KYV & Tag Checks Ready"
                        },
                        valueColor = if (vrnAndWindshieldVerified) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = vehicleEligibility.eligibilityGuidance,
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
                    onClick = { openNhaiAnnualPassPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("NHAI Annual Pass", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareFastagAuditSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            crossings = annualCrossings,
                            regularSpendFormatted = inrFormat.format(regularPayAsYouGoSpendInr),
                            passCostFormatted = inrFormat.format(effectiveAnnualPassCostInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Toll Audit", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun FastagMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openNhaiAnnualPassPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://rajmargyatra.nhai.gov.in/annual-pass"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open NHAI Annual Pass portal", Toast.LENGTH_SHORT).show()
    }
}

private fun shareFastagAuditSummary(
    context: Context,
    vehicleTitle: String,
    crossings: Int,
    regularSpendFormatted: String,
    passCostFormatted: String,
) {
    val summary = """
        I WANT — FASTag KYV & NHAI Annual Toll Pass Audit (FY 2026-27)
        Vehicle: $vehicleTitle | Est. NH Crossings/Yr: $crossings
        Regular Pay-Per-Trip Spend: ₹$regularSpendFormatted vs. NHAI Annual Pass (₹3,075 / 200 trips): ₹$passCostFormatted
        Checklist: Verify VRN-linked windshield FASTag, maintain wallet balance for State Highways & close tag before resale.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share FASTag Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
