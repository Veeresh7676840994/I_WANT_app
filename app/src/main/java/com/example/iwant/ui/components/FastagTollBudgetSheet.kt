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

private enum class TollVehicleClass(
    val label: String,
    val oneWayCorridorBenchmarkInr: Int,
    val tagShieldNote: String,
) {
    PRIVATE_CAR_LMV("Car / SUV (VC4 — Express / Highway)", 320, "Keep auto-recharge active above minimum threshold so lane cameras read smoothly without blacklist holds."),
    TWO_WHEELER_NOTE("Two-Wheeler (Tolled Lanes Vary by Route)", 0, "Most two-wheelers use dedicated non-tolled lanes on standard highways; check specific expressway/bridge access rules."),
}

private data class FastagTollCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FastagTollBudgetBottomSheet(
    vehicleTitle: String = "FASTag & Toll Audit (Bengaluru)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleClass by remember { mutableStateOf(TollVehicleClass.PRIVATE_CAR_LMV) }
    var currentBalanceInput by remember { mutableStateOf("650") }
    var roundTripsPerMonth by remember { mutableIntStateOf(4) }
    var kycAndVrnSynced by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                FastagTollCheckItem(
                    id = "tag_kyc_vrn",
                    title = "Verify FASTag KYC, Active Status & Exact VRN Match on Tag",
                    detail = "Prevents lane blacklisting, wrong-vehicle tag mix-ups & KYC freeze notices",
                    ready = true,
                ),
                FastagTollCheckItem(
                    id = "tag_windshield_clear",
                    title = "Keep Inner Windscreen RFID Tag Clean & Unobstructed by Sunfilm",
                    detail = "Improper placement or dark metallic tint can cause reader misses at toll gates",
                    ready = true,
                ),
                FastagTollCheckItem(
                    id = "tag_sale_unlink",
                    title = "De-Link or Transfer FASTag Immediately Upon Vehicle Sale (Form 29/30)",
                    detail = "Stops post-sale highway toll debits from hitting your bank or wallet balance",
                    ready = false,
                ),
            ),
        )
    }

    val currentBalanceInr = (currentBalanceInput.toIntOrNull() ?: 650).coerceAtLeast(0)
    val recommendedSafetyBufferInr = if (vehicleClass == TollVehicleClass.PRIVATE_CAR_LMV) 500 else 0
    val shortfallToBufferInr = (recommendedSafetyBufferInr - currentBalanceInr).coerceAtLeast(0)
    val monthlyCorridorSpendInr = vehicleClass.oneWayCorridorBenchmarkInr * 2 * roundTripsPerMonth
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
                        text = "FASTag & Toll Budget Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / ${checklist.size} Ready",
                    color = if (readyCount == checklist.size && shortfallToBufferInr == 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Balance buffer, monthly highway toll budget & tag hygiene:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TollVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = currentBalanceInput,
                    onValueChange = { currentBalanceInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Tag Balance (₹)") },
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
                    modifier = Modifier.weight(1.3f),
                ) {
                    listOf(2, 4, 8, 12).forEach { trips ->
                        FilterChip(
                            selected = roundTripsPerMonth == trips,
                            onClick = { roundTripsPerMonth = trips },
                            label = { Text("${trips}x/mo", style = MaterialTheme.typography.labelSmall) },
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
                    Text("FASTag KYC & VRN Link Verified", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Keeps tag active & prevents unexpected blacklist blocks at highway plazas", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = kycAndVrnSynced,
                    onCheckedChange = { kycAndVrnSynced = it },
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
                    FastagMetricRow(
                        label = "Recommended Recharge Top-Up Now",
                        value = if (shortfallToBufferInr > 0) "Top Up ₹${inrFormat.format(shortfallToBufferInr)} (Target ₹${inrFormat.format(recommendedSafetyBufferInr)})" else "Buffer Healthy (₹${inrFormat.format(currentBalanceInr)})",
                        valueColor = if (shortfallToBufferInr > 0) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    FastagMetricRow(
                        label = "Est. Monthly Toll Budget ($roundTripsPerMonth Round Trips)",
                        value = "~₹${inrFormat.format(monthlyCorridorSpendInr)} / mo",
                        valueColor = Gold,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = vehicleClass.tagShieldNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareFastagSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        balanceFormatted = inrFormat.format(currentBalanceInr),
                        topUpFormatted = inrFormat.format(shortfallToBufferInr),
                        monthlyBudgetFormatted = inrFormat.format(monthlyCorridorSpendInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share FASTag & Toll Budget", color = Gold, fontWeight = FontWeight.Bold)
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

private fun shareFastagSummary(
    context: Context,
    vehicleTitle: String,
    balanceFormatted: String,
    topUpFormatted: String,
    monthlyBudgetFormatted: String,
) {
    val summary = """
        I WANT — FASTag & Highway Toll Budget
        Vehicle: $vehicleTitle | Current Tag Balance: ₹$balanceFormatted
        Suggested Top-Up: ₹$topUpFormatted | Est. Monthly Corridor Toll: ₹$monthlyBudgetFormatted/mo
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share FASTag Summary via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
