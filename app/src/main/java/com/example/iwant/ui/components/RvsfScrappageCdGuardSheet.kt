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

private enum class ScrappageVehicleCategory(
    val label: String,
    val kerbWeightKgBenchmark: Int,
    val scrapRatePerKgInr: Int,
    val replacementRoadTaxConcessionPct: Int,
    val replacementTaxBenchmarkInr: Int,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (Bike / Scooter)",
        kerbWeightKgBenchmark = 125,
        scrapRatePerKgInr = 24,
        replacementRoadTaxConcessionPct = 25,
        replacementTaxBenchmarkInr = 14500,
    ),
    HATCHBACK_SEDAN_LMV(
        label = "Private Hatchback / Sedan (LMV)",
        kerbWeightKgBenchmark = 1050,
        scrapRatePerKgInr = 26,
        replacementRoadTaxConcessionPct = 25,
        replacementTaxBenchmarkInr = 125000,
    ),
    SUV_MPV_LMV(
        label = "Private SUV / MPV (LMV)",
        kerbWeightKgBenchmark = 1480,
        scrapRatePerKgInr = 27,
        replacementRoadTaxConcessionPct = 25,
        replacementTaxBenchmarkInr = 215000,
    ),
}

private enum class CertificateOfDepositPlan(
    val label: String,
    val planGuidance: String,
) {
    REDEEM_ON_NEW_VEHICLE(
        label = "Use Certificate of Deposit (CD) on New Vehicle Purchase",
        planGuidance = "Submit the digital Vahan Certificate of Deposit (CD) at purchase to claim up to 25% Karnataka motor-vehicle tax concession (non-transport) plus eligible OEM/dealer exchange discounts.",
    ),
    TRADE_OR_HOLD_CD_VOUCHER(
        label = "Hold or Transfer Tradable CD on Vahan Digi-Platform",
        planGuidance = "Vahan-issued Certificates of Deposit are digitally recorded and tradable; verify CD serial number on vahan.parivahan.gov.in and archive the Certificate of Vehicle Scrapping (CVS).",
    ),
}

private data class RvsfCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RvsfScrappageCdGuardBottomSheet(
    vehicleTitle: String = "RVSF Scrappage & CD Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleCategory by remember { mutableStateOf(ScrappageVehicleCategory.HATCHBACK_SEDAN_LMV) }
    var cdPlan by remember { mutableStateOf(CertificateOfDepositPlan.REDEEM_ON_NEW_VEHICLE) }
    var kerbWeightInput by remember { mutableStateOf(vehicleCategory.kerbWeightKgBenchmark.toString()) }
    var zeroChallanAndLienClear by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                RvsfCheckItem(
                    id = "rvsf_owner_rc_lien",
                    title = "Original RC, Owner PAN/Aadhaar, Lender NOC (If Financed) & Zero Challans",
                    detail = "RVSF verifies Vahan ownership, NCRB theft clearance, hypothecation & pending dues",
                    ready = true,
                ),
                RvsfCheckItem(
                    id = "rvsf_chassis_cut_fastag",
                    title = "Witness Chassis Cutout Preservation, Remove HSRP & Close FASTag",
                    detail = "RVSF retains cut chassis piece for 6 months & logs digital destruction proof on Vahan",
                    ready = true,
                ),
                RvsfCheckItem(
                    id = "rvsf_cd_cvs_vahan_sync",
                    title = "Download Certificate of Deposit (CD) & Certificate of Vehicle Scrapping (CVS)",
                    detail = "Confirm RC status changes to 'Scrapped / Deregistered' on Parivahan Vahan",
                    ready = false,
                ),
            ),
        )
    }

    val kerbWeightKg = (kerbWeightInput.toIntOrNull() ?: vehicleCategory.kerbWeightKgBenchmark).coerceIn(50, 4500)
    val estScrapPayoutInr = kerbWeightKg * vehicleCategory.scrapRatePerKgInr
    val estRoadTaxRebateInr = if (cdPlan == CertificateOfDepositPlan.REDEEM_ON_NEW_VEHICLE) {
        (vehicleCategory.replacementTaxBenchmarkInr * (vehicleCategory.replacementRoadTaxConcessionPct / 100.0)).roundToInt()
    } else {
        0
    }
    val combinedValueInr = estScrapPayoutInr + estRoadTaxRebateInr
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
                        text = "RVSF Scrappage & CD Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / ${checklist.size} Ready",
                    color = if (readyCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Authorized RVSF deregistration, scrap payout & Certificate of Deposit:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ScrappageVehicleCategory.entries.forEach { category ->
                    FilterChip(
                        selected = vehicleCategory == category,
                        onClick = {
                            vehicleCategory = category
                            kerbWeightInput = category.kerbWeightKgBenchmark.toString()
                        },
                        label = { Text(category.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CertificateOfDepositPlan.entries.forEach { plan ->
                    FilterChip(
                        selected = cdPlan == plan,
                        onClick = { cdPlan = plan },
                        label = { Text(plan.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = kerbWeightInput,
                onValueChange = { kerbWeightInput = it.filter(Char::isDigit).take(4) },
                label = { Text("Vehicle Kerb Weight from RC / Spec Sheet (kg)") },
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
                    Text("Zero Pending Challans & Hypothecation Cleared", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Required before RVSF issues digital Certificate of Deposit (CD) on Vahan", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = zeroChallanAndLienClear,
                    onCheckedChange = { zeroChallanAndLienClear = it },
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
                    RvsfMetricRow(
                        label = "Est. Scrap Value ($kerbWeightKg kg @ ₹${vehicleCategory.scrapRatePerKgInr}/kg)",
                        value = "~₹${inrFormat.format(estScrapPayoutInr)}",
                        valueColor = Gold,
                    )
                    RvsfMetricRow(
                        label = "Est. Combined Value (+25% KA Tax Rebate Benchmark)",
                        value = if (estRoadTaxRebateInr > 0) {
                            "~₹${inrFormat.format(combinedValueInr)} (+₹${inrFormat.format(estRoadTaxRebateInr)} tax relief)"
                        } else {
                            "~₹${inrFormat.format(estScrapPayoutInr)} + Tradable Vahan CD"
                        },
                        valueColor = if (zeroChallanAndLienClear) Color(0xFF66BB6A) else Color(0xFFFFB74D),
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
                    onClick = { openVahanScrappagePortal(context) },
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
                        shareRvsfScrappagePlan(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            kerbWeightKg = kerbWeightKg,
                            scrapValueFormatted = inrFormat.format(estScrapPayoutInr),
                            combinedValueFormatted = inrFormat.format(combinedValueInr),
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
private fun RvsfMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openVahanScrappagePortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vscrap.parivahan.gov.in/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Vahan Vehicle Scrappage portal", Toast.LENGTH_SHORT).show()
    }
}

private fun shareRvsfScrappagePlan(
    context: Context,
    vehicleTitle: String,
    kerbWeightKg: Int,
    scrapValueFormatted: String,
    combinedValueFormatted: String,
) {
    val summary = """
        I WANT — RVSF Vehicle Scrappage & Certificate of Deposit (CD) Plan
        Vehicle: $vehicleTitle | Kerb Weight: $kerbWeightKg kg
        Est. Scrap Payout: ~₹$scrapValueFormatted | Est. Combined Value (With KA Tax Rebate): ~₹$combinedValueFormatted
        Checklist: Surrender only at authorized RVSF, verify digital CD & CVS on Vahan, close FASTag & confirm RC deregistration.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share RVSF Scrappage Plan via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
