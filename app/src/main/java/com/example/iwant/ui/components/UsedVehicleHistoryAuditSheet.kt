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
import androidx.compose.material.icons.rounded.HistoryEdu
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

private data class UsedAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val dealBreaker: Boolean,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsedVehicleHistoryAuditBottomSheet(
    vehicleTitle: String = "Pre-Owned Vehicle Under Evaluation (KA)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var displayedOdometerInput by remember { mutableStateOf("42000") }
    var lastOemServiceOdoInput by remember { mutableStateOf("39500") }
    var vehicleAgeYears by remember { mutableIntStateOf(4) }
    var sellerIsRcOwner by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                UsedAuditCheckItem(
                    id = "used_vahan_status",
                    title = "mParivahan / Vahan RC Status: Active, Non-Blacklisted & Owner Serial Match",
                    detail = "Confirm RC is not marked 'Blacklisted / Theft / Scrapped' & chassis/engine numbers match plate",
                    dealBreaker = true,
                    verified = true,
                ),
                UsedAuditCheckItem(
                    id = "used_oem_service",
                    title = "Authorized OEM Service History Dates & Odometer Progression",
                    detail = "Verify annual service entries at showroom; reject if displayed odo is lower than past service log",
                    dealBreaker = true,
                    verified = true,
                ),
                UsedAuditCheckItem(
                    id = "used_flood_rust",
                    title = "Anti-Flood & Structural Check (Seat Rails, Spare Wheel Well, Apron Welds)",
                    detail = "Inspect under-seat metal brackets for silt/rust & front apron spot-welds for major crash repair",
                    dealBreaker = true,
                    verified = false,
                ),
                UsedAuditCheckItem(
                    id = "used_ncb_claim",
                    title = "Current Insurance Policy NCB % Check (0% NCB Signals Recent Accident Claim)",
                    detail = "Ask for previous 2 policy copies; sudden NCB drop confirms major Own-Damage payout",
                    dealBreaker = false,
                    verified = false,
                ),
                UsedAuditCheckItem(
                    id = "used_loan_challan",
                    title = "Zero Pending BTP e-Challans & Original Bank Form 35 NOC (If Hypothecated)",
                    detail = "Never release full payment until financier lien is cleared or Form 35 NOC is handed over",
                    dealBreaker = true,
                    verified = false,
                ),
            ),
        )
    }

    val displayedOdo = (displayedOdometerInput.toIntOrNull() ?: 42000).coerceAtLeast(0)
    val serviceRecordOdo = (lastOemServiceOdoInput.toIntOrNull() ?: 39500).coerceAtLeast(0)
    val odometerRollbackDetected = displayedOdo < serviceRecordOdo
    val avgAnnualKm = if (vehicleAgeYears > 0) displayedOdo / vehicleAgeYears else displayedOdo

    val verifiedCount = checklist.count { it.verified }
    val unverifiedDealBreakers = checklist.count { it.dealBreaker && !it.verified }
    val safeToPayToken = !odometerRollbackDetected && sellerIsRcOwner && unverifiedDealBreakers == 0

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
                    Icon(Icons.Rounded.HistoryEdu, contentDescription = null, tint = Gold)
                    Text(
                        text = "Used Vehicle History & Odo Fraud Audit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$verifiedCount / ${checklist.size} Verified",
                    color = if (safeToPayToken) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Detect odometer tampering, flood damage & RC red flags before token payment:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = displayedOdometerInput,
                    onValueChange = { displayedOdometerInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("Cluster Odo (km)") },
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
                    value = lastOemServiceOdoInput,
                    onValueChange = { lastOemServiceOdoInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("Last Service Log (km)") },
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 4, 6, 8).forEach { yrs ->
                    FilterChip(
                        selected = vehicleAgeYears == yrs,
                        onClick = { vehicleAgeYears = yrs },
                        label = { Text("$yrs Yrs Old") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Seller Name Matches Original Smart Card RC Owner", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Avoid open-letter broker deals where middlemen skip RC transfer", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = sellerIsRcOwner,
                    onCheckedChange = { sellerIsRcOwner = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 205.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            when {
                                item.verified -> Color(0xFF66BB6A).copy(alpha = 0.6f)
                                item.dealBreaker -> Color(0xFFFFB74D).copy(alpha = 0.45f)
                                else -> Color.White.copy(alpha = 0.08f)
                            },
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
                    UsedAuditMetricRow("Annual Usage Benchmark", "~${inrFormat.format(avgAnnualKm)} km / yr", Color.White)
                    UsedAuditMetricRow(
                        label = "Odometer Integrity Check",
                        value = if (odometerRollbackDetected) "TAMPERING ALERT (Cluster < Service Log)" else "Consistent (+${inrFormat.format(displayedOdo - serviceRecordOdo)} km)",
                        valueColor = if (odometerRollbackDetected) Color(0xFFEF5350) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = when {
                            odometerRollbackDetected -> "WALK AWAY / REJECT: Displayed odometer (${inrFormat.format(displayedOdo)} km) is lower than OEM service record (${inrFormat.format(serviceRecordOdo)} km)."
                            !sellerIsRcOwner -> "HIGH RISK: Do not pay advance on 'open Form 29/30' deals without meeting the registered RC owner."
                            unverifiedDealBreakers > 0 -> "HOLD TOKEN ADVANCE: Complete $unverifiedDealBreakers remaining deal-breaker verification(s) first."
                            else -> "CLEARED FOR TOKEN ADVANCE: Proceed with signed Form 29/30 & bank transfer to RC owner's account."
                        },
                        color = if (safeToPayToken) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            OutlinedButton(
                onClick = { openVahanKnowYourVehiclePortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Verify RC & Blacklist Status on Vahan Portal", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun UsedAuditMetricRow(label: String, value: String, valueColor: Color) {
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
        Toast.makeText(context, "No browser found to open Vahan Citizen Services", Toast.LENGTH_SHORT).show()
    }
}
