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
import androidx.compose.material.icons.rounded.Badge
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

private enum class SarathiDlServiceType(
    val label: String,
    val baseGovtFeeInr: Int,
    val smartCardFeeInr: Int,
    val turnaroundNote: String,
) {
    DL_RENEWAL_ON_TIME(
        label = "KA Driving Licence Renewal (On Time / Within 1-Yr Window)",
        baseGovtFeeInr = 200,
        smartCardFeeInr = 200,
        turnaroundNote = "Faceless Aadhaar-authenticated Sarathi filing; Bengaluru RTO dispatches Smart Card in ~7–14 days.",
    ),
    DL_RENEWAL_LATE_OVER_1_YR(
        label = "KA Driving Licence Renewal (>1 Year Past Expiry)",
        baseGovtFeeInr = 500,
        smartCardFeeInr = 200,
        turnaroundNote = "Late penalty applies (+₹300/yr delay) and Bengaluru RTO requires a mandatory driving retest.",
    ),
    INTERNATIONAL_DRIVING_PERMIT(
        label = "International Driving Permit (IDP — Form 4A, Valid 1 Yr)",
        baseGovtFeeInr = 1000,
        smartCardFeeInr = 0,
        turnaroundNote = "Requires valid Indian DL, Passport, Visa/Ticket & Form 1A Medical Certificate; accepted in 150+ countries.",
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrivingLicenceAndIdpBottomSheet(
    driverTitle: String = "Bengaluru Driver Profile (KA-01)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var serviceType by remember { mutableStateOf(SarathiDlServiceType.DL_RENEWAL_ON_TIME) }
    var applicantAge40OrAbove by remember { mutableStateOf(false) }
    var aadhaarMobileLinked by remember { mutableStateOf(true) }
    var digiLockerRefreshNoted by remember { mutableStateOf(true) }

    val requiresForm1AMedical = applicantAge40OrAbove || serviceType == SarathiDlServiceType.INTERNATIONAL_DRIVING_PERMIT
    val totalOfficialFeeInr = serviceType.baseGovtFeeInr + serviceType.smartCardFeeInr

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
                Icon(Icons.Rounded.Badge, contentDescription = null, tint = Gold)
                Text(
                    text = "KA Driving Licence & IDP Permit Planner",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$driverTitle • Sarathi Parivahan contactless renewal, Form 1A & IDP fees:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SarathiDlServiceType.entries.forEach { option ->
                    FilterChip(
                        selected = serviceType == option,
                        onClick = { serviceType = option },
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
                    Text("Applicant Aged 40+ Years (Or Applying for IDP)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Triggers mandatory Form 1A Medical Certificate from an authorized doctor", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = applicantAge40OrAbove,
                    onCheckedChange = { applicantAge40OrAbove = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Aadhaar Linked to Active Mobile Number", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Enables contactless e-KYC without standing in Bengaluru RTO queues", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = aadhaarMobileLinked,
                    onCheckedChange = { aadhaarMobileLinked = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Re-Fetch DL in DigiLocker / mParivahan After Approval", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Delete & re-pull issued DL 3–5 days after dispatch so new expiry date syncs", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = digiLockerRefreshNoted,
                    onCheckedChange = { digiLockerRefreshNoted = it },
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
                    DlMetricRow("Official Sarathi Parivahan Fee", "₹${inrFormat.format(totalOfficialFeeInr)}", Gold)
                    DlMetricRow(
                        label = "Medical Fitness Certificate (Form 1A)",
                        value = if (requiresForm1AMedical) "Mandatory (Upload Signed Scan)" else "Self-Declaration (Form 1) Only",
                        valueColor = if (requiresForm1AMedical) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = serviceType.turnaroundNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openSarathiKarnatakaPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Official Sarathi Karnataka DL Portal", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun DlMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openSarathiKarnatakaPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://sarathi.parivahan.gov.in/sarathiservice/stateSelectBean.do"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Sarathi Parivahan", Toast.LENGTH_SHORT).show()
    }
}
