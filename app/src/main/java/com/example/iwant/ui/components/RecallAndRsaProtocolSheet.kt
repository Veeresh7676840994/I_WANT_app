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
import androidx.compose.material.icons.rounded.CarCrash
import androidx.compose.material.icons.rounded.Share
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

private enum class RecallTowSpec(
    val label: String,
    val mandatoryTowProtocol: String,
    val damageRiskWarning: String,
) {
    AUTOMATIC_DCT_CVT_AT(
        label = "Automatic (DCT / CVT / Torque Converter / AMT)",
        mandatoryTowProtocol = "Mandatory Hydraulic Flatbed Truck (All 4 Wheels Off Ground)",
        damageRiskWarning = "Towing with drive wheels rolling without engine oil pressure overheats & destroys DCT/CVT internals.",
    ),
    ELECTRIC_EV_HYBRID(
        label = "Electric Vehicle (EV) / Strong Hybrid",
        mandatoryTowProtocol = "Mandatory Flatbed Truck Only + Engage Transport/Tow Mode",
        damageRiskWarning = "Spinning permanent-magnet drive wheels generates back-EMF current that can fry the inverter/BMS.",
    ),
    AWD_4X4_SUV(
        label = "AWD / Full-Time 4x4 SUV",
        mandatoryTowProtocol = "Mandatory Full Flatbed Carrier (Never Two-Wheel Dolly)",
        damageRiskWarning = "Two-wheel towing shears the center differential / transfer case viscous coupling.",
    ),
    MANUAL_2WD_BIKE(
        label = "Manual 2WD Car / Two-Wheeler",
        mandatoryTowProtocol = "Flatbed Preferred (or Wheel-Lift on Driven Axle in Neutral)",
        damageRiskWarning = "Release parking brake & verify steering lock is disengaged before loading.",
    ),
}

private data class RecallRsaCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val completed: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecallAndRsaProtocolBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var vinInput by remember { mutableStateOf("") }
    var drivetrain by remember { mutableStateOf(RecallTowSpec.AUTOMATIC_DCT_CVT_AT) }
    var hasActiveOemOrInsurerRsa by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                RecallRsaCheckItem(
                    id = "rec_siam_vin",
                    title = "Query 17-Char VIN on SIAM / OEM Recall Portal (100% Free Part Replacement)",
                    detail = "MV Act Sec 110A mandates zero-cost safety recall fixes even after warranty expires",
                    completed = true,
                ),
                RecallRsaCheckItem(
                    id = "rsa_flatbed_req",
                    title = "Specify 'Hydraulic Flatbed Required' & Share Live GPS Pin with RSA Desk",
                    detail = "Refuse hook/chain or 2-wheel lift cranes for Automatic, AWD, or EV vehicles",
                    completed = true,
                ),
                RecallRsaCheckItem(
                    id = "rsa_walkaround",
                    title = "Record 360° Timestamped Video & Odometer Photo Before Winching onto Flatbed",
                    detail = "Protects against bumper/underbody transit scratches & logs RSA Job Sheet ID",
                    completed = false,
                ),
                RecallRsaCheckItem(
                    id = "rsa_flood_rule",
                    title = "Monsoon Stalling Rule: Never Restart Engine in Waterlogged Underpass",
                    detail = "Cranking a stalled engine causes hydrostatic lock & gives insurer grounds to reject claim",
                    completed = false,
                ),
            ),
        )
    }

    val cleanVin = vinInput.trim().uppercase()
    val vinLengthValid = cleanVin.length == 17
    val completedCount = checklist.count { it.completed }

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
                    Icon(Icons.Rounded.CarCrash, contentDescription = null, tint = Gold)
                    Text(
                        text = "Safety Recall & Flatbed RSA Guard",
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
                text = "$vehicleTitle • SIAM VIN recall lookup & drivetrain-safe flatbed towing protocol:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = cleanVin,
                onValueChange = { vinInput = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(17) },
                label = { Text("17-Char VIN / Chassis Number (${cleanVin.length}/17)") },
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
                RecallTowSpec.entries.forEach { spec ->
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
                    Text("Active OEM Warranty RSA or Motor Insurance RSA Add-On", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Using insurer RSA add-on does NOT forfeit your motor policy No Claim Bonus (NCB)", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveOemOrInsurerRsa,
                    onCheckedChange = { hasActiveOemOrInsurerRsa = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 185.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.completed) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.completed,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(completed = checked) else it }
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
                    RecallMetricRow("Required Tow Equipment", drivetrain.mandatoryTowProtocol, Gold)
                    RecallMetricRow(
                        label = "VIN Recall Check Readiness",
                        value = if (vinLengthValid) "17-Char VIN Ready for SIAM Lookup" else "Enter 17-Char VIN from RC / Windshield",
                        valueColor = if (vinLengthValid) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = drivetrain.damageRiskWarning,
                        color = Color(0xFFFFB74D),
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
                    onClick = {
                        shareRsaDispatchCard(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            vin = cleanVin.ifBlank { "Check RC Smart Card" },
                            drivetrainLabel = drivetrain.label,
                            towInstruction = drivetrain.mandatoryTowProtocol,
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Flatbed RSA Card", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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

private fun openSiamRecallPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.siam.in/VehicleRecall.aspx?mpgid=23&pgidtrail=25"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open SIAM Recall portal", Toast.LENGTH_SHORT).show()
    }
}

private fun shareRsaDispatchCard(
    context: Context,
    vehicleTitle: String,
    vin: String,
    drivetrainLabel: String,
    towInstruction: String,
) {
    val dispatchNote = """
        I WANT — Emergency RSA Flatbed Dispatch Brief
        Vehicle: $vehicleTitle
        VIN / Chassis: $vin
        Drivetrain: $drivetrainLabel
        Mandatory Equipment: $towInstruction
        Note: Do not dispatch a 2-wheel lift crane; confirm flatbed arrival ETA and drop workshop location.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, dispatchNote)
    }
    val chooser = Intent.createChooser(sendIntent, "Share RSA Dispatch Brief via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
