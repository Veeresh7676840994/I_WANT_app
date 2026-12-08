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
import androidx.compose.material.icons.rounded.Eco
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

private enum class EmissionStandardBand(
    val label: String,
    val privateValidityLabel: String,
    val kaFeeRangeLabel: String,
    val complianceNote: String,
) {
    BS6_UP_TO_6_YRS(
        label = "BS-VI Private (Up to 6 Yrs)",
        privateValidityLabel = "3 Years (36 Months)",
        kaFeeRangeLabel = "₹80 – ₹200 (KA Hologram)",
        complianceNote = "Applies from first renewal after 16 Nov 2026; renew within 10 days before expiry to preserve start date.",
    ),
    BS6_6_TO_10_YRS(
        label = "BS-VI Private (6–10 Yrs)",
        privateValidityLabel = "1 Year (12 Months)",
        kaFeeRangeLabel = "₹80 – ₹200 (KA Hologram)",
        complianceNote = "Annual emission test required between years 6 and 10; verify entry syncs on Vahan / mParivahan.",
    ),
    BS6_OVER_10_OR_BS4(
        label = "BS-VI (>10 Yrs) or BS-IV",
        privateValidityLabel = "6 Months",
        kaFeeRangeLabel = "₹80 – ₹200 (KA Hologram)",
        complianceNote = "Six-monthly PUC cycle; keep computer-generated hologram certificate synced in DigiLocker / mParivahan.",
    ),
    BS3_OR_OLDER(
        label = "BS-I / BS-II / BS-III",
        privateValidityLabel = "3 Months",
        kaFeeRangeLabel = "₹80 – ₹200 (KA Hologram)",
        complianceNote = "Quarterly emission check required; avoid lapsed PUC to prevent Section 190(2) enforcement.",
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PucComplianceBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var vrnInput by remember { mutableStateOf("KA01AB1234") }
    var emissionBand by remember { mutableStateOf(EmissionStandardBand.BS6_UP_TO_6_YRS) }
    var renewedWithin10DaysBeforeExpiry by remember { mutableStateOf(true) }
    var syncedOnVahanAndMparivahan by remember { mutableStateOf(true) }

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
                Icon(Icons.Rounded.Eco, contentDescription = null, tint = Color(0xFF66BB6A))
                Text(
                    text = "2026 PUC Validity & Emission Guard",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Nov 2026 MoRTH validity cycles & Karnataka PUC verification:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = vrnInput,
                onValueChange = { vrnInput = it.uppercase().filter(Char::isLetterOrDigit).take(11) },
                label = { Text("Vehicle Registration Number (VRN)") },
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
                EmissionStandardBand.entries.forEach { band ->
                    FilterChip(
                        selected = emissionBand == band,
                        onClick = { emissionBand = band },
                        label = { Text(band.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Renew Within 10 Days Prior to Expiry", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Preserves old expiry date as start date; post-expiry starts on renewal date", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = renewedWithin10DaysBeforeExpiry,
                    onCheckedChange = { renewedWithin10DaysBeforeExpiry = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Computer-Generated Hologram PUC Synced on Vahan", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Confirms emission test uploaded to Vahan & mParivahan database", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = syncedOnVahanAndMparivahan,
                    onCheckedChange = { syncedOnVahanAndMparivahan = it },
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
                    PucMetricRow("Applicable PUC Validity", emissionBand.privateValidityLabel, Color(0xFF66BB6A))
                    PucMetricRow("Karnataka Testing Fee Benchmark", emissionBand.kaFeeRangeLabel, Gold)
                    PucMetricRow("Non-Compliance Statutory Risk", "Section 190(2) (Up to ₹10,000)", Color(0xFFFFB74D))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = emissionBand.complianceNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openParivahanPucPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Verify / Download PUC on Parivahan Portal", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun PucMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanPucPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://puc.parivahan.gov.in/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan PUC portal", Toast.LENGTH_SHORT).show()
    }
}
