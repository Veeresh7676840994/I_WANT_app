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
import androidx.compose.material.icons.rounded.ContactEmergency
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

private enum class DrivingLicenceServiceTrack(
    val label: String,
    val baseRule32FeeInr: Int,
    val trackGuidance: String,
) {
    NON_TRANSPORT_RENEWAL(
        label = "Non-Transport DL Renewal (MCWG / LMV)",
        baseRule32FeeInr = 400,
        trackGuidance = "Apply on Parivahan Sarathi up to 1 year before or within 1 year after expiry; Form 1 self-declaration suffices below age 40, while Form 1A (registered medical practitioner) is mandatory at age 40+.",
    ),
    TRANSPORT_COMMERCIAL_RENEWAL(
        label = "Transport / Commercial DL Renewal (5-Yr Cycle)",
        baseRule32FeeInr = 400,
        trackGuidance = "Transport licences renew every 5 years (3 years for hazardous goods) and mandatorily require Form 1A medical fitness certification regardless of applicant age.",
    ),
    INTERNATIONAL_DRIVING_PERMIT_IDP(
        label = "International Driving Permit (IDP — Form 4A / 1-Yr)",
        baseRule32FeeInr = 1000,
        trackGuidance = "Valid for 1 year (or until Indian DL expiry, whichever is earlier); submit valid Indian DL, passport, visa/travel proof, Form 1A medical certificate & Rule 32 ₹1,000 fee on Sarathi.",
    ),
}

private enum class DlExpiryGapWindow(
    val label: String,
    val additionalPenaltyInr: Int,
    val requiresFreshDrivingTest: Boolean,
    val windowGuidance: String,
) {
    PRE_EXPIRY_OR_WITHIN_30_DAYS(
        label = "Pre-Expiry (≤1 Yr Ahead) or Within 30-Day Grace",
        additionalPenaltyInr = 0,
        requiresFreshDrivingTest = false,
        windowGuidance = "Zero late penalty and no driving re-test; eligible for contactless Aadhaar-OTP Sarathi processing at your KA RTO when Form 1/1A is clean.",
    ),
    EXPIRED_31_DAYS_TO_1_YEAR(
        label = "Expired 31 Days – 1 Year (Late Penalty, No Re-Test)",
        additionalPenaltyInr = 300,
        requiresFreshDrivingTest = false,
        windowGuidance = "Under MV Act Sec 15, renewal between 31 days and 1 year post-expiry incurs a late fee (₹300+) but exempts you from repeating the RTO driving test.",
    ),
    EXPIRED_OVER_1_YEAR(
        label = "Expired > 1 Year (Compounding Penalty + Mandatory Re-Test)",
        additionalPenaltyInr = 1300,
        requiresFreshDrivingTest = true,
        windowGuidance = "Applying more than 1 year after expiry triggers ₹1,000/year compounding penalty plus a mandatory physical driving competence re-test at the KA RTO test track.",
    ),
}

