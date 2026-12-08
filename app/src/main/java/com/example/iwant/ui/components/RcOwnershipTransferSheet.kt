package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

private enum class TransferScenario(
    val label: String,
    val baseTransferFeeInr: Int,
    val smartCardFeeInr: Int,
    val turnaroundEstimate: String,
) {
    TWO_WHEELER_KA("Two-Wheeler (Within KA)", 300, 200, "7–15 working days"),
    FOUR_WHEELER_KA("Four-Wheeler Private (Within KA)", 500, 200, "7–15 working days"),
}

private data class TransferChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val done: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RcOwnershipTransferBottomSheet(
    vehicleTitle: String = "Pre-Owned Vehicle (KA-03 -> KA-05)",
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var scenario by remember { mutableStateOf(TransferScenario.FOUR_WHEELER_KA) }
    var crossRtoWithinBengaluru by remember { mutableStateOf(true) }
    var daysElapsedSinceSale by remember { mutableIntStateOf(12) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                TransferChecklistItem(
                    id = "tr_f29_30",
                    title = "Form 29 (Notice) & Form 30 (Transfer Application) Signed",
                    detail = "Signed by buyer & seller; attach pencil chassis imprint & Parivahan slot receipt",
                    done = true,
                ),
                TransferChecklistItem(
                    id = "tr_rc_puc_ins",
                    title = "Original Smart Card RC, Valid PUC & Active Insurance",
                    detail = "Ensure zero active loan lien on Vahan and clear BTP e-challans first",
                    done = true,
                ),
                TransferChecklistItem(
                    id = "tr_kyc",
                    title = "Buyer & Seller Address/ID Proof + Photos",
                    detail = "Bengaluru address proof, PAN copy, and passport-size photographs",
                    done = false,
                ),
                TransferChecklistItem(
                    id = "tr_cc",
                    title = "RTO Clearance Certificate (CC) / Jurisdiction Check",
                    detail = "Required if buyer's Bengaluru RTO zone differs from the original registering RTO",
                    done = false,
                ),
            ),
        )
    }

    val ccFeeInr = if (crossRtoWithinBengaluru) 250 else 0
    val latePenaltyInr = if (daysElapsedSinceSale > 30) {
        ((daysElapsedSinceSale - 30) / 30 + 1) * 500
    } else {
        0
    }
    val estimatedRtoFeeTotalInr = scenario.baseTransferFeeInr + scenario.smartCardFeeInr + ccFeeInr + latePenaltyInr
    val completedCount = checklist.count { it.done }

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
                    Icon(Icons.Rounded.AssignmentTurnedIn, contentDescription = null, tint = Gold)
                    Text(
                        text = "KA RC Transfer & Form 29/30 Tracker",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$completedCount / ${checklist.size} Ready",
                    color = if (completedCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • 30-day statutory window (${scenario.turnaroundEstimate}):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TransferScenario.entries.forEach { option ->
                    FilterChip(
                        selected = scenario == option,
                        onClick = { scenario = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7, 15, 25, 38).forEach { days ->
                    FilterChip(
                        selected = daysElapsedSinceSale == days,
                        onClick = { daysElapsedSinceSale = days },
                        label = { Text("Day $days") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Different Bengaluru RTO Zone (CC Required)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("E.g., KA-03 Indiranagar to KA-05 Jayanagar", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = crossRtoWithinBengaluru,
                    onCheckedChange = { crossRtoWithinBengaluru = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 220.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.done) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.done,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(done = checked) else it }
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
                    TransferCostRow("Base Transfer + Smart Card Fee", "₹${inrFormat.format(scenario.baseTransferFeeInr + scenario.smartCardFeeInr)}", Color.White)
                    if (latePenaltyInr > 0) {
                        TransferCostRow("Estimated Delay Penalty (>30 Days)", "+₹${inrFormat.format(latePenaltyInr)}", Color(0xFFFFB74D))
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    TransferCostRow("Estimated Official RTO Transfer Fee", "₹${inrFormat.format(estimatedRtoFeeTotalInr)}", Gold)
                    Text(
                        text = if (daysElapsedSinceSale <= 30) {
                            "Within 30-day statutory window (${30 - daysElapsedSinceSale} days remaining). Track status on Parivahan with application ID."
                        } else {
                            "Past 30-day window — submit Form 29 & Form 30 immediately to prevent compounding late fees."
                        },
                        color = if (daysElapsedSinceSale <= 30) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                        style = MaterialTheme.typography.labelSmall,
                    )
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
private fun TransferCostRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
