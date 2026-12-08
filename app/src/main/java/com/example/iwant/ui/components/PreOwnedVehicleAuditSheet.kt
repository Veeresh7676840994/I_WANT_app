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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private data class UsedVehicleCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreOwnedVehicleAuditBottomSheet(
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var askingPriceInput by remember { mutableStateOf("640000") }
    var ownershipSerial by remember { mutableIntStateOf(1) }
    var isDirectOwner by remember { mutableStateOf(true) }

    var checks by remember {
        mutableStateOf(
            listOf(
                UsedVehicleCheckItem(
                    id = "uc_vahan",
                    title = "Vahan RC Status: Active, Non-Blacklisted & Hypothecation NA",
                    detail = "Verify chassis/engine number on firewall matches original Smart Card RC",
                    verified = true,
                ),
                UsedVehicleCheckItem(
                    id = "uc_odo",
                    title = "Authorized OEM Service History & Odometer Consistency",
                    detail = "Cross-check last service km & date at Bengaluru ASC against cluster reading",
                    verified = true,
                ),
                UsedVehicleCheckItem(
                    id = "uc_struct",
                    title = "No Structural Pillar / Apron Weld or Flood Silting",
                    detail = "Inspect A/B/C pillars, boot floor pan, seat rails & OBD2 airbag/ABS codes",
                    verified = false,
                ),
                UsedVehicleCheckItem(
                    id = "uc_forms",
                    title = "Signed Form 29 (x2), Form 30, PUC & Sale Receipt",
                    detail = "Mandatory for KA RTO ownership transfer within 14 days of purchase",
                    verified = false,
                ),
                UsedVehicleCheckItem(
                    id = "uc_ins",
                    title = "Motor Insurance Policy Name Endorsement (14-Day Window)",
                    detail = "Pay pro-rata NCB difference so Own-Damage cover stays legally valid",
                    verified = false,
                ),
            ),
        )
    }

    val askingPriceInr = (askingPriceInput.toIntOrNull() ?: 640000).coerceAtLeast(30000)
    val transferAndInsReserveInr = if (isDirectOwner) 4800 else 11500
    val ownerHaircutPercent = when (ownershipSerial) {
        1 -> 0.03
        2 -> 0.08
        else -> 0.14
    }
    val recommendedCounterOfferInr = (askingPriceInr * (1.0 - ownerHaircutPercent)).roundToInt()
    val verifiedCount = checks.count { it.verified }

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
                        text = "Used Vehicle & RC Transfer Auditor",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$verifiedCount / ${checks.size} Passed",
                    color = if (verifiedCount == checks.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            OutlinedTextField(
                value = askingPriceInput,
                onValueChange = { askingPriceInput = it.filter(Char::isDigit) },
                label = { Text("Seller / Used-Car Platform Asking Price (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 3).forEach { ownerNum ->
                    val suffix = when (ownerNum) {
                        1 -> "st"
                        2 -> "nd"
                        else -> "rd"
                    }
                    FilterChip(
                        selected = ownershipSerial == ownerNum,
                        onClick = { ownershipSerial = ownerNum },
                        label = { Text("$ownerNum$suffix Owner") },
                    )
                }
                FilterChip(
                    selected = isDirectOwner,
                    onClick = { isDirectOwner = !isDirectOwner },
                    label = { Text(if (isDirectOwner) "Direct Owner" else "Broker / Platform") },
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 240.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checks, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.verified) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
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
                                    checks = checks.map { if (it.id == item.id) it.copy(verified = checked) else it }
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
                    UsedAuditMetricRow("Target Counter-Offer (${ownershipSerial}-Owner)", "₹${inrFormat.format(recommendedCounterOfferInr)}", Gold)
                    UsedAuditMetricRow("KA RTO Transfer & Policy Endorsement Est.", "+₹${inrFormat.format(transferAndInsReserveInr)}", Color(0xFF90CAF9))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    UsedAuditMetricRow(
                        label = "All-In Net Acquisition Target",
                        value = "₹${inrFormat.format(recommendedCounterOfferInr + transferAndInsReserveInr)}",
                        valueColor = Color(0xFF66BB6A),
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
private fun UsedAuditMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
