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
import androidx.compose.material.icons.rounded.FindInPage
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

private enum class GuardDuplicateRcReason(
    val label: String,
    val requiresPoliceReport: Boolean,
    val reasonGuidance: String,
) {
    LOST_OR_STOLEN_RC(
        label = "Lost or Stolen Smart Card RC (Police FIR / Lost Report)",
        requiresPoliceReport = true,
        reasonGuidance = "Log a police FIR / lost-document report via Karnataka State Police (`ksp.karnataka.gov.in`) with vehicle registration, chassis & engine numbers, attach it to Form 26 on Parivahan Vahan & confirm NCRB clearance.",
    ),
    MUTILATED_OR_DEFACED_RC(
        label = "Torn, Faded or Damaged RC Card (Surrender Damaged Card)",
        requiresPoliceReport = false,
        reasonGuidance = "Surrender the damaged or illegible RC card along with Form 26, valid motor insurance, active PUCC & zero pending BTP e-challans; no police report is needed when the physical card is available.",
    ),
}

private enum class GuardDuplicateRcVehicleClass(
    val label: String,
    val rule81DuplicateFeeInr: Int,
    val smartCardFeeInr: Int,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (Bike / Scooter)",
        rule81DuplicateFeeInr = 150,
        smartCardFeeInr = 200,
    ),
    PRIVATE_CAR_LMV(
        label = "Private Car / SUV (LMV)",
        rule81DuplicateFeeInr = 300,
        smartCardFeeInr = 200,
    ),
}

private data class GuardForm26CheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuplicateRcForm26GuardBottomSheet(
    vehicleTitle: String = "Duplicate RC (Form 26) Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var rcReason by remember { mutableStateOf(GuardDuplicateRcReason.LOST_OR_STOLEN_RC) }
    var vehicleClass by remember { mutableStateOf(GuardDuplicateRcVehicleClass.PRIVATE_CAR_LMV) }
    var hasActiveHypothecation by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardForm26CheckItem(
                    id = "f26_police_or_damaged_rc",
                    title = "Attach Police FIR / Lost Report (If Lost) OR Damaged RC Card (If Defaced)",
                    detail = "Ensure registration, chassis & engine numbers match Vahan / mParivahan records",
                    ready = true,
                ),
                GuardForm26CheckItem(
                    id = "f26_ins_puc_challan",
                    title = "Verify Active Motor Insurance, Valid PUCC & Zero Pending BTP E-Challans",
                    detail = "Expired PUCC or unpaid e-challans trigger Vahan processing holds on Form 26",
                    ready = true,
                ),
                GuardForm26CheckItem(
                    id = "f26_lender_duplicate_form",
                    title = "Submit Form 26 in Duplicate + Financier NOC/Consent If Hypothecated",
                    detail = "When a loan is active on RC, lender endorsement or NOC is required under MV Act Sec 51",
                    ready = false,
                ),
            ),
        )
    }

    val estimatedDuplicateOutlayInr = vehicleClass.rule81DuplicateFeeInr + vehicleClass.smartCardFeeInr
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
                    Icon(Icons.Rounded.FindInPage, contentDescription = null, tint = Gold)
                    Text(
                        text = "Duplicate RC (Form 26) Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / ${checklist.size} Ready",
                    color = if (readyCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • CMVR Rule 53 duplicate RC, police FIR/NCR & Rule 81 fee:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuardDuplicateRcReason.entries.forEach { reason ->
                    FilterChip(
                        selected = rcReason == reason,
                        onClick = { rcReason = reason },
                        label = { Text(reason.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GuardDuplicateRcVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Active Loan / Hypothecation on RC (Duplicate Form 26)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Requires lender NOC / consent when hypothecation is endorsed on Vahan", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveHypothecation,
                    onCheckedChange = { hasActiveHypothecation = it },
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
                    Form26MetricRow(
                        label = "Est. Rule 81 Duplicate Fee + Smart Card Fee",
                        value = "₹${inrFormat.format(estimatedDuplicateOutlayInr)}${if (hasActiveHypothecation) " (+Lender NOC)" else ""}",
                        valueColor = Gold,
                    )
                    Form26MetricRow(
                        label = "Police FIR / NCRB Requirement",
                        value = if (rcReason.requiresPoliceReport) {
                            "Required (Lost / Stolen RC)"
                        } else {
                            "Not Required (Damaged RC Card Surrendered)"
                        },
                        valueColor = if (rcReason.requiresPoliceReport) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = rcReason.reasonGuidance,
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
                    onClick = { openParivahanForm26Portal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Form 26 on Vahan", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareForm26Checklist(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            reasonLabel = rcReason.label,
                            estimatedFeeFormatted = inrFormat.format(estimatedDuplicateOutlayInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Checklist", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun Form26MetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanForm26Portal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareForm26Checklist(
    context: Context,
    vehicleTitle: String,
    reasonLabel: String,
    estimatedFeeFormatted: String,
) {
    val summary = """
        I WANT — Duplicate Registration Certificate (Form 26 / CMVR Rule 53)
        Vehicle: $vehicleTitle | Trigger: $reasonLabel
        Estimated Rule 81 + Smart Card Fee: ₹$estimatedFeeFormatted
        Checklist: Police FIR/lost report (if lost) or damaged RC card, active insurance, valid PUCC, zero BTP challans & lender NOC if hypothecated.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Form 26 Checklist via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
