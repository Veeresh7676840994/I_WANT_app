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
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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

private data class PdiCheckpointItem(
    val id: String,
    val title: String,
    val detail: String,
    val passed: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryPdiAuditBottomSheet(
    vehicleTitle: String = "New Vehicle Allocation",
    dealershipName: String = "Bengaluru Authorized Dealership",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var vinInput by remember { mutableStateOf("MA3EUA61S00T48291") }
    var odometerKmInput by remember { mutableStateOf("28") }
    var tireDotWeekYearInput by remember { mutableStateOf("3826") }
    var holdRtoConsentUntilPdiPass by remember { mutableStateOf(true) }

    var checkpoints by remember {
        mutableStateOf(
            listOf(
                PdiCheckpointItem(
                    id = "pdi_vin",
                    title = "17-Char VIN Stamping & Manufacturing Month Verified",
                    detail = "Match firewall/B-pillar VIN against Form 22 & confirm stock is < 90 days old",
                    passed = true,
                ),
                PdiCheckpointItem(
                    id = "pdi_paint",
                    title = "Daylight Paint, Panel Gaps & Glass Date Codes",
                    detail = "Inspect bumpers, doors, roof & factory glass etching for transit repainting",
                    passed = true,
                ),
                PdiCheckpointItem(
                    id = "pdi_odo",
                    title = "Odometer ≤ 60 km & Connected App / ECU Check",
                    detail = "Confirm ABS/airbag fuses intact & zero warning lights on ignition",
                    passed = false,
                ),
                PdiCheckpointItem(
                    id = "pdi_tires",
                    title = "All 5 Tires (Incl. Spare) Match DOT Week & Brand",
                    detail = "Verify spare wheel, jack, warning triangle & first-aid kit in boot",
                    passed = false,
                ),
                PdiCheckpointItem(
                    id = "pdi_docs",
                    title = "Tax Invoice, Form 21, Form 22, Insurance & Active FASTag",
                    detail = "Confirm HSRP plate rivet booking & active VRN-linked FASTag wallet",
                    passed = false,
                ),
            ),
        )
    }

    val odoKm = odometerKmInput.toIntOrNull() ?: 28
    val isOdoSafe = odoKm <= 60
    val passedCount = checkpoints.count { it.passed }
    val allPassed = passedCount == checkpoints.size && isOdoSafe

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
                    Icon(Icons.AutoMirrored.Rounded.FactCheck, contentDescription = null, tint = Gold)
                    Text(
                        text = "Showroom PDI & VIN Handover Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$passedCount / ${checkpoints.size} Verified",
                    color = if (allPassed) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Inspect stockyard unit before authorizing Vahan registration:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = vinInput,
                onValueChange = { vinInput = it.uppercase().filter(Char::isLetterOrDigit).take(17) },
                label = { Text("17-Character Chassis / VIN Number (${vinInput.length}/17)") },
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
                OutlinedTextField(
                    value = odometerKmInput,
                    onValueChange = { odometerKmInput = it.filter(Char::isDigit).take(4) },
                    label = { Text("Odometer (km)") },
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
                    value = tireDotWeekYearInput,
                    onValueChange = { tireDotWeekYearInput = it.filter(Char::isDigit).take(4) },
                    label = { Text("Tire DOT (WWYY)") },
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hold Form 20 RTO Sign-Off Until PDI Passes", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Never allow Vahan registration before physically inspecting your allocated VIN", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = holdRtoConsentUntilPdiPass,
                    onCheckedChange = { holdRtoConsentUntilPdiPass = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 220.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checkpoints, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.passed) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.passed,
                                onCheckedChange = { checked ->
                                    checkpoints = checkpoints.map { if (it.id == item.id) it.copy(passed = checked) else it }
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

            if (!isOdoSafe) {
                Text(
                    text = "Alert: Odometer reads $odoKm km (>60 km). Demand written explanation or fresh VIN allocation.",
                    color = Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            OutlinedButton(
                onClick = {
                    sharePdiLockCertificate(
                        context = context,
                        dealershipName = dealershipName,
                        vehicleTitle = vehicleTitle,
                        vin = vinInput,
                        odoKm = odoKm,
                        tireDot = tireDotWeekYearInput,
                        passedCount = passedCount,
                        totalCount = checkpoints.size,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Timestamped VIN & PDI Sign-Off with Dealer", color = Gold, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (allPassed) Color(0xFF2E7D32) else Gold,
                    contentColor = if (allPassed) Color.White else Color.Black,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text(
                    text = if (allPassed) "VIN & PDI Approved for Registration ✓" else "Save PDI Progress",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

private fun sharePdiLockCertificate(
    context: Context,
    dealershipName: String,
    vehicleTitle: String,
    vin: String,
    odoKm: Int,
    tireDot: String,
    passedCount: Int,
    totalCount: Int,
) {
    val summary = """
        PDI & VIN Allocation Record — $dealershipName
        Vehicle: $vehicleTitle | Allocated VIN: $vin
        Odometer at PDI: $odoKm km | Tire DOT Code: $tireDot | Checkpoints Verified: $passedCount/$totalCount
        Please proceed with Vahan registration strictly against VIN $vin and share the Form 20 receipt & HSRP booking confirmation.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Send VIN & PDI Record via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
