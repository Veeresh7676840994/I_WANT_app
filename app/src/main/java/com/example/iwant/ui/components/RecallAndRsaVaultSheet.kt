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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.HealthAndSafety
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

private enum class RecoveryDrivetrainType(
    val label: String,
    val mandatoryTowMethod: String,
    val warningNote: String,
) {
    EV_OR_AUTOMATIC(
        label = "EV / DCT / CVT / Automatic / AWD",
        mandatoryTowMethod = "100% Flatbed Truck Only",
        warningNote = "Never allow two-wheel dolly/chain towing — damages EV motor/inverter or automatic transmission.",
    ),
    MANUAL_TWO_WHEEL_DRIVE(
        label = "Manual Transmission (FWD / RWD / 2W)",
        mandatoryTowMethod = "Flatbed or Wheel-Lift (Drive Wheels Off Ground)",
        warningNote = "Ensure handbrake is disengaged and towing hook is threaded into factory bumper eye.",
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecallAndRsaVaultBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    defaultVin: String = "MA3EUA61S00T48291",
    defaultOemRsaNumber: String = "18001021800",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var vinInput by remember { mutableStateOf(defaultVin) }
    var oemRsaNumberInput by remember { mutableStateOf(defaultOemRsaNumber) }
    var drivetrainType by remember { mutableStateOf(RecoveryDrivetrainType.EV_OR_AUTOMATIC) }
    var hasZeroDepRsaAddon by remember { mutableStateOf(true) }
    var otaAndEcuUpdatedAtService by remember { mutableStateOf(true) }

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
                Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = Color(0xFF66BB6A))
                Text(
                    text = "VIN Recall Check & 24x7 RSA Vault",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Free MoRTH safety recall audit & flatbed emergency dispatch:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = vinInput,
                onValueChange = { vinInput = it.uppercase().filter(Char::isLetterOrDigit).take(17) },
                label = { Text("17-Char VIN / Chassis Number (For Vahan Recall Lookup)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            OutlinedTextField(
                value = oemRsaNumberInput,
                onValueChange = { oemRsaNumberInput = it.filter(Char::isDigit).take(15) },
                label = { Text("Official OEM / Insurer 24x7 RSA Toll-Free Number") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                RecoveryDrivetrainType.entries.forEach { option ->
                    FilterChip(
                        selected = drivetrainType == option,
                        onClick = { drivetrainType = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Zero-to-Zero RSA & Key/Flat-Tire Cover Active", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Covers up to 100 km free flatbed recovery + minor onsite jumpstart", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasZeroDepRsaAddon,
                    onCheckedChange = { hasZeroDepRsaAddon = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Log ECU / BMS Firmware Version at Every Service", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Prevents service centers from skipping free safety/recall campaigns", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = otaAndEcuUpdatedAtService,
                    onCheckedChange = { otaAndEcuUpdatedAtService = it },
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
                    RecallMetricRow("Required Tow Protocol", drivetrainType.mandatoryTowMethod, Gold)
                    RecallMetricRow("Safety Recall Replacement Cost", "₹0 (Mandatory OEM Free Fix)", Color(0xFF66BB6A))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = drivetrainType.warningNote,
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
                    onClick = { dialOfficialRsa(context, oemRsaNumberInput) },
                    border = BorderStroke(1.dp, Color(0xFF66BB6A)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = Color(0xFF66BB6A), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call OEM RSA", color = Color(0xFF66BB6A), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { openVahanRecallPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Vahan Recall", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun RecallMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun dialOfficialRsa(context: Context, phoneNumber: String) {
    val cleanNumber = phoneNumber.filter(Char::isDigit)
    if (cleanNumber.isEmpty()) {
        Toast.makeText(context, "Enter a valid RSA toll-free number first", Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No phone dialer found", Toast.LENGTH_SHORT).show()
    }
}

private fun openVahanRecallPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahaneservice/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Vahan portal", Toast.LENGTH_SHORT).show()
    }
}
