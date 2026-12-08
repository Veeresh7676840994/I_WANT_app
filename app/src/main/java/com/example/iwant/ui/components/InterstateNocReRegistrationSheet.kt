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
import androidx.compose.material.icons.rounded.AltRoute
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
import kotlin.math.roundToInt

private enum class InterstateRelocationDirection(
    val label: String,
    val workflowGuidance: String,
) {
    OUT_OF_KARNATAKA_FORM28(
        label = "Moving Out of Karnataka (Obtain Form 28 NOC)",
        workflowGuidance = "Apply for Form 28 NOC on Parivahan Vahan from your KA RTO, clear all BTP challans, and claim pro-rata KA tax refund once re-registered in the new state.",
    ),
    INTO_KARNATAKA_RE_REG(
        label = "Bringing Out-of-State Vehicle to Bengaluru / KA",
        workflowGuidance = "Obtain Form 28 NOC + NCRB/police clearance from the home state RTO, pay KA pro-rata road tax on Vahan, and complete KA re-registration past the 12-month mark.",
    ),
}

private enum class NocVehicleAgeSlab(
    val label: String,
    val kaProrataFactor: Double,
) {
    UNDER_1_YR("< 1 Year Old (93% of KA Tax Slab)", 0.93),
    ONE_TO_3_YRS("1 to 3 Years Old (85% of KA Tax Slab)", 0.85),
    THREE_TO_6_YRS("3 to 6 Years Old (73% of KA Tax Slab)", 0.73),
    SIX_TO_10_YRS("6 to 10 Years Old (56% of KA Tax Slab)", 0.56),
    OVER_10_YRS("10+ Years Old (35% of KA Tax Slab)", 0.35),
}

private data class InterstateChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterstateNocReRegistrationBottomSheet(
    vehicleTitle: String = "Interstate NOC & Re-Registration (KA)",
    defaultInvoiceOrExShowroomInr: Int = 1100000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var direction by remember { mutableStateOf(InterstateRelocationDirection.INTO_KARNATAKA_RE_REG) }
    var ageSlab by remember { mutableStateOf(NocVehicleAgeSlab.ONE_TO_3_YRS) }
    var vehiclePriceInput by remember { mutableStateOf(defaultInvoiceOrExShowroomInr.toString()) }
    var monthsSpentInDestination by remember { mutableIntStateOf(11) }
    var hasActiveLoanOnRc by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                InterstateChecklistItem(
                    id = "noc_challan_ncrb",
                    title = "Clear Pending E-Challans + Obtain NCRB / Police Non-Stolen Report",
                    detail = "Form 28 NOC requires zero pending traffic challans and police clearance for interstate movement",
                    ready = true,
                ),
                InterstateChecklistItem(
                    id = "noc_form28_copies",
                    title = "Submit Form 28 (4 Copies) + Original RC, Insurance, PUC & New Address Proof",
                    detail = "If hypothecated, include financier NOC or Form 35 clearance as applicable",
                    ready = true,
                ),
                InterstateChecklistItem(
                    id = "noc_refund_claim",
                    title = "Archive Re-Registration RC & Tax Receipt to Claim Pro-Rata Prior-State Refund",
                    detail = "Apply for pro-rata refund of unutilized life tax in the prior state after new registration",
                    ready = false,
                ),
            ),
        )
    }

    val baseValueInr = (vehiclePriceInput.toIntOrNull() ?: defaultInvoiceOrExShowroomInr).coerceAtLeast(50000)
    val estimatedKaProrataTaxInr = (baseValueInr * 0.173 * ageSlab.kaProrataFactor).roundToInt()
    val monthsUntilTwelveMonthLimit = (12 - monthsSpentInDestination).coerceAtLeast(0)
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
                    Icon(Icons.Rounded.AltRoute, contentDescription = null, tint = Gold)
                    Text(
                        text = "Form 28 NOC & KA Re-Registration",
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
                text = "$vehicleTitle • MV Act Sec 47/48 12-month rule, Form 28 NOC & KA pro-rata tax:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                InterstateRelocationDirection.entries.forEach { option ->
                    FilterChip(
                        selected = direction == option,
                        onClick = { direction = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = vehiclePriceInput,
                    onValueChange = { vehiclePriceInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Invoice / Value (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1.2f),
                ) {
                    listOf(4, 9, 11, 14).forEach { mo ->
                        FilterChip(
                            selected = monthsSpentInDestination == mo,
                            onClick = { monthsSpentInDestination = mo },
                            label = { Text("${mo}m", style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                NocVehicleAgeSlab.entries.forEach { slab ->
                    FilterChip(
                        selected = ageSlab == slab,
                        onClick = { ageSlab = slab },
                        label = { Text(slab.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Active Loan / Hypothecation on RC", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Financier NOC or Form 35 clearance may be required before Form 28 NOC issuance", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveLoanOnRc,
                    onCheckedChange = { hasActiveLoanOnRc = it },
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
                    InterstateMetricRow(
                        label = "Est. KA Pro-Rata Tax (${(ageSlab.kaProrataFactor * 100).roundToInt()}% Slab)",
                        value = "~₹${inrFormat.format(estimatedKaProrataTaxInr)}",
                        valueColor = Gold,
                    )
                    InterstateMetricRow(
                        label = "MV Act Sec 47 (12-Month Stay Limit)",
                        value = if (monthsUntilTwelveMonthLimit > 0) {
                            "$monthsUntilTwelveMonthLimit Month(s) Before Re-Reg Due"
                        } else {
                            "Past 12 Months — Re-Registration Required"
                        },
                        valueColor = if (monthsUntilTwelveMonthLimit > 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = direction.workflowGuidance,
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
                    onClick = { openParivahanNocPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Form 28 on Vahan", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareInterstateSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            directionLabel = direction.label,
                            prorataTaxFormatted = inrFormat.format(estimatedKaProrataTaxInr),
                            monthsElapsed = monthsSpentInDestination,
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share NOC Plan", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun InterstateMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanNocPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareInterstateSummary(
    context: Context,
    vehicleTitle: String,
    directionLabel: String,
    prorataTaxFormatted: String,
    monthsElapsed: Int,
) {
    val summary = """
        I WANT — Interstate NOC & Re-Registration Plan
        Vehicle: $vehicleTitle | Mode: $directionLabel
        Months in Destination State: $monthsElapsed Months (12-Month Limit per MV Act Sec 47)
        Estimated KA Pro-Rata Tax Benchmark: ₹$prorataTaxFormatted
        Checklist: Clear challans, secure Form 28 NOC + police clearance, complete re-registration & file pro-rata prior-state tax refund.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Relocation Plan via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
