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
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Thunderstorm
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

private enum class EmergencyDrivetrainType(
    val label: String,
    val towRequirement: String,
    val criticalStopRule: String,
    val hydroLockExposureInr: Int,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (Bike / Scooter)",
        towRequirement = "Trolley / Flatbed Pickup (Avoid Dragging Locked Wheel)",
        criticalStopRule = "Do NOT kick-start or self-start if exhaust or air-box was submerged; drain water & inspect air filter/spark plug first.",
        hydroLockExposureInr = 18000,
    ),
    MANUAL_ICE_CAR(
        label = "Manual Petrol / Diesel Car",
        towRequirement = "Flatbed Tow Preferred (Front-Lift Only If FWD & Neutral Unlocked)",
        criticalStopRule = "NEVER crank or restart a stalled engine in standing water—cranking bends connecting rods & voids standard engine claims.",
        hydroLockExposureInr = 135000,
    ),
    AUTOMATIC_OR_AWD_CAR(
        label = "Automatic / DCT / CVT / AWD SUV",
        towRequirement = "Mandatory Flatbed Tow Truck Only (Zero Wheel-Lift Dragging)",
        criticalStopRule = "Do NOT restart after water stall & never tow with driven wheels on the road; insist on a flatbed recovery truck.",
        hydroLockExposureInr = 210000,
    ),
    ELECTRIC_VEHICLE(
        label = "Electric Vehicle (EV)",
        towRequirement = "Mandatory Flatbed Tow Truck Only (Never Tow With Wheels Rolling)",
        criticalStopRule = "Do NOT power-cycle repeatedly if HV isolation/water warning triggers; exit safely to high ground & request EV-certified flatbed.",
        hydroLockExposureInr = 320000,
    ),
}

private data class MonsoonRsaEmergencyChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonsoonRsaEmergencyBottomSheet(
    vehicleTitle: String = "Monsoon & RSA Emergency Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var drivetrain by remember { mutableStateOf(EmergencyDrivetrainType.AUTOMATIC_OR_AWD_CAR) }
    var engineProtectAddonActive by remember { mutableStateOf(true) }
    var rsaHelplineInput by remember { mutableStateOf("1800-103-5555") }

    var checklist by remember {
        mutableStateOf(
            listOf(
                MonsoonRsaEmergencyChecklistItem(
                    id = "rsa_no_crank_photo",
                    title = "Never Restart Submerged Engine + Capture Timestamped Water-Level Photos",
                    detail = "Proves accidental water ingress & prevents consequential-damage claim rejection",
                    ready = true,
                ),
                MonsoonRsaEmergencyChecklistItem(
                    id = "rsa_wiper_tyre_drain",
                    title = "Inspect Tyre Tread (>2.5 mm), Wiper Blades, Defogger & Cowl/Sunroof Drains",
                    detail = "Prevents hydroplaning on ORR/highways & cabin/ECU water seepage in heavy rain",
                    ready = true,
                ),
                MonsoonRsaEmergencyChecklistItem(
                    id = "rsa_flatbed_claim_log",
                    title = "Book Flatbed RSA Tow & Intimate Insurer Claim Before Workshop Teardown",
                    detail = "Keep policy number, RC copy & workshop drop-off acknowledgment synced in vault",
                    ready = false,
                ),
            ),
        )
    }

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
                    Icon(Icons.Rounded.Thunderstorm, contentDescription = null, tint = Color(0xFF64B5F6))
                    Text(
                        text = "Monsoon & RSA Emergency Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / ${checklist.size} Ready",
                    color = if (readyCount == checklist.size) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Hydro-lock prevention, flatbed tow protocol & Bengaluru monsoon checks:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EmergencyDrivetrainType.entries.forEach { option ->
                    FilterChip(
                        selected = drivetrain == option,
                        onClick = { drivetrain = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = rsaHelplineInput,
                onValueChange = { rsaHelplineInput = it.filter { ch -> ch.isDigit() || ch == '-' || ch == '+' }.take(16) },
                label = { Text("Saved OEM / Insurer RSA Helpline") },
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
                    Text("Engine Hydrostatic / Battery Protect Add-On Active", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Covers internal water-ingress repair when engine was not cranked", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = engineProtectAddonActive,
                    onCheckedChange = { engineProtectAddonActive = it },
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
                    MonsoonMetricRow(
                        label = "Recovery Spec & Uninsured Hydro-Lock Risk",
                        value = "~₹${inrFormat.format(drivetrain.hydroLockExposureInr)} Exposure",
                        valueColor = if (engineProtectAddonActive) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    MonsoonMetricRow(
                        label = "Mandatory Tow Protocol",
                        value = drivetrain.towRequirement,
                        valueColor = Gold,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = drivetrain.criticalStopRule,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { dialRsaHelpline(context, rsaHelplineInput) },
                    border = BorderStroke(1.dp, Color(0xFF64B5F6)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.PhoneInTalk, contentDescription = null, tint = Color(0xFF64B5F6), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dial RSA Help", color = Color(0xFF64B5F6), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareMonsoonRsaCard(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            drivetrainLabel = drivetrain.label,
                            towSpec = drivetrain.towRequirement,
                            helpline = rsaHelplineInput,
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share SOS Card", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun MonsoonMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun dialRsaHelpline(context: Context, phoneNumber: String) {
    val sanitized = phoneNumber.filter { it.isDigit() || it == '+' }
    if (sanitized.isBlank()) {
        Toast.makeText(context, "Enter a valid RSA helpline number first", Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No dialer app available", Toast.LENGTH_SHORT).show()
    }
}

private fun shareMonsoonRsaCard(
    context: Context,
    vehicleTitle: String,
    drivetrainLabel: String,
    towSpec: String,
    helpline: String,
) {
    val summary = """
        I WANT — Monsoon Waterlogging & RSA Emergency Card
        Vehicle: $vehicleTitle | Drivetrain: $drivetrainLabel
        Tow Protocol: $towSpec
        RSA Helpline: $helpline
        CRITICAL RULE: Do NOT crank or restart a submerged engine; take water-level photos & request flatbed recovery.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Emergency Card via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
