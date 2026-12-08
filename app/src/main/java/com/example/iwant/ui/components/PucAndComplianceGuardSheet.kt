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

private enum class EmissionAndAgeProfile(
    val label: String,
    val pucValidityLabel: String,
    val renewalWindowNote: String,
) {
    EV_ZERO_EMISSION(
        label = "Electric Vehicle (EV)",
        pucValidityLabel = "Exempt (Zero Tailpipe)",
        renewalWindowNote = "EVs are permanently exempt from PUC under amended CMVR Rule 115(7).",
    ),
    BS6_UNDER_6_YRS(
        label = "BS-VI Private (0–6 Yrs Old)",
        pucValidityLabel = "3 Years (New Nov 2026 Rule)",
        renewalWindowNote = "Renew within 10 days prior to expiry to carry forward your exact expiry date.",
    ),
    BS6_6_TO_10_YRS(
        label = "BS-VI Private (6–10 Yrs Old)",
        pucValidityLabel = "1 Year",
        renewalWindowNote = "Linked to Vahan; expired PUC auto-flagged at Bengaluru ANPR & FASTag plazas.",
    ),
    BS6_OVER_10_OR_BS4(
        label = "BS-VI (>10 Yrs) or BS-IV",
        pucValidityLabel = "6 Months",
        renewalWindowNote = "Non-compliance carries up to ₹10,000 fine + 3-month licence suspension.",
    ),
    PRE_BS4_LEGACY(
        label = "BS-I / BS-II / BS-III",
        pucValidityLabel = "3 Months (Tightened 2026)",
        renewalWindowNote = "Tightened from 6 months to 3 months in Nov 2026; repeated fails trigger scrappage.",
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PucAndComplianceGuardBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var profile by remember { mutableStateOf(EmissionAndAgeProfile.BS6_UNDER_6_YRS) }
    var offencesThisCalendarYear by remember { mutableIntStateOf(1) }
    var mobileUpdatedOnParivahan by remember { mutableStateOf(true) }
    var digiLockerSynced by remember { mutableStateOf(true) }

    val remainingOffenceBuffer = (5 - offencesThisCalendarYear).coerceAtLeast(0)
    val isLicenceAtRisk = offencesThisCalendarYear >= 4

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
                    text = "2026 PUC Validity & Rule 21 Guard",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • CMVR Nov 2026 PUC cycle & 5-offence licence suspension check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EmissionAndAgeProfile.entries.forEach { option ->
                    FilterChip(
                        selected = profile == option,
                        onClick = { profile = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 1, 3, 4, 5).forEach { count ->
                    FilterChip(
                        selected = offencesThisCalendarYear == count,
                        onClick = { offencesThisCalendarYear = count },
                        label = { Text("$count Offences/Yr") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Mobile Number Linked on Parivahan Vahan", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Ensures e-challans arrive within 3 days so you don't miss the 45-day contest clock", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = mobileUpdatedOnParivahan,
                    onCheckedChange = { mobileUpdatedOnParivahan = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("RC, DL, Insurance & PUC Synced in DigiLocker / mParivahan", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Legally valid digital documents across Bengaluru traffic checkpoints", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = digiLockerSynced,
                    onCheckedChange = { digiLockerSynced = it },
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
                    ComplianceRow("2026 Statutory PUC Validity", profile.pucValidityLabel, Gold)
                    ComplianceRow(
                        label = "Rule 21 Licence Disqualification Status",
                        value = if (offencesThisCalendarYear >= 5) {
                            "5/5 Triggered — Hearing Risk!"
                        } else {
                            "$offencesThisCalendarYear/5 ($remainingOffenceBuffer buffer left in 2026)"
                        },
                        valueColor = if (isLicenceAtRisk) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = profile.renewalWindowNote,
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
                Text("Verify PUC & Mobile Link on Official Parivahan", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun ComplianceRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanPucPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://puc.parivahan.gov.in/puc/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan PUC portal", Toast.LENGTH_SHORT).show()
    }
}
