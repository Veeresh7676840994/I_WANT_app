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
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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

private enum class DrivetrainTowSpec(
    val label: String,
    val mandatoryTowRule: String,
) {
    EV_OR_STRONG_HYBRID(
        label = "Electric Vehicle (EV) / Strong Hybrid",
        mandatoryTowRule = "100% Flatbed Truck Mandatory — Never wheel-lift tow (regenerative motor current damages inverter).",
    ),
    AUTOMATIC_CVT_DCT_AT(
        label = "Automatic (TC / CVT / DCT / AMT)",
        mandatoryTowRule = "Flatbed Recommended (or Dollies under Drive Wheels) — Towing in Neutral/Park overheats gearbox.",
    ),
    AWD_4WD_SUV(
        label = "AWD / 4WD SUV",
        mandatoryTowRule = "100% Flatbed Truck Mandatory — Rotating one axle while the other is lifted damages center differential.",
    ),
    MANUAL_2WD_OR_BIKE(
        label = "Manual 2WD Car / Two-Wheeler",
        mandatoryTowRule = "Flatbed or Wheel-Lift with Drive Wheels Off Ground & Handbrake Released.",
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecallAndRsaBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    onDismiss: () -> Unit,
) {
    val gold = Color(0xFFD4AF37)
    val context = LocalContext.current

    var vinNumberInput by remember { mutableStateOf("") }
    var drivetrain by remember { mutableStateOf(DrivetrainTowSpec.AUTOMATIC_CVT_DCT_AT) }
    var hasInsuranceRsaAddOn by remember { mutableStateOf(true) }
    var openRecallFound by remember { mutableStateOf(false) }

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
                Icon(Icons.Rounded.BuildCircle, contentDescription = null, tint = gold)
                Text(
                    text = "Safety Recall & Emergency RSA / Flatbed",
                    color = gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Free statutory VIN recall check & breakdown towing protocol:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = vinNumberInput,
                onValueChange = { vinNumberInput = it.uppercase().filter(Char::isLetterOrDigit).take(19) },
                label = { Text("17-Character VIN / Chassis Number (From RC / Windshield)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DrivetrainTowSpec.entries.forEach { spec ->
                    FilterChip(
                        selected = drivetrain == spec,
                        onClick = { drivetrain = spec },
                        label = { Text(spec.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Zero-Depreciation RSA Add-On Active (No NCB Impact)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Using insurer/OEM RSA for jumpstart, flat tyre, or towing does NOT reset NCB", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasInsuranceRsaAddOn,
                    onCheckedChange = { hasInsuranceRsaAddOn = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Open Manufacturer Safety Recall Flagged on SIAM", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("OEM must replace recalled parts 100% free even if standard warranty expired", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = openRecallFound,
                    onCheckedChange = { openRecallFound = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = gold),
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Towing Safety Rule: ${drivetrain.mandatoryTowRule}",
                        color = Color(0xFF90CAF9),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = if (openRecallFound) {
                            "Recall Action: Book priority free service slot with VIN (${vinNumberInput.ifBlank { "check RC" }}) & demand zero-bill job sheet."
                        } else {
                            "Highway Tip: On NH-44 / NH-275 / NH-48, dial 1033 for free NHAI patrol & crane shift to nearest toll plaza."
                        },
                        color = if (openRecallFound) Color(0xFFFFB74D) else Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { openSiamRecallPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SIAM VIN Recall Check", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { dialEmergencyHelpline(context, "1033") },
                    border = BorderStroke(1.dp, Color(0xFF66BB6A)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = Color(0xFF66BB6A), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dial NHAI 1033", color = Color(0xFF66BB6A), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color.Black),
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

private fun openSiamRecallPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.siam.in/cpage.aspx?mpgid=16&pgidtrail=85"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open SIAM Recall portal", Toast.LENGTH_SHORT).show()
    }
}

private fun dialEmergencyHelpline(context: Context, number: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "Dialer unavailable on this device", Toast.LENGTH_SHORT).show()
    }
}