private data class SarathiDlCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrivingLicenceSarathiGuardBottomSheet(
    holderTitle: String = "Driving Licence & IDP Guard (Sarathi KA)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var serviceTrack by remember { mutableStateOf(DrivingLicenceServiceTrack.NON_TRANSPORT_RENEWAL) }
    var expiryWindow by remember { mutableStateOf(DlExpiryGapWindow.PRE_EXPIRY_OR_WITHIN_30_DAYS) }
    var holderAgeFortyOrAbove by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                SarathiDlCheckItem(
                    id = "dl_aadhaar_mobile_kyc",
                    title = "Verify Aadhaar-Linked Mobile Number & Exact Name/DOB Match on Sarathi",
                    detail = "Enables contactless e-KYC renewal & address update without repeated RTO counter visits",
                    ready = true,
                ),
                SarathiDlCheckItem(
                    id = "dl_form1_or_form1a_medical",
                    title = "Complete Form 1 (Under 40 Non-Transport) OR Form 1A Doctor Certificate (40+ / TR / IDP)",
                    detail = "Form 1A must be issued online by a Sarathi-empanelled registered medical practitioner",
                    ready = true,
                ),
                SarathiDlCheckItem(
                    id = "dl_digilocker_mparivahan_sync",
                    title = "Sync Renewed Virtual DL in DigiLocker / mParivahan & Retain Fee Receipt",
                    detail = "Valid digital DL protects against MV Act Sec 181 (₹5,000) & insurer driver-clause disputes",
                    ready = false,
                ),
            ),
        )
    }

    val requiresForm1A = holderAgeFortyOrAbove ||
        serviceTrack != DrivingLicenceServiceTrack.NON_TRANSPORT_RENEWAL
    val effectivePenaltyInr = if (serviceTrack == DrivingLicenceServiceTrack.INTERNATIONAL_DRIVING_PERMIT_IDP) {
        0
    } else {
        expiryWindow.additionalPenaltyInr
    }
    val estimatedSarathiFeeInr = serviceTrack.baseRule32FeeInr + effectivePenaltyInr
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
                    Icon(Icons.Rounded.ContactEmergency, contentDescription = null, tint = Color(0xFF90CAF9))
                    Text(
                        text = "Driving Licence & IDP Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (!expiryWindow.requiresFreshDrivingTest || serviceTrack == DrivingLicenceServiceTrack.INTERNATIONAL_DRIVING_PERMIT_IDP) {
                        "NO RE-TEST"
                    } else {
                        "RE-TEST REQ"
                    },
                    color = if (!expiryWindow.requiresFreshDrivingTest || serviceTrack == DrivingLicenceServiceTrack.INTERNATIONAL_DRIVING_PERMIT_IDP) {
                        Color(0xFF66BB6A)
                    } else {
                        Color(0xFFFFB74D)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$holderTitle • MV Act Sec 15 renewal window, Form 1A medical & Rule 32 Sarathi fee:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DrivingLicenceServiceTrack.entries.forEach { track ->
                    FilterChip(
                        selected = serviceTrack == track,
                        onClick = { serviceTrack = track },
                        label = { Text(track.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            if (serviceTrack != DrivingLicenceServiceTrack.INTERNATIONAL_DRIVING_PERMIT_IDP) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    DlExpiryGapWindow.entries.forEach { window ->
                        FilterChip(
                            selected = expiryWindow == window,
                            onClick = { expiryWindow = window },
                            label = { Text(window.label, style = MaterialTheme.typography.labelSmall) },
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
                    Text("Applicant Age 40+ (Mandatory Form 1A Medical Certificate)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Also mandatory for all Transport (TR) renewals & International Driving Permits (IDP)", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = holderAgeFortyOrAbove,
                    onCheckedChange = { holderAgeFortyOrAbove = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 155.dp),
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
                    SarathiMetricRow(
                        label = "Est. CMVR Rule 32 Sarathi Fee + Smart Card",
                        value = "₹${inrFormat.format(estimatedSarathiFeeInr)} ($readyCount/${checklist.size} checks ready)",
                        valueColor = Gold,
                    )
                    SarathiMetricRow(
                        label = "Medical Certificate & RTO Test Gate",
                        value = "${if (requiresForm1A) "Form 1A Doctor Cert" else "Form 1 Self-Decl."} • ${if (expiryWindow.requiresFreshDrivingTest && serviceTrack != DrivingLicenceServiceTrack.INTERNATIONAL_DRIVING_PERMIT_IDP) "Re-Test Required" else "No Driving Test"}",
                        valueColor = if (!expiryWindow.requiresFreshDrivingTest || serviceTrack == DrivingLicenceServiceTrack.INTERNATIONAL_DRIVING_PERMIT_IDP) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = if (serviceTrack == DrivingLicenceServiceTrack.INTERNATIONAL_DRIVING_PERMIT_IDP) {
                            serviceTrack.trackGuidance
                        } else {
                            "${serviceTrack.trackGuidance} ${expiryWindow.windowGuidance}"
                        },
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
                    onClick = { openParivahanSarathiPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sarathi Portal", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareSarathiDlChecklist(
                            context = context,
                            holderTitle = holderTitle,
                            trackLabel = serviceTrack.label,
                            feeFormatted = inrFormat.format(estimatedSarathiFeeInr),
                            requiresForm1A = requiresForm1A,
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share DL Audit", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun SarathiMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanSarathiPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://sarathi.parivahan.gov.in/sarathiservice/stateSelectBean.do"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Sarathi portal", Toast.LENGTH_SHORT).show()
    }
}

private fun shareSarathiDlChecklist(
    context: Context,
    holderTitle: String,
    trackLabel: String,
    feeFormatted: String,
    requiresForm1A: Boolean,
) {
    val medicalLabel = if (requiresForm1A) "Form 1A Doctor Medical Certificate" else "Form 1 Self-Declaration"
    val summary = """
        I WANT — Driving Licence & IDP Guard (Parivahan Sarathi)
        Holder: $holderTitle | Service: $trackLabel
        Est. CMVR Rule 32 Fee: ₹$feeFormatted | Medical Form: $medicalLabel
        Checklist: Verify Aadhaar-linked mobile on Sarathi, submit medical form, sync DigiLocker/mParivahan DL & avoid >1 yr expiry gap.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share DL Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
