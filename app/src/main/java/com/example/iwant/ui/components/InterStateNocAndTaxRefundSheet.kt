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
import androidx.compose.material.icons.rounded.FlightTakeoff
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

private enum class RelocationDirection(
    val label: String,
    val ruleGuidance: String,
) {
    MOVING_OUT_OF_KA(
        label = "Moving OUT of Karnataka (Form 28 NOC + KA Tax Refund)",
        ruleGuidance = "Apply for Form 28 NOC on Parivahan Vahan; claim pro-rata KA lifetime tax refund after destination state assigns new RC.",
    ),
    BRINGING_INTO_KA(
        label = "Moving INTO Bengaluru (12-Mo Re-Registration & KA Tax)",
        ruleGuidance = "MV Act Sec 47 allows up to 12 months before mandatory Karnataka re-registration & depreciated KA road tax payment.",
    ),
}

private data class RelocationCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterStateNocAndTaxRefundBottomSheet(
    vehicleTitle: String = "Relocating Vehicle (Inter-State)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var direction by remember { mutableStateOf(RelocationDirection.MOVING_OUT_OF_KA) }
    var originalLifetimeTaxPaidInput by remember { mutableStateOf("185000") }
    var vehicleAgeYears by remember { mutableIntStateOf(4) }
    var monthsInNewState by remember { mutableIntStateOf(3) }
    var hasActiveHypothecation by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                RelocationCheckItem(
                    id = "rel_ncrb_challan",
                    title = "Clear All Pending E-Challans & Obtain NCRB Non-Theft Clearance",
                    detail = "Vahan blocks Form 28 NOC issuance if any traffic challan or police flag is active",
                    ready = true,
                ),
                RelocationCheckItem(
                    id = "rel_form28_set",
                    title = "File Form 28 (In Triplicate) + Original RC, Insurance, PUC & Chassis Print",
                    detail = "Specify exact destination RTO code; NOC remains valid for 6 months from issue",
                    ready = true,
                ),
                RelocationCheckItem(
                    id = "rel_financier_noc",
                    title = "Financier NOC / Consent Letter (If Under Active Auto Loan)",
                    detail = "CMVR Rule 58 requires lender approval before transferring registration across state borders",
                    ready = false,
                ),
                RelocationCheckItem(
                    id = "rel_tax_refund_claim",
                    title = "Submit New State RC Copy + Form 16 to Original RTO for Pro-Rata Tax Refund",
                    detail = "Pro-rata refund applies to unused years of the 15-year lifetime tax slab",
                    ready = false,
                ),
            ),
        )
    }

    val paidTaxInr = (originalLifetimeTaxPaidInput.toIntOrNull() ?: 185000).coerceAtLeast(5000)
    val remainingYearsOutOf15 = (15 - vehicleAgeYears).coerceIn(0, 14)
    val estimatedProRataRefundInr = ((paidTaxInr * (remainingYearsOutOf15 / 15.0)) * 0.90).roundToInt()
    val monthsLeftIn12MoGrace = (12 - monthsInNewState).coerceAtLeast(0)
    val past12MonthGrace = monthsInNewState > 12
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
                    Icon(Icons.Rounded.FlightTakeoff, contentDescription = null, tint = Gold)
                    Text(
                        text = "Inter-State NOC (Form 28) & Tax Refund",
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
                text = "$vehicleTitle • MV Act Sec 47/48 Form 28 NOC, 12-mo grace & pro-rata lifetime tax refund:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                RelocationDirection.entries.forEach { option ->
                    FilterChip(
                        selected = direction == option,
                        onClick = { direction = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = originalLifetimeTaxPaidInput,
                onValueChange = { originalLifetimeTaxPaidInput = it.filter(Char::isDigit).take(7) },
                label = { Text("Original 15-Yr Lifetime Road Tax Paid (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 4, 7, 10).forEach { yrs ->
                    FilterChip(
                        selected = vehicleAgeYears == yrs,
                        onClick = { vehicleAgeYears = yrs },
                        label = { Text("$yrs Yrs Old", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            if (direction == RelocationDirection.BRINGING_INTO_KA) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 8, 11, 15).forEach { mos ->
                        FilterChip(
                            selected = monthsInNewState == mos,
                            onClick = { monthsInNewState = mos },
                            label = { Text("$mos Mo in BLR", style = MaterialTheme.typography.labelSmall) },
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
                    Text("Active Auto Loan / Hypothecation on RC", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Requires lender NOC before applying for inter-state Form 28 NOC", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveHypothecation,
                    onCheckedChange = { hasActiveHypothecation = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 175.dp),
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
                    RelocationMetricRow(
                        label = "Est. Pro-Rata Road Tax Refund ($remainingYearsOutOf15/15 Yrs Left)",
                        value = "₹${inrFormat.format(estimatedProRataRefundInr)}",
                        valueColor = Gold,
                    )
                    if (direction == RelocationDirection.BRINGING_INTO_KA) {
                        RelocationMetricRow(
                            label = "MV Act Sec 47 12-Month Grace Window",
                            value = if (past12MonthGrace) "EXPIRED (Re-Register Immediately)" else "$monthsLeftIn12MoGrace Month(s) Remaining",
                            valueColor = if (past12MonthGrace) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                        )
                    } else {
                        RelocationMetricRow(
                            label = "Form 28 NOC Validity & Fee",
                            value = "₹0 Central NOC Fee (Valid 6 Months)",
                            valueColor = Color(0xFF66BB6A),
                        )
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = direction.ruleGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openParivahanNocPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Apply for Form 28 NOC on Parivahan Vahan", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun RelocationMetricRow(label: String, value: String, valueColor: Color) {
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
