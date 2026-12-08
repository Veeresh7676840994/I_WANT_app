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

private enum class ScrapVehiclePreset(
    val label: String,
    val defaultKerbWeightKg: Int,
    val scrapRatePerKgInr: Int,
    val newRegFeeWaiverInr: Int,
) {
    TWO_WHEELER("Two-Wheeler (110–160cc)", 118, 24, 300),
    HATCHBACK_SEDAN("Hatchback / Compact Sedan", 980, 26, 600),
    MID_SIZE_SUV_MPV("Mid-Size SUV / MPV", 1420, 27, 600),
}

private data class ScrappagePlannerCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RvsfScrappagePlannerBottomSheet(
    vehicleTitle: String = "End-of-Life Vehicle (KA RVSF)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var preset by remember { mutableStateOf(ScrapVehiclePreset.HATCHBACK_SEDAN) }
    var kerbWeightInput by remember { mutableStateOf(preset.defaultKerbWeightKg.toString()) }
    var replacementKaRoadTaxInput by remember { mutableStateOf("185000") }
    var buyingReplacementVehicle by remember { mutableStateOf(true) }
    var includeOemCoDBonus by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                ScrappagePlannerCheckItem(
                    id = "rvsf_challan_hpt",
                    title = "Clear Pending BTP E-Challans & Remove Active Hypothecation (Form 35)",
                    detail = "Vahan Scrappage portal blocks CoD issuance if loan lien or traffic fines remain open",
                    ready = true,
                ),
                ScrappagePlannerCheckItem(
                    id = "rvsf_chassis_cut",
                    title = "Hand Over Original RC & Obtain Cut-Out Chassis Piece + Digital CoD",
                    detail = "RVSF digitally verifies RC on Vahan & issues tradable Certificate of Deposit (CoD)",
                    ready = true,
                ),
                ScrappagePlannerCheckItem(
                    id = "rvsf_covs_archive",
                    title = "Download Certificate of Vehicle Scrapping (CoVS) & Cancel Motor Insurance",
                    detail = "CoVS permanently de-registers the VRN; claim pro-rata OD refund + NCB Retention letter",
                    ready = false,
                ),
            ),
        )
    }

    val weightKg = (kerbWeightInput.toIntOrNull() ?: preset.defaultKerbWeightKg).coerceIn(70, 3500)
    val replacementTaxInr = (replacementKaRoadTaxInput.toIntOrNull() ?: 185000).coerceAtLeast(0)

    val directScrapMetalValueInr = weightKg * preset.scrapRatePerKgInr
    val codRoadTaxRebateInr = if (buyingReplacementVehicle) (replacementTaxInr * 0.25).roundToInt() else 0
    val oemScrappageDiscountInr = if (buyingReplacementVehicle && includeOemCoDBonus) {
        if (preset == ScrapVehiclePreset.TWO_WHEELER) 3000 else 25000
    } else {
        0
    }
    val regFeeWaiverInr = if (buyingReplacementVehicle) preset.newRegFeeWaiverInr else 0
    val totalCombinedBenefitInr = directScrapMetalValueInr + codRoadTaxRebateInr + oemScrappageDiscountInr + regFeeWaiverInr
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
                        text = "RVSF Scrappage & CoD Tax Rebate",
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
                text = "$vehicleTitle • Scrap payout, CMVR Rule 51A 25% CoD road-tax rebate & CoVS de-registration:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ScrapVehiclePreset.entries.forEach { option ->
                    FilterChip(
                        selected = preset == option,
                        onClick = {
                            preset = option
                            kerbWeightInput = option.defaultKerbWeightKg.toString()
                        },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = kerbWeightInput,
                    onValueChange = { kerbWeightInput = it.filter(Char::isDigit).take(4) },
                    label = { Text("RC Kerb Weight (kg)") },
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
                    value = replacementKaRoadTaxInput,
                    onValueChange = { replacementKaRoadTaxInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("New Car KA Tax (₹)") },
                    singleLine = true,
                    enabled = buyingReplacementVehicle,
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
                    Text("Redeem CoD on Replacement Vehicle (Up to 25% Tax Rebate)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("CoD is electronically tradable on Vahan if you do not buy a replacement immediately", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = buyingReplacementVehicle,
                    onCheckedChange = { buyingReplacementVehicle = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Include OEM CoD Scrappage Bonus (1.5%–3% Showroom Discount)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Offered by participating OEMs upon presenting Vahan Certificate of Deposit", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = includeOemCoDBonus,
                    onCheckedChange = { includeOemCoDBonus = it },
                    enabled = buyingReplacementVehicle,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 165.dp),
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
                        label = "Direct RVSF Scrap Metal Payout ($weightKg kg × ₹${preset.scrapRatePerKgInr})",
                        value = "₹${inrFormat.format(directScrapMetalValueInr)}",
                        valueColor = Color.White,
                    )
                    ScrappageMetricRow(
                        label = "CoD Road-Tax Rebate (25%) + OEM Bonus + Reg Waiver",
                        value = "+₹${inrFormat.format(codRoadTaxRebateInr + oemScrappageDiscountInr + regFeeWaiverInr)}",
                        valueColor = Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    ScrappageMetricRow(
                        label = "Total Combined Scrappage Value",
                        value = "₹${inrFormat.format(totalCombinedBenefitInr)}",
                        valueColor = Gold,
                    )
                    Text(
                        text = "Safety Rule: Never sell an old vehicle to an unaccredited scrap dealer—only an RVSF CoVS cancels RC liability in Vahan.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openVahanScrappagePortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Book Authorized RVSF on Vahan Scrappage Portal", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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

private fun openVahanScrappagePortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vscrap.parivahan.gov.in/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Vahan Scrappage portal", Toast.LENGTH_SHORT).show()
    }
}
