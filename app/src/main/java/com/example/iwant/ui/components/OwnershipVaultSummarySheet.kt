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
import androidx.compose.material.icons.rounded.DashboardCustomize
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

private enum class VaultVehicleProfile(
    val label: String,
    val fuelCostPerKmInr: Double,
    val annualServiceBenchmarkInr: Int,
    val annualInsuranceBenchmarkInr: Int,
) {
    COMMUTER_BIKE("Two-Wheeler (110–160cc)", 2.10, 4200, 2400),
    PETROL_CAR("Petrol / CNG Car (LMV)", 7.40, 11500, 18500),
    ELECTRIC_VEHICLE("Electric Vehicle (EV)", 1.35, 5500, 21000),
}

private data class CompliancePillarItem(
    val id: String,
    val title: String,
    val detail: String,
    val compliant: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnershipVaultSummaryBottomSheet(
    vehicleTitle: String = "Bengaluru Vehicle Vault Summary (KA)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var profile by remember { mutableStateOf(VaultVehicleProfile.PETROL_CAR) }
    var monthlyKmInput by remember { mutableStateOf("950") }
    var monthlyTollInput by remember { mutableStateOf("1800") }

    var pillars by remember {
        mutableStateOf(
            listOf(
                CompliancePillarItem(
                    id = "sum_rc_hpt",
                    title = "RC Validity, Address & Hypothecation Status Clean on Vahan",
                    detail = "Form 25 / 33 / 35 records aligned with Smart Card RC",
                    compliant = true,
                ),
                CompliancePillarItem(
                    id = "sum_ins_pucc",
                    title = "Active Motor Insurance (IDV / Add-Ons) & Vahan-Synced PUCC",
                    detail = "Zero lapse in third-party/own-damage cover or CMVR Rule 115 emission status",
                    compliant = true,
                ),
                CompliancePillarItem(
                    id = "sum_hsrp_challan",
                    title = "HSRP + 3rd Sticker Intact, Zero BTP e-Challans & FASTag Active",
                    detail = "Roadside enforcement & RTO transaction clearance verified",
                    compliant = false,
                ),
            ),
        )
    }

    val monthlyKm = (monthlyKmInput.toIntOrNull() ?: 950).coerceIn(0, 15000)
    val monthlyTollInr = (monthlyTollInput.toIntOrNull() ?: 1800).coerceAtLeast(0)

    val annualFuelOrChargeInr = (monthlyKm * 12 * profile.fuelCostPerKmInr).roundToInt()
    val annualTollInr = monthlyTollInr * 12
    val annualTotalTcoInr = annualFuelOrChargeInr +
        annualTollInr +
        profile.annualServiceBenchmarkInr +
        profile.annualInsuranceBenchmarkInr
    val monthlyAllInCostInr = (annualTotalTcoInr / 12.0).roundToInt()

    val compliantCount = pillars.count { it.compliant }
    val readinessPct = ((compliantCount.toDouble() / pillars.size) * 100).roundToInt()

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
                    Icon(Icons.Rounded.DashboardCustomize, contentDescription = null, tint = Gold)
                    Text(
                        text = "Vault Readiness & Annual TCO",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readinessPct% Ready",
                    color = if (compliantCount == pillars.size) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Combined compliance score & annual Bengaluru running cost rollup:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VaultVehicleProfile.entries.forEach { item ->
                    FilterChip(
                        selected = profile == item,
                        onClick = { profile = item },
                        label = { Text(item.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = monthlyKmInput,
                    onValueChange = { monthlyKmInput = it.filter(Char::isDigit).take(5) },
                    label = { Text("Monthly Run (km)") },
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
                    value = monthlyTollInput,
                    onValueChange = { monthlyTollInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Monthly FASTag (₹)") },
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

            LazyColumn(
                modifier = Modifier.heightIn(max = 175.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(pillars, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.compliant) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.compliant,
                                onCheckedChange = { checked ->
                                    pillars = pillars.map { if (it.id == item.id) it.copy(compliant = checked) else it }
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
                    VaultSummaryRow(
                        label = "Estimated Annual Ownership Cost (TCO)",
                        value = "₹${inrFormat.format(annualTotalTcoInr)} / yr (~₹${inrFormat.format(monthlyAllInCostInr)}/mo)",
                        valueColor = Gold,
                    )
                    VaultSummaryRow(
                        label = "Fuel/Energy + Tolls vs. Service + Insurance",
                        value = "₹${inrFormat.format(annualFuelOrChargeInr + annualTollInr)} + ₹${inrFormat.format(profile.annualServiceBenchmarkInr + profile.annualInsuranceBenchmarkInr)}",
                        valueColor = Color.White,
                    )
                    VaultSummaryRow(
                        label = "Compliance Readiness Status",
                        value = if (compliantCount == pillars.size) "All Pillars Clear ($compliantCount/${pillars.size})" else "${pillars.size - compliantCount} Open Item(s) in Vault",
                        valueColor = if (compliantCount == pillars.size) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "Vault Tip: Keeping RC, Insurance, PUCC, HSRP & BTP e-challans green ensures zero roadside penalties and instant Vahan transfer readiness.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareVaultDossierSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        profileLabel = profile.label,
                        readinessPct = readinessPct,
                        annualTcoFormatted = inrFormat.format(annualTotalTotalInrOrTco(annualTotalTcoInr)),
                        monthlyCostFormatted = inrFormat.format(monthlyAllInCostInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Vehicle Vault Dossier", color = Gold, fontWeight = FontWeight.Bold)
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

private fun annualTotalTotalInrOrTco(valInr: Int): Int = valInr

@Composable
private fun VaultSummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareVaultDossierSummary(
    context: Context,
    vehicleTitle: String,
    profileLabel: String,
    readinessPct: Int,
    annualTcoFormatted: String,
    monthlyCostFormatted: String,
) {
    val summary = """
        I WANT — Ownership Vault Dossier & Annual TCO
        Vehicle: $vehicleTitle | Segment: $profileLabel
        Compliance Readiness: $readinessPct%
        Estimated Annual Cost: ₹$annualTcoFormatted/yr (~₹$monthlyCostFormatted/mo including fuel/energy, FASTag tolls, service & insurance)
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Vault Dossier via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
