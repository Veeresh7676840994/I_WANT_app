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

private enum class HypothecationVehicleClass(
    val label: String,
    val rule81TerminationFeeInr: Int,
    val smartCardFeeInr: Int,
) {
    TWO_WHEELER("Two-Wheeler (Bike / Scooter)", 100, 200),
    PRIVATE_CAR_LMV("Private Car / SUV (LMV)", 100, 200),
}

private enum class LenderNocWorkflowMode(
    val label: String,
    val workflowGuidance: String,
) {
    FACILITATED_DIGITAL_E_FORM35(
        label = "Bank / NBFC Integrated Digital e-Form 35 (Vahan)",
        workflowGuidance = "Financier pushes digital termination directly to Vahan; verify Vahan status, upload RC/insurance/PUCC & pay Smart Card fee online.",
    ),
    PHYSICAL_STAMPED_FORM35_NOC(
        label = "Physical Bank NOC + Duplicate Signed Form 35",
        workflowGuidance = "Submit signed Form 35 (in duplicate), original Bank NOC within 90 days of issue, original Smart Card RC, valid insurance & PUCC on Vahan / KA RTO.",
    ),
}

private data class Form35CheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HypothecationRemovalForm35BottomSheet(
    vehicleTitle: String = "Hypothecation Removal (Form 35)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleClass by remember { mutableStateOf(HypothecationVehicleClass.PRIVATE_CAR_LMV) }
    var workflowMode by remember { mutableStateOf(LenderNocWorkflowMode.FACILITATED_DIGITAL_E_FORM35) }
    var daysSinceNocIssued by remember { mutableIntStateOf(24) }
    var insurerNocSubmitted by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                Form35CheckItem(
                    id = "f35_noc_form35_docs",
                    title = "Loan Closure Letter, Bank NOC (Under 90 Days) & Signed Form 35",
                    detail = "Verify exact chassis/engine number & VRN on lender NOC before Vahan upload",
                    ready = true,
                ),
                Form35CheckItem(
                    id = "f35_rc_ins_puc_challan",
                    title = "Original Smart Card RC, Active Motor Insurance, PUCC & Zero Challans",
                    detail = "Clear pending BTP e-challans first so Vahan Form 35 processing is not blocked",
                    ready = true,
                ),
                Form35CheckItem(
                    id = "f35_insurer_endorsement",
                    title = "Endorse Motor Insurance Policy to Remove Financier Hypothecation Clause",
                    detail = "Ensures total-loss or theft claim payouts go directly to owner without bank NOC delay",
                    ready = false,
                ),
            ),
        )
    }

    val nocWithinNinetyDays = daysSinceNocIssued <= 90
    val estimatedRtoFeeInr = vehicleClass.rule81TerminationFeeInr + vehicleClass.smartCardFeeInr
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
                    text = "$readyCount / ${checklist.size} Ready",
                    color = if (readyCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • CMVR Rule 61 lien termination, 90-day NOC window & insurance sync:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LenderNocWorkflowMode.entries.forEach { mode ->
                    FilterChip(
                        selected = workflowMode == mode,
                        onClick = { workflowMode = mode },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HypothecationVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 35, 75, 105).forEach { days ->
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
                    Text("Bank NOC Copy Sent to Motor Insurer", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Removes financier HPA endorsement from policy schedule alongside RC update", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = insurerNocSubmitted,
                    onCheckedChange = { insurerNocSubmitted = it },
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
                    HypothecationMetricRow(
                        label = "Est. Rule 81 Termination + Smart Card Fee",
                        value = "₹${inrFormat.format(estimatedRtoFeeInr)}",
                        valueColor = Gold,
                    )
                    HypothecationMetricRow(
                        label = "Bank NOC 90-Day Validity Gate",
                        value = if (nocWithinNinetyDays) {
                            "${90 - daysSinceNocIssued} Day(s) Remaining on NOC"
                        } else {
                            "NOC Expired (>90d) — Request Bank Re-Issue"
                        },
                        valueColor = if (nocWithinNinetyDays) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = workflowMode.workflowGuidance,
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
                            daysSinceNoc = daysSinceNocIssued,
                            estimatedFeeFormatted = inrFormat.format(estimatedRtoFeeInr),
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
private fun HypothecationMetricRow(label: String, value: String, valueColor: Color) {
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
    daysSinceNoc: Int,
    estimatedFeeFormatted: String,
) {
    val summary = """
        I WANT — Hypothecation Termination (Form 35 / CMVR Rule 61)
        Vehicle: $vehicleTitle | NOC Age: $daysSinceNoc Days (90-Day Limit)
        Estimated Rule 81 + Smart Card Fee: ₹$estimatedFeeFormatted
        Checklist: Form 35 + Bank NOC on Parivahan Vahan, original RC, valid insurance (remove HPA endorsement), active PUC & zero challans.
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
