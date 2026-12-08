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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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

private data class PendingViolationItem(
    val id: String,
    val offenceTitle: String,
    val authorityAndZone: String,
    val originalFineInr: Int,
    val eligibleForFiftyPercentRebate: Boolean,
    val included: Boolean = true,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EChallanAuditBottomSheet(
    defaultRegistrationNumber: String = "KA01MJ4829",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vrnInput by remember { mutableStateOf(defaultRegistrationNumber) }
    var applyNovDecRebateWindow by remember { mutableStateOf(true) }
    var deductFromSellerPayout by remember { mutableStateOf(true) }

    var violations by remember {
        mutableStateOf(
            listOf(
                PendingViolationItem(
                    id = "ch_1",
                    offenceTitle = "No Seatbelt / AI Camera Violation",
                    authorityAndZone = "BTP e-Challan • Silk Board / ORR",
                    originalFineInr = 1000,
                    eligibleForFiftyPercentRebate = true,
                ),
                PendingViolationItem(
                    id = "ch_2",
                    offenceTitle = "No-Parking / Tow Zone Penalty",
                    authorityAndZone = "BTP e-Challan • Indiranagar 100ft Rd",
                    originalFineInr = 1000,
                    eligibleForFiftyPercentRebate = true,
                ),
                PendingViolationItem(
                    id = "ch_3",
                    offenceTitle = "Pending Transport Dept / Old PUC Case",
                    authorityAndZone = "KA Transport Dept • KA-01 RTO",
                    originalFineInr = 2000,
                    eligibleForFiftyPercentRebate = true,
                ),
            ),
        )
    }

    val activeViolations = violations.filter { it.included }
    val grossPendingInr = activeViolations.sumOf { it.originalFineInr }
    val netPayableInr = activeViolations.sumOf { item ->
        if (applyNovDecRebateWindow && item.eligibleForFiftyPercentRebate) {
            (item.originalFineInr * 0.5).roundToInt()
        } else {
            item.originalFineInr
        }
    }
    val rebateSavedInr = (grossPendingInr - netPayableInr).coerceAtLeast(0)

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Gavel, contentDescription = null, tint = Gold)
                Text(
                    text = "KA e-Challan & Transfer Dues Auditor",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "Audit unpaid BTP & Transport Dept fines before RC transfer, trade-in, or scrappage:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = vrnInput,
                onValueChange = { vrnInput = it.uppercase().filter { ch -> ch.isLetterOrDigit() } },
                label = { Text("Vehicle Registration Number (e.g., KA01MJ4829)") },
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
                    Text("Karnataka 50% Challan Concession (Nov 21 – Dec 11, 2026)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Applies 50% rebate on eligible KA Police & Transport cases", color = Color(0xFF66BB6A), style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = applyNovDecRebateWindow,
                    onCheckedChange = { applyNovDecRebateWindow = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            violations.forEach { item ->
                val effectiveLineInr = if (applyNovDecRebateWindow && item.eligibleForFiftyPercentRebate) {
                    (item.originalFineInr * 0.5).roundToInt()
                } else {
                    item.originalFineInr
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1B1B1B),
                    border = BorderStroke(
                        1.dp,
                        if (item.included) Gold.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.08f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Checkbox(
                            checked = item.included,
                            onCheckedChange = { checked ->
                                violations = violations.map { if (it.id == item.id) it.copy(included = checked) else it }
                            },
                            colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.offenceTitle, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${item.authorityAndZone} • Face: ₹${inrFormat.format(item.originalFineInr)} -> Payable: ₹${inrFormat.format(effectiveLineInr)}",
                                color = Color.Gray,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Deduct Unpaid Dues from Seller / Exchange Quote", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Mandate zero-challan receipt before signing Form 29 / Form 30", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = deductFromSellerPayout,
                    onCheckedChange = { deductFromSellerPayout = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChallanMetricRow("Total Face-Value Fines ($vrnInput)", "₹${inrFormat.format(grossPendingInr)}", Color.LightGray)
                    ChallanMetricRow("50% Concession Savings (Before Dec 11)", "-₹${inrFormat.format(rebateSavedInr)}", Color(0xFF66BB6A))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    ChallanMetricRow(
                        label = if (deductFromSellerPayout) "Net Deduction from Seller / Dealer" else "Net Settlement Amount",
                        value = "₹${inrFormat.format(netPayableInr)}",
                        valueColor = Gold,
                    )
                }
            }

            OutlinedButton(
                onClick = { openOfficialParivahanChallanPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Verify Official Parivahan e-Challan Portal", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun ChallanMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openOfficialParivahanChallanPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://echallan.parivahan.gov.in/index/accused-challan"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan portal", Toast.LENGTH_SHORT).show()
    }
}
