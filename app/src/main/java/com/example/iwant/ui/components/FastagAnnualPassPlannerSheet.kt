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
import kotlin.math.ceil

private data class FastagPlannerCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FastagAnnualPassPlannerBottomSheet(
    vehicleTitle: String = "Private Car / SUV (Non-Commercial)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    val annualPassFeeInr = 3075
    val maxCrossingsPerPass = 200

    var monthlyNhCrossings by remember { mutableIntStateOf(8) }
    var avgSingleNhTollInput by remember { mutableStateOf("85") }
    var isPrivateNonCommercialCar by remember { mutableStateOf(true) }
    var tagAffixedAndActive by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                FastagPlannerCheckItem(
                    id = "ft_windscreen",
                    title = "FASTag Firmly Affixed to Windscreen & Active on VAHAN",
                    detail = "Loose/handheld tags trigger double-toll penalties & Annual Pass revocation",
                    ready = true,
                ),
                FastagPlannerCheckItem(
                    id = "ft_kyv_2026",
                    title = "2026 NHAI Rule: Routine Post-Activation KYV Discontinued for Cars",
                    detail = "Issuer banks validate VAHAN upfront; KYV applies only if misuse/loose-tag complaint arises",
                    ready = true,
                ),
                FastagPlannerCheckItem(
                    id = "ft_sh_wallet",
                    title = "Maintain Regular Wallet Balance for State Highways & NICE Road",
                    detail = "Annual Pass covers NHAI National Highways/Expressways only—not State/Municipal tolls",
                    ready = false,
                ),
            ),
        )
    }

    val avgSingleTollInr = (avgSingleNhTollInput.toIntOrNull() ?: 85).coerceIn(15, 600)
    val annualNhCrossings = monthlyNhCrossings * 12
    val regularAnnualTollSpendInr = annualNhCrossings * avgSingleTollInr

    val passesNeededPerYear = if (annualNhCrossings == 0) {
        0
    } else {
        ceil(annualNhCrossings / maxCrossingsPerPass.toDouble()).toInt()
    }
    val annualPassTotalCostInr = passesNeededPerYear * annualPassFeeInr
    val netAnnualSavingsInr = regularAnnualTollSpendInr - annualPassTotalCostInr
    val breakEvenCrossings = ceil(annualPassFeeInr / avgSingleTollInr.toDouble()).toInt()
    val eligibleForPass = isPrivateNonCommercialCar && tagAffixedAndActive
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
                    Icon(Icons.Rounded.Toll, contentDescription = null, tint = Gold)
                    Text(
                        text = "NHAI FASTag Annual Pass (₹3,075)",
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
                text = "$vehicleTitle • 200 NH crossings / 12-mo break-even & 2026 KYV rules:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = avgSingleNhTollInput,
                    onValueChange = { avgSingleNhTollInput = it.filter(Char::isDigit).take(3) },
                    label = { Text("Avg 1-Way NH Toll (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1.2f),
                ) {
                    listOf(2, 6, 12, 20).forEach { trips ->
                        FilterChip(
                            selected = monthlyNhCrossings == trips,
                            onClick = { monthlyNhCrossings = trips },
                            label = { Text("$trips/mo", style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Private Car / Jeep / Van (Non-Commercial White Plate)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Commercial yellow-board vehicles & non-VAHAN/inactive tags are ineligible", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = isPrivateNonCommercialCar,
                    onCheckedChange = { isPrivateNonCommercialCar = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Active Bank FASTag Affixed on Windscreen", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Activates within ~2 hours via Rajmargyatra / NHAI without replacing your tag", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = tagAffixedAndActive,
                    onCheckedChange = { tagAffixedAndActive = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 175.dp),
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
                    FastagMetricRow(
                        label = "Pay-Per-Trip NH Spend ($annualNhCrossings Crossings/Yr)",
                        value = "₹${inrFormat.format(regularAnnualTollSpendInr)} / yr",
                        valueColor = Color.White,
                    )
                    FastagMetricRow(
                        label = "Annual Pass Cost ($passesNeededPerYear Pass${if (passesNeededPerYear > 1) "es" else ""} @ ₹3,075)",
                        value = "₹${inrFormat.format(annualPassTotalCostInr)} / yr",
                        valueColor = Gold,
                    )
                    FastagMetricRow(
                        label = "Break-Even Threshold ($breakEvenCrossings NH Trips/Yr)",
                        value = when {
                            !eligibleForPass -> "Ineligible (Requires Private Car + Active Tag)"
                            netAnnualSavingsInr > 0 -> "Saves ₹${inrFormat.format(netAnnualSavingsInr)} / yr"
                            else -> "Stick to Regular Wallet (Save ₹${inrFormat.format(-netAnnualSavingsInr)})"
                        },
                        valueColor = when {
                            !eligibleForPass -> Color(0xFFEF5350)
                            netAnnualSavingsInr > 0 -> Color(0xFF66BB6A)
                            else -> Color(0xFF90CAF9)
                        },
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "Rule Check: 1 round trip = 2 crossings (closed expressway entry-exit = 1 crossing); unused crossings lapse at 12 months.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openRajmargyatraAnnualPassPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Activate on Official NHAI Rajmargyatra Portal", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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

private fun openRajmargyatraAnnualPassPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://rajmargyatra.nhai.gov.in/annual-pass/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open NHAI Rajmargyatra portal", Toast.LENGTH_SHORT).show()
    }
}
