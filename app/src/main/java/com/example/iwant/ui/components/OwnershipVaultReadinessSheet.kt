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
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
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

private data class VaultReadinessCheck(
    val id: String,
    val title: String,
    val detail: String,
    val weightPoints: Int,
    val compliant: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnershipVaultReadinessBottomSheet(
    vehicleTitle: String = "Bengaluru Vault Scorecard (KA)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var annualInsuranceInput by remember { mutableStateOf("24500") }
    var annualServiceBudgetInput by remember { mutableStateOf("14000") }
    var annualTollAndPucInput by remember { mutableStateOf("8500") }
    var activeVahanBlockers by remember { mutableIntStateOf(0) }

    var readinessItems by remember {
        mutableStateOf(
            listOf(
                VaultReadinessCheck(
                    id = "vlt_rc_hsrp",
                    title = "Smart Card RC + HSRP Snap-Locks & 3rd Sticker Verified",
                    detail = "Chassis/engine numbers, ownership/address & Vahan laser-PIN match physical vehicle",
                    weightPoints = 20,
                    compliant = true,
                ),
                VaultReadinessCheck(
                    id = "vlt_ins_puc",
                    title = "Active Motor Insurance + Valid Vahan-Synced PUCC",
                    detail = "Zero coverage lapse & PUCC renewed ahead of policy expiry to avoid blocks",
                    weightPoints = 20,
                    compliant = true,
                ),
                VaultReadinessCheck(
                    id = "vlt_challans_clear",
                    title = "Zero Pending BTP E-Challans Blocking Vahan Filings",
                    detail = "Confirmed on official Parivahan / BTP portal with receipts archived",
                    weightPoints = 20,
                    compliant = true,
                ),
                VaultReadinessCheck(
                    id = "vlt_hpt_kfs",
                    title = "Loan / Hypothecation (Form 35) & KFS / NOC Records Reconciled",
                    detail = "Lien status matches actual loan balance or closed-loan NOC + Form 35 set",
                    weightPoints = 20,
                    compliant = false,
                ),
                VaultReadinessCheck(
                    id = "vlt_service_rsa",
                    title = "OEM Service Log, RSA Coverage & Monsoon/Emergency Kit Ready",
                    detail = "Follows owner's manual schedule without unapproved add-ons or expired RSA",
                    weightPoints = 20,
                    compliant = false,
                ),
            ),
        )
    }

    val insuranceAnnualInr = (annualInsuranceInput.toIntOrNull() ?: 24500).coerceAtLeast(0)
    val serviceAnnualInr = (annualServiceBudgetInput.toIntOrNull() ?: 14000).coerceAtLeast(0)
    val tollAndPucAnnualInr = (annualTollAndPucInput.toIntOrNull() ?: 8500).coerceAtLeast(0)

    val rawScore = readinessItems.filter { it.compliant }.sumOf { it.weightPoints }
    val blockerPenalty = (activeVahanBlockers * 15).coerceAtMost(rawScore)
    val netVaultScore = (rawScore - blockerPenalty).coerceIn(0, 100)

    val totalAnnualRunningCostInr = insuranceAnnualInr + serviceAnnualInr + tollAndPucAnnualInr
    val monthlyRunningReserveInr = (totalAnnualRunningCostInr + 11) / 12
    val compliantCount = readinessItems.count { it.compliant }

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
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Gold)
                    Text(
                        text = "Vault Readiness & Annual Rollup",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$netVaultScore / 100",
                    color = when {
                        netVaultScore >= 80 -> Color(0xFF66BB6A)
                        netVaultScore >= 50 -> Color(0xFFFFB74D)
                        else -> Color(0xFFEF5350)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Unified compliance score & annual ownership budget ($compliantCount/${readinessItems.size} pillars):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = annualInsuranceInput,
                    onValueChange = { annualInsuranceInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("Ins./Yr (₹)") },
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
                    value = annualServiceBudgetInput,
                    onValueChange = { annualServiceBudgetInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("Svc./Yr (₹)") },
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
                    value = annualTollAndPucInput,
                    onValueChange = { annualTollAndPucInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Toll/PUC (₹)") },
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Active Vahan/Challan Holds:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                listOf(0, 1, 2, 3).forEach { blockers ->
                    FilterChip(
                        selected = activeVahanBlockers == blockers,
                        onClick = { activeVahanBlockers = blockers },
                        label = { Text("$blockers", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 180.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(readinessItems, key = { it.id }) { item ->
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
                                    readinessItems = readinessItems.map {
                                        if (it.id == item.id) it.copy(compliant = checked) else it
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = "+${item.weightPoints}pt",
                                color = if (item.compliant) Color(0xFF66BB6A) else Color.Gray,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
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
                    VaultRollupRow(
                        label = "Annual Running Budget (Ins. + Service + Toll/PUC)",
                        value = "₹${inrFormat.format(totalAnnualRunningCostInr)} / yr",
                        valueColor = Gold,
                    )
                    VaultRollupRow(
                        label = "Recommended Monthly Ownership Reserve",
                        value = "₹${inrFormat.format(monthlyRunningReserveInr)} / mo",
                        valueColor = Color.White,
                    )
                    VaultRollupRow(
                        label = "Compliance Readiness Status",
                        value = when {
                            activeVahanBlockers > 0 -> "Blocked by $activeVahanBlockers Active Vahan/Challan Hold(s)"
                            netVaultScore >= 80 -> "Audit-Ready for Transfer, Renewal & Highway Travel"
                            else -> "Action Needed (${100 - netVaultScore} Pts Open)"
                        },
                        valueColor = when {
                            activeVahanBlockers > 0 -> Color(0xFFEF5350)
                            netVaultScore >= 80 -> Color(0xFF66BB6A)
                            else -> Color(0xFFFFB74D)
                        },
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "Rollup Note: Keep digital + physical copies of RC, insurance, PUC, challan clearance & Form 35/28/29/30 receipts synchronized before any RTO filing.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareVaultSnapshot(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        score = netVaultScore,
                        annualCostFormatted = inrFormat.format(totalAnnualRunningCostInr),
                        monthlyReserveFormatted = inrFormat.format(monthlyRunningReserveInr),
                        blockersCount = activeVahanBlockers,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Ownership Vault Readiness Snapshot", color = Gold, fontWeight = FontWeight.Bold)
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
private fun VaultRollupRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareVaultSnapshot(
    context: Context,
    vehicleTitle: String,
    score: Int,
    annualCostFormatted: String,
    monthlyReserveFormatted: String,
    blockersCount: Int,
) {
    val snapshot = """
        I WANT — Ownership Vault Readiness Snapshot
        Vehicle: $vehicleTitle | Readiness Score: $score / 100
        Active Vahan/Challan Holds: $blockersCount
        Estimated Annual Running Outlay: ₹$annualCostFormatted/yr (~₹$monthlyReserveFormatted/mo reserve)
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, snapshot)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Vault Snapshot via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
