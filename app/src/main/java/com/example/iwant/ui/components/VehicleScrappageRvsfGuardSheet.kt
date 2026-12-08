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
import androidx.compose.material.icons.rounded.Recycling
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

private enum class GuardScrappageVehicleClass(
    val label: String,
    val defaultKerbWeightKg: String,
    val scrapRatePerKgInr: Double,
    val kaRoadTaxRebateCapPercent: Int,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (Bike / Scooter)",
        defaultKerbWeightKg = "125",
        scrapRatePerKgInr = 22.0,
        kaRoadTaxRebateCapPercent = 25,
    ),
    PRIVATE_CAR_LMV(
        label = "Private Car / SUV (LMV)",
        defaultKerbWeightKg = "1150",
        scrapRatePerKgInr = 25.0,
        kaRoadTaxRebateCapPercent = 25,
    ),
    COMMERCIAL_TRANSPORT(
        label = "Commercial / Transport Vehicle",
        defaultKerbWeightKg = "2400",
        scrapRatePerKgInr = 26.0,
        kaRoadTaxRebateCapPercent = 15,
    ),
}

private enum class GuardCertificateOfDepositPlan(
    val label: String,
    val planGuidance: String,
) {
    REDEEM_ON_NEW_VEHICLE(
        label = "Redeem Certificate of Deposit (CD) on New Vehicle Purchase",
        planGuidance = "Present the digital CD at a Bengaluru dealership for up to 25% Karnataka motor vehicle tax rebate (15% for commercial), ~5% OEM scrappage discount & waiver of new-vehicle registration fee.",
    ),
    TRADE_CD_ON_VAHAN_MARKETPLACE(
        label = "Transfer / Trade CD Digitally to Another Buyer",
        planGuidance = "A Certificate of Deposit (CD) is electronically tradable on the Parivahan Vahan portal if you are not buying a replacement vehicle immediately.",
    ),
}

