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
import androidx.compose.material.icons.rounded.LockOpen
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

private enum class GuardForm35ProcessingMode(
    val label: String,
    val modeGuidance: String,
) {
    DIGITAL_EF35_FACELESS(
        label = "Digital Bank e-Form 35 + Aadhaar Vahan Sync (Faceless)",
        modeGuidance = "Participating banks/NBFCs push digital Form 35 & NOC directly to Parivahan Vahan; authenticate via Aadhaar OTP, pay the Smart Card fee & verify 'Hypothecation: NO' on Vahan.",
    ),
    PHYSICAL_FORM35_AND_NOC(
        label = "Physical Signed Form 35 (x2) + Bank NOC (90-Day Validity)",
        modeGuidance = "Submit signed Form 35 in duplicate, original Bank NOC (within 90 days of issue), Original Smart Card RC, valid insurance & active PUCC at your KA-01–KA-53 RTO.",
    ),
}

private enum class GuardHypothecationVehicleClass(
    val label: String,
    val rule81TerminationFeeInr: Int,
    val smartCardPrintFeeInr: Int,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (Bike / Scooter)",
        rule81TerminationFeeInr = 0,
        smartCardPrintFeeInr = 200,
    ),
    PRIVATE_CAR_LMV(
        label = "Private Car / SUV (LMV)",
        rule81TerminationFeeInr = 0,
        smartCardPrintFeeInr = 200,
    ),
}

private data class GuardForm35CheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HypothecationForm35GuardBottomSheet(
    vehicleTitle: String = "Hypothecation Removal (Form 35) Guard",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var processingMode by remember { mutableStateOf(GuardForm35ProcessingMode.DIGITAL_EF35_FACELESS) }
    var vehicleClass by remember { mutableStateOf(GuardHypothecationVehicleClass.PRIVATE_CAR_LMV) }
    var daysSinceNocIssued by remember { mutableIntStateOf(14) }
    var insurerEndorsementDone by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardForm35CheckItem(
                    id = "f35_noc_exact_vrn_chassis",
                    title = "Collect Loan Closure Letter, Bank NOC & Signed Form 35 (Match Exact VRN & Chassis)",
                    detail = "Verify exact registration number, chassis/engine digits & borrower name before leaving lender branch",
                    ready = true,
                ),
                GuardForm35CheckItem(
                    id = "f35_vahan_rc_puc_challan",
                    title = "File Termination on Parivahan Vahan With Original RC, Active PUCC & Zero Challans",
                    detail = "Download updated virtual RC in mParivahan / DigiLocker and verify lender name is cleared",
                    ready = true,
                ),
                GuardForm35CheckItem(
                    id = "f35_insurance_lien_removal",
                    title = "Send Updated Lien-Free RC & Bank NOC to Motor Insurer to Remove HPA Clause",
                    detail = "Prevents total-loss or theft claim cheques from being routed to the closed lender",
                    ready = false,
                ),
            ),
        )
    }

    val nocWithinNinetyDays = daysSinceNocIssued <= 90
    val estimatedRtoOutlayInr = vehicleClass.rule81TerminationFeeInr + vehicleClass.smartCardPrintFeeInr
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
                    Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "Hypothecation Removal (Form 35)",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (nocWithinNinetyDays) "${90 - daysSinceNocIssued}d LEFT" else "RE-ISSUE NOC",
                    color = if (nocWithinNinetyDays) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • MV Act Sec 51(3) Form 35 lien removal, 90-day NOC window & insurer HPA sync:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuardForm35ProcessingMode.entries.forEach { mode ->
                    FilterChip(
                        selected = processingMode == mode,
                        onClick = { processingMode = mode },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GuardHypothecationVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
                listOf(14, 45, 82, 105).forEach { days ->
                    FilterChip(
                        selected = daysSinceNocIssued == days,
                        onClick = { daysSinceNocIssued = days },
                        label = { Text("NOC ${days}d", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hypothecation Endorsement Removed From Motor Insurance Policy", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Ensure policy schedule no longer lists bank/NBFC under Hypothecation / Lease", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = insurerEndorsementDone,
                    onCheckedChange = { insurerEndorsementDone = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 160.dp),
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
                    Form35MetricRow(
                        label = "Est. Vahan Smart Card Reprint Fee (Rule 81 Termination: ₹0)",
                        value = "~₹${inrFormat.format(estimatedRtoOutlayInr)} ($readyCount/${checklist.size} checks ready)",
                        valueColor = Gold,
                    )
                    Form35MetricRow(
                        label = "Bank NOC 90-Day Window & Insurer Lien Status",
                        value = if (nocWithinNinetyDays && insurerEndorsementDone) {
                            "NOC Valid • Insurer Lien Cleared"
                        } else if (!nocWithinNinetyDays) {
                            "Past 90 Days — Request Fresh Bank NOC"
                        } else {
                            "NOC Valid (${90 - daysSinceNocIssued}d left) • Update Insurer"
                        },
                        valueColor = if (nocWithinNinetyDays && insurerEndorsementDone) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = processingMode.modeGuidance,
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
                    onClick = { openParivahanForm35Portal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Form 35 on Vahan", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareForm35Checklist(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            daysElapsed = daysSinceNocIssued,
                            insurerCleared = insurerEndorsementDone,
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Form 35 Log", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun Form35MetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanForm35Portal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareForm35Checklist(
    context: Context,
    vehicleTitle: String,
    daysElapsed: Int,
    insurerCleared: Boolean,
) {
    val summary = """
        I WANT — Hypothecation Termination (Form 35 / CMVR Rule 61)
        Vehicle: $vehicleTitle | Days Since Bank NOC Issue: $daysElapsed / 90 Days
        Insurer Hypothecation Removed: ${if (insurerCleared) "Yes" else "Pending"}
        Checklist: Submit Form 35 + Bank NOC on Parivahan Vahan within 90 days, confirm lien-free Vahan RC & endorse motor insurance.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Form 35 Checklist via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
