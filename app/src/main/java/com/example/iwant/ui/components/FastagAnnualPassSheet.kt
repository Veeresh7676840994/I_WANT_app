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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Toll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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

private enum class BengaluruHighwayCorridor(
    val label: String,
    val roundTripNhCrossings: Int,
    val avgPerCrossingTollInr: Int,
) {
    MYSURU_EXPRESSWAY("NH-275 Bengaluru–Mysuru Expressway", 4, 165),
    AIRPORT_HYDERABAD("NH-44 Devanahalli / Chikkaballapur / Hyderabad", 4, 120),
    TUMAKURU_COORG("NH-48 Nelamangala / Tumakuru / Hassan", 4, 110),
    HOSUR_CHENNAI("NH-44 Attibele / Krishnagiri / Chennai", 6, 105),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FastagAnnualPassBottomSheet(
    vehicleTitle: String = "Private Non-Commercial Car (KA-01)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    val annualPassPriceInr = 3075

    var selectedCorridor by remember { mutableStateOf(BengaluruHighwayCorridor.MYSURU_EXPRESSWAY) }
    var roundTripsPerYear by remember { mutableIntStateOf(16) }
    var isPrivateNonCommercial by remember { mutableStateOf(true) }
    var vrnMappedNotChassisOnly by remember { mutableStateOf(true) }

    val totalAnnualCrossings = (roundTripsPerYear * selectedCorridor.roundTripNhCrossings).coerceAtMost(200)
    val payAsYouGoAnnualTollInr = totalAnnualCrossings * selectedCorridor.avgPerCrossingTollInr
    val netAnnualSavingsInr = (payAsYouGoAnnualTollInr - annualPassPriceInr).coerceAtLeast(0)
    val breakEvenCrossings = (annualPassPriceInr.toDouble() / selectedCorridor.avgPerCrossingTollInr).roundToInt()

    val isEligible = isPrivateNonCommercial && vrnMappedNotChassisOnly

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
                Icon(Icons.Rounded.Toll, contentDescription = null, tint = Gold)
                Text(
                    text = "NHAI FASTag Annual Pass (₹3,075 Audit)",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • 200 NH/NE crossings or 12 months (FY 2026–27):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BengaluruHighwayCorridor.entries.forEach { corridor ->
                    FilterChip(
                        selected = selectedCorridor == corridor,
                        onClick = { selectedCorridor = corridor },
                        label = {
                            Text(
                                text = "${corridor.label} (~₹${corridor.avgPerCrossingTollInr}/plaza)",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(6, 12, 16, 24).forEach { trips ->
                    FilterChip(
                        selected = roundTripsPerYear == trips,
                        onClick = { roundTripsPerYear = trips },
                        label = { Text("$trips Round-Trips/Yr") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("White-Board Private Car / Jeep / Van", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Yellow-board commercial vehicles are ineligible on Vahan", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = isPrivateNonCommercial,
                    onCheckedChange = { isPrivateNonCommercial = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("FASTag Linked to Permanent KA/BH VRN", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Chassis-only tags must update VRN before activating pass", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = vrnMappedNotChassisOnly,
                    onCheckedChange = { vrnMappedNotChassisOnly = it },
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
                    FastagMetricRow("Annual NH Plazas Crossed (Cap 200)", "$totalAnnualCrossings crossings", Color.White)
                    FastagMetricRow("Regular Pay-Per-Trip Toll Spend", "₹${inrFormat.format(payAsYouGoAnnualTollInr)} / yr", Color.LightGray)
                    FastagMetricRow("NHAI Annual Pass Fee (FY 2026–27)", "₹${inrFormat.format(annualPassPriceInr)} (Break-even: $breakEvenCrossings crossings)", Gold)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    FastagMetricRow(
                        label = if (netAnnualSavingsInr > 0) "Net Annual Highway Toll Savings" else "Stick to Regular FASTag Wallet",
                        value = if (netAnnualSavingsInr > 0) "₹${inrFormat.format(netAnnualSavingsInr)} Saved" else "Below $breakEvenCrossings-crossing break-even",
                        valueColor = if (netAnnualSavingsInr > 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    Text(
                        text = if (isEligible) {
                            "Note: Valid on NHAI NH/NE plazas only. NICE Road & State Highways deduct from regular FASTag balance."
                        } else {
                            "Blocked: Requires white-board private vehicle + VRN-linked non-blacklisted FASTag."
                        },
                        color = if (isEligible) Color.Gray else Color(0xFFFFB74D),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openOfficialRajmargyatraPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Activate Only via Official NHAI Rajmargyatra Portal", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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

private fun openOfficialRajmargyatraPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://rajmargyatra.nhai.gov.in/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open NHAI Rajmargyatra", Toast.LENGTH_SHORT).show()
    }
}