private data class GuardRvsfCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleScrappageRvsfGuardBottomSheet(
    vehicleTitle: String = "Vehicle Scrappage (RVSF) & CD Guard",
    defaultReplacementExShowroomInr: Int = 1050000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleClass by remember { mutableStateOf(GuardScrappageVehicleClass.PRIVATE_CAR_LMV) }
    var cdPlan by remember { mutableStateOf(GuardCertificateOfDepositPlan.REDEEM_ON_NEW_VEHICLE) }
    var kerbWeightInput by remember { mutableStateOf(vehicleClass.defaultKerbWeightKg) }
    var replacementExShowroomInput by remember { mutableStateOf(defaultReplacementExShowroomInr.toString()) }
    var lienAndChallansCleared by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardRvsfCheckItem(
                    id = "rvsf_vscrap_booking",
                    title = "Book Pickup & Evaluation Exclusively via vscrap.parivahan.gov.in RVSF",
                    detail = "Never hand over an old vehicle to unverified scrap yards without RVSF Vahan integration",
                    ready = true,
                ),
                GuardRvsfCheckItem(
                    id = "rvsf_rc_chassis_lender_noc",
                    title = "Submit Original RC, Owner KYC, Financier NOC (If Loaned) & Clear BTP Challans",
                    detail = "RVSF verifies NCRB theft clearance, Vahan lien status & cuts out physical chassis plate",
                    ready = true,
                ),
                GuardRvsfCheckItem(
                    id = "rvsf_cvs_rc_cancel_cd",
                    title = "Download Certificate of Vehicle Scrapping (CVS) & Confirm RC 'CANCELLED' on Vahan",
                    detail = "Retain CVS + Certificate of Deposit (CD) and cancel active motor insurance for pro-rata OD refund",
                    ready = false,
                ),
            ),
        )
    }

    val kerbWeightKg = (kerbWeightInput.toIntOrNull() ?: 1150).coerceIn(60, 15000)
    val replacementExShowroomInr = (replacementExShowroomInput.toIntOrNull() ?: defaultReplacementExShowroomInr).coerceAtLeast(50000)

    val estScrapMetalPayoutInr = (kerbWeightKg * vehicleClass.scrapRatePerKgInr).roundToInt()
    val estReplacementKaTaxInr = (replacementExShowroomInr * 0.165).roundToInt()
    val estKaTaxRebateInr = (estReplacementKaTaxInr * (vehicleClass.kaRoadTaxRebateCapPercent / 100.0)).roundToInt()
    val estOemBonusInr = (replacementExShowroomInr * 0.05).roundToInt().coerceAtMost(50000)
    val totalCombinedValueInr = estScrapMetalPayoutInr + estKaTaxRebateInr + estOemBonusInr
    val readyCount = checklist.count { it.ready }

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
                    Icon(Icons.Rounded.Recycling, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "Vehicle Scrappage (RVSF) Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "${vehicleClass.kaRoadTaxRebateCapPercent}% TAX REBATE",
                    color = Color(0xFF66BB6A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • RVSF Rules 2021, Certificate of Deposit (CD) & Vahan RC cancellation:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GuardScrappageVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = {
                            vehicleClass = option
                            kerbWeightInput = option.defaultKerbWeightKg
                        },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuardCertificateOfDepositPlan.entries.forEach { plan ->
                    FilterChip(
                        selected = cdPlan == plan,
                        onClick = { cdPlan = plan },
                        label = { Text(plan.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = kerbWeightInput,
                    onValueChange = { kerbWeightInput = it.filter(Char::isDigit).take(5) },
                    label = { Text("Kerb Weight (kg)") },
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
                    value = replacementExShowroomInput,
                    onValueChange = { replacementExShowroomInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("New Vehicle Ex-Showroom (₹)") },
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hypothecation Cleared (Form 35) & Pending Challans Settled", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("RVSF requires lien-free Vahan status & zero theft/court holds before issuing CVS", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = lienAndChallansCleared,
                    onCheckedChange = { lienAndChallansCleared = it },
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
                            if (item.ready) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.ready,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(ready = checked) else it }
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
                    ScrappageMetricRow(
                        label = "Est. RVSF Scrap Payout + CD Tax/OEM Benefits",
                        value = "~₹${inrFormat.format(estScrapMetalPayoutInr)} Scrap + ~₹${inrFormat.format(estKaTaxRebateInr + estOemBonusInr)} CD",
                        valueColor = Gold,
                    )
                    ScrappageMetricRow(
                        label = "Combined Scrappage Value & Vahan RC Gate",
                        value = "~₹${inrFormat.format(totalCombinedValueInr)} ($readyCount/${checklist.size} checks ready)",
                        valueColor = if (lienAndChallansCleared) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = cdPlan.planGuidance,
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
                    onClick = { openParivahanVscrapPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Vahan Scrappage", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareScrappageSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            scrapPayoutFormatted = inrFormat.format(estScrapMetalPayoutInr),
                            cdBenefitsFormatted = inrFormat.format(estKaTaxRebateInr + estOemBonusInr),
                            totalValueFormatted = inrFormat.format(totalCombinedValueInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share RVSF Plan", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun ScrappageMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanVscrapPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vscrap.parivahan.gov.in/vehiclescrap/vahan/welcome.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Scrappage portal", Toast.LENGTH_SHORT).show()
    }
}

private fun shareScrappageSummary(
    context: Context,
    vehicleTitle: String,
    scrapPayoutFormatted: String,
    cdBenefitsFormatted: String,
    totalValueFormatted: String,
) {
    val summary = """
        I WANT — Vehicle Scrappage (RVSF) & Certificate of Deposit (CD) Plan
        Vehicle: $vehicleTitle | Est. Scrap Metal Payout: ~₹$scrapPayoutFormatted
        Est. CD Tax Rebate + OEM Discount: ~₹$cdBenefitsFormatted (Combined Value: ~₹$totalValueFormatted)
        Checklist: Book via vscrap.parivahan.gov.in, verify RC 'CANCELLED' status on Vahan & claim CD / insurance refund.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share RVSF Plan via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
